package com.yelink.dfs.service.impl.model;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.model.BusinessUnitStateEnum;
import com.yelink.dfs.entity.model.BusinessUnitEntity;
import com.yelink.dfs.entity.model.dto.BusinessUnitAddDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitSelectDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitUpdateDTO;
import com.yelink.dfs.entity.model.vo.BusinessUnitVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.model.BusinessUnitMapper;
import com.yelink.dfs.service.model.BusinessUnitService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author idea
 */
@Slf4j
@Service
public class BusinessUnitServiceImpl extends ServiceImpl<BusinessUnitMapper, BusinessUnitEntity> implements BusinessUnitService {

    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private SysUserService userService;

    @Override
    public void add(BusinessUnitAddDTO dto) {
        if (StringUtils.isBlank(dto.getCode())) {
            dto.setCode(RandomUtil.randomString(10));
        }
        boolean exists = lambdaQuery()
                .eq(BusinessUnitEntity::getCode, dto.getCode())
                .or()
                .eq(BusinessUnitEntity::getName, dto.getName())
                .exists();
        if(exists) {
            throw new ResponseException("业务单元编码或名称已存在");
        }
        save(BusinessUnitEntity.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .state(BusinessUnitStateEnum.CREATED)
                .createBy(userAuthenService.getUsername())
                .createTime(new Date())
                .build()
        );
    }

    @Override
    public void update(BusinessUnitUpdateDTO dto) {
        BusinessUnitEntity old = getById(dto.getId());
        if(old == null) {
            throw new ResponseException("业务单元不存在");
        }
        // 判断名称是否变化
        if(StringUtils.isNotEmpty(dto.getName()) && !dto.getName().equals(old.getName())) {
            boolean existsName = lambdaQuery().eq(BusinessUnitEntity::getName, dto.getName()).exists();
            if(existsName) {
                throw new ResponseException("业务单元名称已存在");
            }
        }
        // 状态
        BusinessUnitStateEnum oldState = old.getState();
        BusinessUnitStateEnum curState = dto.getState();
        if(curState != null && curState.sort < oldState.sort) {
            throw new ResponseException("状态不能从" + oldState.getName() + "变为" + curState.getName());
        }
        BusinessUnitEntity updater = JacksonUtil.convertObject(dto, BusinessUnitEntity.class);
        updater.setUpdateBy(userAuthenService.getUsername());
        updater.setUpdateTime(new Date());
        updateById(updater);
    }

    @Override
    public void delete(Integer id) {
        BusinessUnitEntity old = getById(id);
        if(old == null) {
            return;
        }
        if(old.getState() != BusinessUnitStateEnum.CREATED) {
            throw new ResponseException("状态:[" + old.getState().getName() +"]不允许删除");
        }
        removeById(id);
    }

    @Override
    public List<BusinessUnitVO> selectList(BusinessUnitSelectDTO dto) {
        List<BusinessUnitEntity> list = list(buildW(dto));
        List<BusinessUnitVO> result = JacksonUtil.convertArray(list, BusinessUnitVO.class);
        showDetail(result);
        return result;
    }



    @Override
    public Page<BusinessUnitVO> selectPage(BusinessUnitSelectDTO dto) {
        Page<BusinessUnitEntity> page = dto.buildPage();
        page(page, buildW(dto));
        Page<BusinessUnitVO> result = JacksonUtil.convertPage(page, BusinessUnitVO.class);
        showDetail(result.getRecords());
        return result;
    }


    private LambdaQueryWrapper<BusinessUnitEntity> buildW(BusinessUnitSelectDTO dto) {
        LambdaQueryWrapper<BusinessUnitEntity> emptyW = Wrappers.lambdaQuery(BusinessUnitEntity.class).eq(BusinessUnitEntity::getId, -1);
        LambdaQueryWrapper<BusinessUnitEntity> wrapper = Wrappers.lambdaQuery(BusinessUnitEntity.class)
                .eq(StringUtils.isNotBlank(dto.getFullCode()), BusinessUnitEntity::getCode, dto.getFullCode())
                .in(!CollectionUtils.isEmpty(dto.getCodes()), BusinessUnitEntity::getCode, dto.getCodes())
                .like(StringUtils.isNotEmpty(dto.getName()), BusinessUnitEntity::getName, dto.getName())
                .like(StringUtils.isNotEmpty(dto.getCode()), BusinessUnitEntity::getCode, dto.getCode())
                .eq(dto.getState() != null, BusinessUnitEntity::getState, dto.getState())
                .orderByDesc(BusinessUnitEntity::getId);
        if (StringUtils.isNotEmpty(dto.getCreateBy())) {
            List<SysUserEntity> users = userService.listKeyword(dto.getCreateBy());
            if (CollUtil.isNotEmpty(users)) {
                wrapper.in(BusinessUnitEntity::getCreateBy, users.stream().map(SysUserEntity::getUsername).collect(Collectors.toList()));
            } else {
                return emptyW;
            }
        }
        if (StringUtils.isNotEmpty(dto.getUpdateBy())) {
            List<SysUserEntity> users = userService.listKeyword(dto.getUpdateBy());
            if (CollUtil.isNotEmpty(users)) {
                wrapper.in(BusinessUnitEntity::getUpdateBy, users.stream().map(SysUserEntity::getUsername).collect(Collectors.toList()));
            } else {
                return emptyW;
            }
        }
        return wrapper;
    }

    private void showDetail(List<BusinessUnitVO> records) {
        if(CollUtil.isEmpty(records)) {
            return;
        }
        List<String> usernames = Stream.concat(
                records.stream().map(BusinessUnitVO::getCreateBy),
                records.stream().map(BusinessUnitVO::getUpdateBy)
        ).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);
        for (BusinessUnitVO record : records) {
            record.setCreateByName(userNameNickMap.get(record.getCreateBy()));
            record.setUpdateByName(userNameNickMap.get(record.getUpdateBy()));
        }
    }
}
