package com.yelink.dfs.service.impl.approve.config;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.approve.config.ApproveConfigAddDTO;
import com.yelink.dfs.entity.approve.config.ApproveConfigEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.approve.config.ApproveConfigMapper;
import com.yelink.dfs.mapper.user.SysUserMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.approve.config.ApproveNodeConfigService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
@AllArgsConstructor
public class ApproveConfigServiceImpl extends ServiceImpl<ApproveConfigMapper, ApproveConfigEntity> implements ApproveConfigService {

    private SysUserMapper userMapper;
    private MessagePushToKafkaService messagePushToKafkaService;
    protected UserAuthenService userAuthenService;
    private ApproveNodeConfigService approveNodeConfigService;

    @Override
    public List<ApproveConfigEntity> getList() {
        List<ApproveConfigEntity> list = this.list();
        return list;
    }

    @Override
    public Boolean getConfigByCode(String code) {
        String fullPathCode = code + ".releasedApprove";
        Integer approveConfig = approveNodeConfigService.getApproveConfig(fullPathCode);
        return IsApproveEnum.isApprove(approveConfig);
    }

    /**
     * 通过编号获取有审批权限的用户
     *
     * @param code
     * @return
     */
    @Override
    public List<SysUserEntity> getApproveUsersByCode(String code) {
        String path = ApproveModuleEnum.getPathByCode(code);
        if (StringUtils.isBlank(path)) {
            return new ArrayList<>();
        }
        return userMapper.getUsersByPath(path);
    }

    @Override
    public ApproveConfigEntity selectByCode(String code) {
        ApproveConfigEntity entity = this.lambdaQuery().eq(ApproveConfigEntity::getCode, code).one();
        if (entity == null) {
            entity = ApproveConfigEntity.builder().code(code).build();
        }
        // 查询新审批配置
        String fullPathCode = code + ".releasedApprove";
        Integer approveConfig = approveNodeConfigService.getApproveConfig(fullPathCode);
        entity.setIsApprove(approveConfig);
        // 送检单特殊处理
        if (ApproveModuleEnum.INSPECTION_SHEET.getCode().equals(code)) {
            String finishFullPathCode = code + ".finishApprove";
            Integer finishApproveConfig = approveNodeConfigService.getApproveConfig(finishFullPathCode);
            entity.setReleasedControl(IsApproveEnum.isApprove(approveConfig));
            entity.setFinishControl(IsApproveEnum.isApprove(finishApproveConfig));
        }
        return entity;
    }

    @Deprecated
    @Override
    public void saveOrUpdateBatchById(List<ApproveConfigEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date date = new Date();
        String username = userAuthenService.getUsername();
        list = list.stream().peek(o -> {
            o.setUpdateBy(username);
            o.setUpdateTime(date);
        }).collect(Collectors.toList());
        this.updateBatchById(list);
        // 推送通知
        messagePushToKafkaService.pushNewMessage(list, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.APPROVE_UPDATE_MESSAGE);
    }

    @Override
    public void addApproveConfig(ApproveConfigAddDTO dto) {
        boolean exists = lambdaQuery().eq(ApproveConfigEntity::getCode, dto.getCode()).exists();
        if (exists) {
            throw new ResponseException(RespCodeEnum.EXISTS_CODE);
        }
        ApproveConfigEntity saver = BeanUtil.copyProperties(dto, ApproveConfigEntity.class);
        saver.setIsInner(false);
        saver.setUpdateBy(userAuthenService.getUsername());
        saver.setUpdateTime(new Date());
        this.save(saver);
    }

    @Override
    public void deleteApproveConfig(Integer id) {
        ApproveConfigEntity config = getById(id);
        if (config == null) {
            return;
        }
        if (config.getIsInner()) {
            throw new ResponseException(RespCodeEnum.INNER_CANNOT_DELETE);
        }
        removeById(id);
    }
}
