package com.yelink.dfs.service.impl.keycloak;


//import com.yelink.dfs.config.keycloak.KeycloakAdminClient;
//import com.yelink.dfs.service.keycloak.KeyCloakService;
//import org.keycloak.admin.client.Keycloak;
//import org.keycloak.admin.client.resource.RealmResource;
//import org.keycloak.admin.client.resource.UserResource;
//import org.keycloak.admin.client.resource.UsersResource;
//import org.keycloak.representations.idm.CredentialRepresentation;
//import org.keycloak.representations.idm.RoleRepresentation;
//import org.keycloak.representations.idm.UserRepresentation;

//import javax.ws.rs.core.Response;


/**
 * @Description: keyCloak的业务逻辑
 * @Author: SQ
 * @Date: 2021/11/24 11:58
 * @Version:1.0
 */
//@Slf4j
//@Service
//public class KeyCloakServiceImpl implements KeyCloakService {
//
//    /*@Autowired
//    private WorkPropertise workPropertise;
//    @Autowired
//    private SysUserService userService;
//    @Autowired
//    private KeycloakAdminClient keycloakAdminClient;*/
//
//    /**
//     * 修改：创建用户由调用keycloak——直接调用精制的创建用户接口
//     *
//     * @param sysUserEntity
//     * @return
//     */
//    @Override
//    public SysUserEntity addUser(SysUserEntity sysUserEntity) {
//        RealmResource realmResource = keycloakAdminClient.getEdge();
//        UsersResource userResource = realmResource.users();
//        UserRepresentation newUser = new UserRepresentation();
//        // 构建用户信息用户——密码在创建完用户之后进行设置密码
//        buildUserRepresentation(newUser, sysUserEntity);
//        // 创建用户
//        Response createUserResponse = userResource.create(newUser);
//        // 判断创建用户状态
//        Response.StatusType createUserStatus = createUserResponse.getStatusInfo();
//        // 返回请求的地址
//        URI location = createUserResponse.getLocation();
//        String userId;
//        if (Response.Status.CREATED.getStatusCode() == createUserStatus.getStatusCode()) {
//            log.info("keycloak client 创建用户成功，创建用户的URI：{}", location);
//            // 获取用户id
//            userId = createUserResponse.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
//            // 设置密码
//            CredentialRepresentation passwordCred = new CredentialRepresentation();
//            passwordCred.setTemporary(false);
//            passwordCred.setType(CredentialRepresentation.PASSWORD);
//            if (StringUtils.isNotBlank(sysUserEntity.getPassword())) {
//                passwordCred.setValue(sysUserEntity.getPassword());
//            } else if (StringUtils.isNotBlank(sysUserEntity.getMobile())) {
//                passwordCred.setValue(sysUserEntity.getMobile().substring(sysUserEntity.getMobile().length() - 6));
//            } else {
//                passwordCred.setValue("123456");
//            }
//            userResource.get(userId).resetPassword(passwordCred);
//            sysUserEntity.setKeycloakId(userId);
//            log.info("keycloak client 同步创建{}用户成功", sysUserEntity.getUsername());
//        } else if (Response.Status.CONFLICT.getStatusCode() == createUserStatus.getStatusCode()) {
//            // 如果用户已经存在，则获取keycloak客户端的用户id
//            String username = sysUserEntity.getUsername();
//            List<UserRepresentation> search = realmResource.users().search(sysUserEntity.getUsername());
//            search = search.stream().filter(userRepresentation ->
//                    userRepresentation.getUsername().equalsIgnoreCase(username)).collect(Collectors.toList());
//            if (search.size() > 0) {
//                UserRepresentation userRepresentation = search.get(0);
//                userId = userRepresentation.getId();
//                sysUserEntity.setKeycloakId(userId);
//            }
//            log.info("keycloak client 同步获取{}用户keycloak id成功，密码未重置", sysUserEntity.getUsername());
//        } else {
//            log.error("同步{}用户异常", sysUserEntity.getUsername());
//        }
//        return sysUserEntity;
//    }
//
//    @Override
//    public void updateUser(SysUserEntity sysUserEntity) {
//        RealmResource realmResource = keycloakAdminClient.getEdge();
//        UsersResource userResource = realmResource.users();
//        UserRepresentation newUser = new UserRepresentation();
//        buildUserRepresentation(newUser, sysUserEntity);
//        // 进行用户信息的更新
//        try {
//            userResource.get(sysUserEntity.getKeycloakId()).update(newUser);
//        } catch (Exception e) {
//            log.error("keyclaok客户端修改用户异常: {}", e.getMessage());
//            throw new ResponseException(RespCodeEnum.KC_USER_UPDATE_EXCEPTION);
//        }
//    }
//
//
//    @Override
//    public void resetPassword(SysUserEntity sysUserEntity, String newPassword) {
//        try {
//            RealmResource edge = keycloakAdminClient.getEdge();
//            UsersResource users = edge.users();
//            UserResource userResource = users.get(sysUserEntity.getKeycloakId());
//            CredentialRepresentation credentialRepresentation = new CredentialRepresentation();
//            credentialRepresentation.setTemporary(false);
//            credentialRepresentation.setType(CredentialRepresentation.PASSWORD);
//            credentialRepresentation.setValue(newPassword);
//            // 重置用户密码
//            userResource.resetPassword(credentialRepresentation);
//        } catch (Exception e) {
//            log.error("keyclaok客户端重置密码异常：", e);
//            throw new ResponseException(RespCodeEnum.KC_USER_RESSET_EXCEPTION);
//        }
//    }
//
//
//    public void addKeycloakRole(SysRoleEntity sysRoleEntity) {
//        Keycloak keycloak = keycloakAdminClient.getKeycloak();
//        // 创建域角色
//        addRealmRole(keycloak, sysRoleEntity);
//
//    }
//
//
//    private void addRealmRole(Keycloak keycloak, SysRoleEntity roleEntity) {
//        List<RoleRepresentation> roleRepresentations = keycloak.realm(workPropertise.getRealm()).roles().list();
//        boolean hasRepeat = roleRepresentations.stream().anyMatch(o -> o.getName().equals(roleEntity.getName()));
//        if (!hasRepeat) {
//            // 创建keycloak域角色
//            RoleRepresentation role = new RoleRepresentation();
//            role.setName(roleEntity.getName());
//            role.setDescription("dfsRole");
//            role.setComposite(false);
//            keycloak.realm(workPropertise.getRealm()).roles().create(role);
//        }
//    }
//
//
//    @Override
//    public void changeStatus(String enable, SysUserEntity sysUserEntity) {
//        try {
//            RealmResource realmResource = keycloakAdminClient.getEdge();
//            UsersResource userResource = realmResource.users();
//            UserRepresentation newUser = new UserRepresentation();
//            boolean status = ENABLE.equals(enable);
//            newUser.setEnabled(status);
//            SysUserEntity userEntity = userService.selectByUsername(sysUserEntity.getUsername());
//            userResource.get(userEntity.getKeycloakId()).update(newUser);
//        } catch (Exception e) {
//            log.error("keycloak客户端用户启用禁用状态异常:", e);
//            throw new ResponseException(RespCodeEnum.KC_USER_ENABLE_EXCEPTION);
//        }
//    }
//
//    /**
//     * 构建同步keycloak用户的实体类UserRepresentation
//     *
//     * @param newUser
//     * @param sysUserEntity
//     * @return
//     */
//    private void buildUserRepresentation(UserRepresentation newUser, SysUserEntity sysUserEntity) {
//        Boolean dfsEnable = EnabledEnum.getEnabledByCode(sysUserEntity.getEnabled());
//        newUser.setUsername(sysUserEntity.getUsername());
//        newUser.setEnabled(dfsEnable);
//        // 将nickName存入firstName中
//        newUser.setFirstName(sysUserEntity.getNickname());
//    }
//
//
//}
