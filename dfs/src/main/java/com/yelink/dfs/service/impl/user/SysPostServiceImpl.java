package com.yelink.dfs.service.impl.user;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.product.ProcedurePostMapper;
import com.yelink.dfs.mapper.user.SysPostMapper;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.user.SysPostService;
import com.yelink.dfs.service.user.SysPostUserService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.SysPostEntity;
import com.yelink.dfscommon.entity.dfs.SysPostUserEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Service
public class SysPostServiceImpl extends ServiceImpl<SysPostMapper, SysPostEntity> implements SysPostService {

    @Resource
    private SysPostUserService sysPostUserService;
    @Resource
    private SysPostMapper sysPostMapper;
    @Resource
    private ProcedurePostMapper procedurePostMapper;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;


    @Override
    public Page<SysPostEntity> list(Integer current, Integer size, String status) {
        LambdaQueryWrapper<SysPostEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(status), SysPostEntity::getStatus, status)
                .orderByDesc(SysPostEntity::getCreateTime)
                .orderByDesc(SysPostEntity::getId);
        Page<SysPostEntity> page = this.page(new Page<>(current, size), queryWrapper);
        List<SysPostEntity> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return page;
        }
        List<Integer> postIdList = records.stream().map(SysPostEntity::getId).collect(Collectors.toList());
        LambdaQueryWrapper<SysPostUserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysPostUserEntity::getPostId, postIdList);
        //查询班组用户关联表信息
        List<SysPostUserEntity> postUserEntities = sysPostUserService.list(wrapper);
        Map<Integer, List<SysPostUserEntity>> collect = postUserEntities.stream().collect(Collectors.groupingBy(SysPostUserEntity::getPostId));
        Map<Integer, String> nameMap = new HashMap<>();
        for (Map.Entry<Integer, List<SysPostUserEntity>> entry : collect.entrySet()) {
            List<Integer> userIds = entry.getValue().stream().map(SysPostUserEntity::getUserId).collect(Collectors.toList());
            //查询班组的组员信息
            List<SysUserEntity> userList = sysUserService.selectListByIdList(userIds);
            if (CollectionUtils.isEmpty(userList)) {
                continue;
            }
            String postMemberNames = userList.stream().map(SysUserEntity::getNickname).collect(Collectors.joining(Constant.SEP));
            nameMap.put(entry.getKey(), postMemberNames);
        }
        records.forEach(o -> {
            //展示组员名称
            o.setPostMemberNames(nameMap.get(o.getId()));
        });
        page.setRecords(records);
        return page;
    }

    @Override
    public boolean saveEntity(SysPostEntity sysPostEntity) {
        if (StringUtils.isBlank(sysPostEntity.getPostCode())) {
            sysPostEntity.setPostCode(RandomUtil.randomString(10));
        }
        SysPostEntity entity = this.lambdaQuery().eq(SysPostEntity::getPostCode, sysPostEntity.getPostCode()).one();
        if (entity != null) {
            throw new ResponseException(RespCodeEnum.POST_CODE_REPEAT);
        }
        entity = this.lambdaQuery()
                .eq(SysPostEntity::getPostName, sysPostEntity.getPostName())
                .eq(SysPostEntity::getPostLevel, sysPostEntity.getPostLevel()).one();
        if (entity != null) {
            throw new ResponseException(RespCodeEnum.POST_LEVEL_REPEAT);
        }
        boolean result = this.save(sysPostEntity);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(sysPostEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.POST_ADD_MESSAGE);
        return result;
    }

    /**
     * 1.首先这个岗位还有没有人调用，如果有人调用，那就不能删，
     * 2.这个岗位还有没有生效的工艺工序调用，如果有调用，那就不能删，
     * 3.这个岗位是其他岗位的兼容等级，不能删
     *
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteById(Integer id) {
        Long count1 = sysPostUserService.lambdaQuery().eq(SysPostUserEntity::getPostId, id).count();
        if (count1 > 0) {
            throw new ResponseException(RespCodeEnum.POST_EXIST_RELATE_USER);
        }
        Long count2 = procedurePostMapper.getReleasedCountByPostId(id);
        if (count2 > 0) {
            throw new ResponseException(RespCodeEnum.POST_EXIST_RELATE_RELEASED_CRAFT_PROCEDURE);
        }
        Long count3 = sysPostMapper.getParentLevelCount(id);
        if (count3 > 0) {
            throw new ResponseException(RespCodeEnum.POST_BE_ASSOCIATED_OTHER_POST);
        }
        SysPostEntity sysPostEntity = this.getById(id);
        boolean result = this.removeById(id);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(sysPostEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.POST_DELETE_MESSAGE);
        return result;
    }

    @Override
    public List<SysPostEntity> getOtherLevels(String postName, Integer id) {
        return this.lambdaQuery().eq(SysPostEntity::getPostName, postName)
                .ne(id != null, SysPostEntity::getId, id).list();
    }

    @Override
    public List<SysPostEntity> getPostTree() {
        List<SysPostEntity> result = new ArrayList<>();
        List<SysPostEntity> list = this.lambdaQuery().eq(SysPostEntity::getStatus, EnabledEnum.ENABLE).list();
        if (CollectionUtils.isEmpty(list)) {
            return result;
        }
        Map<String, List<SysPostEntity>> collect = list.stream().collect(Collectors.groupingBy(SysPostEntity::getPostName));
        collect.forEach((key, value) -> result.add(SysPostEntity.builder().postName(key).children(value).build()));
        return result;
    }

    @Override
    public void bind(Integer id, String userIds) {
        //首先删除旧组员
        LambdaUpdateWrapper<SysPostUserEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysPostUserEntity::getPostId, id);
        sysPostUserService.remove(wrapper);
        //插入最新组员信息
        if (StringUtils.isBlank(userIds)) {
            return;
        }
        //查询用户名
        List<Integer> userIdList = Arrays.stream(userIds.split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
        Map<Integer, String> nameMap = sysUserService.selectListByIdList(userIdList)
                .stream().collect(Collectors.toMap(SysUserEntity::getId, SysUserEntity::getUsername));

        List<SysPostUserEntity> list = userIdList.stream().map(userId -> SysPostUserEntity.builder().postId(id)
                .userId(userId).userName(nameMap.get(userId)).build()).collect(Collectors.toList());
        sysPostUserService.saveBatch(list);
    }

    @Override
    public List<SysUserEntity> getMemberList(Integer id) {
        LambdaQueryWrapper<SysPostUserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPostUserEntity::getPostId, id);
        List<SysPostUserEntity> list = sysPostUserService.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.EMPTY_LIST;
        }
        List<Integer> userIds = list.stream().map(SysPostUserEntity::getUserId).collect(Collectors.toList());
        return sysUserService.selectListByIdList(userIds);
    }

    @Override
    public List<SysPostEntity> getList() {
        LambdaQueryWrapper<SysPostEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPostEntity::getStatus, EnabledEnum.ENABLE.getCode());
        return this.list(wrapper);
    }

    @Override
    public void updateEntity(SysPostEntity sysPostEntity) {
        this.updateById(sysPostEntity);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(sysPostEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.POST_UPDATE_MESSAGE);
    }

}
