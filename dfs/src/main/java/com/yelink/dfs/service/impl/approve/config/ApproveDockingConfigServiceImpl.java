package com.yelink.dfs.service.impl.approve.config;

import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.approve.config.ApproveDockingConfigEntity;
import com.yelink.dfs.mapper.approve.config.ApproveDockingConfigMapper;
import com.yelink.dfs.service.approve.config.ApproveDockingConfigService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.approve.config.ApproveCallbackStateEnum;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
import com.yelink.wechat.client.config.WeChatClientProperties;
import com.yelink.wechat.server.config.WeChatServerProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
public class ApproveDockingConfigServiceImpl extends ServiceImpl<ApproveDockingConfigMapper, ApproveDockingConfigEntity> implements ApproveDockingConfigService, CommandLineRunner {

    @Resource
    private SysUserService userService;

    @Primary
    @Bean
    public WeChatClientProperties weChatClientProperties() {
        WeChatClientProperties wechatClientProperties = new WeChatClientProperties();
        wechatClientProperties.setCorpId("");
        wechatClientProperties.setAgentSecret("");
        return wechatClientProperties;
    }

    @Primary
    @Bean
    public WeChatServerProperties weChatServerProperties() {
        WeChatServerProperties wechatServerProperties = new WeChatServerProperties();
        wechatServerProperties.setReceiveId("");
        wechatServerProperties.setSToken("");
        wechatServerProperties.setSEncodingAesKey("");
        return wechatServerProperties;
    }

    @Override
    public ApproveDockingConfigEntity getDockingConfig(String dockingCode) {
        ApproveDockingConfigEntity entity = this.lambdaQuery().eq(ApproveDockingConfigEntity::getDockingCode, dockingCode).one();
        if (entity == null) {
            return null;
        }
        String createByName = userService.getNicknameByUsername(entity.getCreateBy());
        entity.setCreateByName(createByName);
        String updateByName = userService.getNicknameByUsername(entity.getUpdateBy());
        entity.setUpdateByName(updateByName);
        // 审批回调状态名称
        entity.setApproveCallbackStateName(ApproveCallbackStateEnum.getNameByCode(entity.getApproveCallbackState()));
        return entity;
    }

    @Override
    public void updateDockingConfig(ApproveDockingConfigEntity entity) {
        entity.setApproveCallbackState(ApproveCallbackStateEnum.TO_BE_VERIFY.getCode());
        this.saveOrUpdate(entity);
        // 更新企微配置容器对象
        this.updateProperties(entity);
    }

    /**
     * 更新企微配置容器对象
     *
     * @param entity
     */
    public void updateProperties(ApproveDockingConfigEntity entity) {
        WeChatClientProperties wechatClientProperties = SpringUtil.getBean(WeChatClientProperties.class);
        wechatClientProperties.setCorpId(entity.getCorpId());
        wechatClientProperties.setAgentSecret(entity.getAgentSecret());

        WeChatServerProperties wechatServerProperties = SpringUtil.getBean(WeChatServerProperties.class);
        wechatServerProperties.setReceiveId(entity.getCorpId());
        wechatServerProperties.setSToken(entity.getToken());
        wechatServerProperties.setSEncodingAesKey(entity.getEncodingAesKey());
    }

    @Override
    public void run(String... args) throws Exception {
        ApproveDockingConfigEntity entity = this.getDockingConfig(IsApproveEnum.WECHAT.getCodeStr());
        this.updateProperties(entity);
    }
}
