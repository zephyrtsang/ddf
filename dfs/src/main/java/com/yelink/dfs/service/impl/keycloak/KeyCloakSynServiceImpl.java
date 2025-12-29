package com.yelink.dfs.service.impl.keycloak;


import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.keycloak.KeyCloakService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.inner.common.AppsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static com.yelink.dfs.constant.Constant.KEY_CLOAK;

/**
 * @Description: 服务启动后进行初始化的数据同步到keycloak
 * @Author: SQ
 * @Date: 2021/11/29 11:52
 * @Version:1.0
 */
@Slf4j
@Component
@ConditionalOnProperty(value = "oauthModel.type", havingValue = KEY_CLOAK, matchIfMissing = true)
@Order(1)
public class KeyCloakSynServiceImpl implements ApplicationRunner {

    @Resource
    SysUserService sysUserService;
    /*@Resource
    KeyCloakService keyCloakService;*/
    @Resource
    AppsService appsService;
    @Resource
    WorkPropertise workPropertise;
    @Resource
    BusinessConfigValueService businessConfigValueService;
    @Resource
    OpenApiConfigService openApiConfigService;


    /**
     * 初始化同步数据
     *
     * @param args
     */
    @Override
    public void run(ApplicationArguments args) {
//        appsService.syncYelinlkOncallRoleMappingToJz();

        log.info("精制同步角色、用户至dfs开始,时间为：{}", LocalDateTime.now());
        // 通过精制同步全量角色 设置角色keycloakID
        try {
            appsService.syncRole();
        } catch (Exception e) {
            log.error("同步角色数据异常", e);
        }
        List<SysUserEntity> sysUserEntities = sysUserService.list();
        if (!sysUserEntities.isEmpty()) {
            for (SysUserEntity sysUserEntity : sysUserEntities) {
                // 如果用户不存在keycloakId，则查询jingzhi-manager获取keycloakId
                if (StringUtils.isEmpty(sysUserEntity.getKeycloakId())) {
                    try {
                        Boolean success = appsService.syncKeycloakId(sysUserEntity);
                        if (!success) {
                            // 根据dfs用户创建keycloak用户/设置dfs用户keycloakId
//                            keyCloakService.addUser(sysUserEntity);
                            // 更新用户的keycloakId，设置返回的keycloakId
//                            sysUserService.updateEntity(sysUserEntity);
                            log.error("用户名{}同步keycloakId失败", sysUserEntity.getUsername());
                        }
                    } catch (Exception e) {
                        log.error("同步用户数据异常", e);
                    }
                } /*else {
                    try {
                        // 精制同步修改用户
                        Boolean success = appsService.updateUser(sysUserEntity.getEnabled(), sysUserEntity);
                        if (!success) {
                            keyCloakService.updateUser(sysUserEntity);
                        }
                    } catch (Exception e) {
                        log.error("同步用户数据异常", e);
                    }
                }*/
            }

            // 同步用户-角色绑定关系
//            List<String> userNames = sysUserEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
//            appsService.syncRoleBindUserInfo(userNames);
        }
        //将精制用户同步至dfs
        appsService.syncUserFromJz(sysUserEntities);
        log.info("精制同步角色、用户至dfs结束,时间为：{}", LocalDateTime.now());
    }

}
