package com.yelink.inner.common;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.terminal.AppsEntity;
import com.yelink.dfs.entity.terminal.vo.AppsTokenVo;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserRoleEntity;
import com.yelink.dfs.manager.YelinkAppsInterface;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.AppMessageDTO;
import com.yelink.dfscommon.dto.SyncAddRoleInfoDTO;
import com.yelink.dfscommon.entity.sync.SyncAddInfoEntity;
import com.yelink.dfscommon.entity.sync.SyncJzUserEntity;
import com.yelink.dfscommon.entity.sync.dto.AddUserRespDTO;
import com.yelink.dfscommon.entity.sync.dto.JzResetPasswordDTO;
import com.yelink.dfscommon.entity.sync.dto.JzRoleDeleteDTO;
import com.yelink.dfscommon.entity.sync.dto.JzRoleInfoDTO;
import com.yelink.dfscommon.entity.sync.dto.JzUserInfoDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.inner.entity.AppsToken;
import com.yelink.inner.entity.dto.DataDTO;
import com.yelink.inner.entity.dto.JzRoleDTO;
import com.yelink.inner.entity.dto.JzUserAccountDTO;
import feign.FeignException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author Chensn
 * @description 获取ECM平台信息
 * @Date 2021/6/17
 */
@Service
@Slf4j
public class AppsService {
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private WorkPropertise workPropertise;
    @Resource
    private SysRoleService roleService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private YelinkAppsInterface yelinkAppsInterface;
    @Resource
    private PushProxyService pushProxyService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private OpenApiConfigService openApiConfigService;
    @Resource
    private BusinessConfigValueService businessConfigValueService;
    @Resource
    private SysRoleService sysRoleService;
    @Resource
    private SysUserRoleService sysUserRoleService;
    private final String IOT_USER_ALREADY_EXISTS_CODE = "10505";
    private final String JZ_USER_NAME_ALREADY_EXISTS_CODE = "10021";
    private final String JZ_NO_PERMISSION_ASSIGN_ROLE = "10026";
    private final String JZ_NO_PERMISSION_TO_BIND = "10407";
    private final String JINGZHI_PLATFORM_TOKEN = "JINGZHI_PLATFORM_TOKEN";
    public static final String PAGE_KEY = "page";
    public static final String SIZE_KEY = "size";
    public static final int SIZE = 100;

    /**
     * 获取token
     */
    public String getToken() {
        String accessToken;
        try {
            accessToken = (String) redisTemplate.opsForValue().get(JINGZHI_PLATFORM_TOKEN);
            if (StringUtils.isNotBlank(accessToken)) {
                return accessToken;
            }
            //创建请求对象
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> requestEntity = new LinkedMultiValueMap<>();
            requestEntity.add("grant_type", workPropertise.getJzGrantType());
            requestEntity.add("client_id", workPropertise.getJzClientId());
            requestEntity.add("client_secret", workPropertise.getJzClientSecret());
            HttpEntity<MultiValueMap> request = new HttpEntity<>(requestEntity, httpHeaders);
            ResponseEntity<AppsTokenVo> responseEntity = restTemplate.postForEntity(
                    workPropertise.getJzTokenUrl(), request, AppsTokenVo.class
            );
            AppsToken token = Objects.requireNonNull(responseEntity.getBody()).getData();
            if (token != null) {
                String tokenType = token.getToken_type().substring(0, 1).toUpperCase() + token.getToken_type().substring(1);
                accessToken = tokenType + " " + token.getAccess_token();
                redisTemplate.opsForValue().set(JINGZHI_PLATFORM_TOKEN, accessToken, (long) token.getExpires_in() - 50, TimeUnit.SECONDS);
                return accessToken;
            }
        } catch (Exception e) {
            log.error("获取精制平台token失败", e);
            return null;
        }
        return null;
    }

    /**
     * 用户-角色映射信息到精制平台
     */
    //@Async
    public void syncRoleBindUserInfo(List<String> usernames, String token) {
        if (CollectionUtils.isEmpty(usernames)) {
            return;
        }

        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return;
        }*/
        SyncAddInfoEntity syncAddInfoEntity = new SyncAddInfoEntity();

        List<SyncAddRoleInfoDTO> syncAddRoleInfoDTOS = syncAddPermissionInfo(usernames);
        syncAddInfoEntity.setSyncInfo(syncAddRoleInfoDTOS);
//        try {
        // 同步精制
        syncAddInfoEntity.setTag("dfs");
        /*OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(syncAddInfoEntity)
                .modelCode(OpenApiEnum.SYNC_JZ_ADD_ROLE_USER.getModelCode())
                .interfaceCode(OpenApiEnum.SYNC_JZ_ADD_ROLE_USER.getInterfaceCode())
                .token(ExtApiUtil.getTokenBasedOnContext())
                .build();*/
        ResponseData responseData;
        try {
            responseData = yelinkAppsInterface.syncAddRoleUser(token, syncAddInfoEntity);
        } catch (FeignException.Forbidden e) {
            // 403 需抛出异常
            throw new ResponseException(RespCodeEnum.JZ_NO_PERMISSION_ASSIGN_ROLE);
        }
        if (JZ_NO_PERMISSION_ASSIGN_ROLE.equals(responseData.getCode())) {
            throw new ResponseException(RespCodeEnum.JZ_NO_PERMISSION_ASSIGN_ADMIN_ROLE);
        }

        log.info("同步精制用户-角色信息成功");
        /*} catch (Exception e) {
            log.error("调用精制接口同步用户-角色信息失败", e);
        }*/

    }


    /**
     * 增量同步
     */
    public List<SyncAddRoleInfoDTO> syncAddPermissionInfo(List<String> usernames) {
        List<SyncAddRoleInfoDTO> list = new ArrayList<>();
        for (String username : usernames) {
            List<String> roleNames = new ArrayList<>();
            List<SysRoleEntity> sysRoleEntities = roleService.selectByUsername(username);
            if (!CollectionUtils.isEmpty(sysRoleEntities)) {
                roleNames = sysRoleEntities.stream().map(SysRoleEntity::getName).collect(Collectors.toList());
            }
            list.add(SyncAddRoleInfoDTO.builder().userName(username).roleNames(roleNames).build());
        }
        return list;
    }

    /**
     * 发送精制消息
     *
     * @param userNames 要通知的用户名列表
     * @param msg       要通知的消息
     * @return
     */
    public void sentMessageToJZ(List<String> userNames, String msg) {
        if (CollectionUtils.isEmpty(userNames)) {
            return;
        }
        String serviceId = pushProxyService.getServiceIdByDfsService();
        AppMessageDTO build = AppMessageDTO.builder()
                .data(com.yelink.dfscommon.constant.Constant.DFS_SERVICE_NICK_NAME)
                .description(AppMessageDTO.getDescriptionByMsg(msg))
                .userIds(userNames)
                .serviceNumId(serviceId)
                .build();
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqObject(build)
                .modelCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getModelCode())
                .interfaceCode(OpenApiEnum.PUSH_MESSAGE_TO_JZ.getInterfaceCode())
                .build();
        openApiConfigService.callOpenUrl(openApiDTO);
//        yelinkAppsInterface.pushMessage(getToken(), build);

    }

    public Boolean syncKeycloakId(SysUserEntity sysUserEntity) {
        //查询是否有该用户，存在则同步keycloakId
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .sendReqUrlParam(sysUserEntity.getUsername())
                .modelCode(OpenApiEnum.GET_JZ_USER_BY_USERNAME.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_USER_BY_USERNAME.getInterfaceCode())
                .build();
//            ResponseData byUsername = yelinkAppsInterface.getJzUserByUsername(token, sysUserEntity.getUsername());
        JzUserInfoDTO jzUserInfoDTO = openApiConfigService.callOpenUrlToGetObject(openApiDTO, JzUserInfoDTO.class);
        if (jzUserInfoDTO != null) {
            sysUserEntity.setKeycloakId(jzUserInfoDTO.getUserId());
            sysUserService.updateEntity(sysUserEntity);
            return true;
        }
        return false;
    }

    public void addUserByJz(SysUserEntity sysUserEntity, String token) {
        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return false;
        }*/
        // 获取用户绑定的角色，同步给精制
        List<SysRoleEntity> sysRoleEntities = roleService.selectByUsername(sysUserEntity.getUsername());
        List<String> roleNames = new ArrayList<>();
        if (!CollectionUtils.isEmpty(sysRoleEntities)) {
            roleNames = sysRoleEntities.stream().map(SysRoleEntity::getName).collect(Collectors.toList());
        }
        String mobile = sysUserEntity.getMobile();
        String password;
        if (StringUtils.isNotBlank(sysUserEntity.getPassword())) {
            password = sysUserEntity.getPassword();
        } else if (StringUtils.isNotBlank(mobile)) {
            password = mobile.substring(mobile.length() - 6);
        } else {
            password = "123456";
        }
        SyncJzUserEntity build = SyncJzUserEntity.builder()
                .loginName(sysUserEntity.getUsername())
                .nickName(sysUserEntity.getNickname())
                .email(sysUserEntity.getEmail())
                .password(password)
                .phone(mobile)
                .realmRoles(roleNames)
                .build();
        ResponseData responseData = new ResponseData();
        try {
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .token(token)
                    .sendReqObject(build)
                    .modelCode(OpenApiEnum.ADD_USER_BY_JZ.getModelCode())
                    .interfaceCode(OpenApiEnum.ADD_USER_BY_JZ.getInterfaceCode())
                    .build();
            JSONObject res = openApiConfigService.callOpenUrl(openApiDTO);
            // 如果为空说明服务不可用
            if (res == null) {
                throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
            }
            responseData = JSONArray.parseObject(res.toJSONString(), new TypeReference<ResponseData>() {
            });
            //使用token调用，精制根据调用者做限制
//            responseData = yelinkAppsInterface.addUserByJz(build);
        } catch (HttpClientErrorException.Forbidden e) {
            // 403 需抛出异常
            throw new ResponseException(RespCodeEnum.JZ_NO_PERMISSION_ASSIGN_ROLE);
        } catch (Exception e) {
            log.error("调用精制,新增用户失败", e);
            throw new ResponseException(RespCodeEnum.JINZHI_ADD_USER_FAIL);
//            return false;
        }

        if (ResponseData.JZ_SUCCESS_CODE.equals(responseData.getCode())) {
            AddUserRespDTO addUserRespDTO = JacksonUtil.getResponseObject(responseData, AddUserRespDTO.class);
            sysUserEntity.setKeycloakId(addUserRespDTO.getId());
            sysUserEntity.setImUserName(addUserRespDTO.getImUserName());
            sysUserService.updateEntity(sysUserEntity);
            log.info(OpenApiEnum.ADD_USER_BY_JZ.getDes() + "成功");
        } else if (JZ_NO_PERMISSION_ASSIGN_ROLE.equals(responseData.getCode())) {
            throw new ResponseException(RespCodeEnum.JZ_NO_PERMISSION_ASSIGN_ADMIN_ROLE);
        } else if (IOT_USER_ALREADY_EXISTS_CODE.equals(responseData.getCode())) {
            throw new ResponseException(RespCodeEnum.JINGZHI_ADD_USER_EXIST);
        } else if (JZ_USER_NAME_ALREADY_EXISTS_CODE.equals(responseData.getCode())) {
            // 调用精制用户详情接口，获取keyclockId,更新到dfs的用户表里
            try {
                Boolean success = syncKeycloakId(sysUserEntity);
                if (!success) {
                    log.error("用户名{}同步keycloakId失败", sysUserEntity.getUsername());
                }
            } catch (Exception e) {
                log.error("同步用户数据异常", e);
            }
        } else {
            throw new ResponseException(RespCodeEnum.JINZHI_ADD_USER_FAIL);
        }
//        return false;
    }


    public String addJzRole(SysRoleEntity sysRoleEntity, String token) {
        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return null;
        }*/
        //查询精制角色是否存在
        OpenApiDTO queryRoleDTO = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.GET_JZ_ROLE_LIST.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_ROLE_LIST.getInterfaceCode())
                .build();
        Map<String, String> params = new HashMap<>();
        params.put("roleName", sysRoleEntity.getName());
        queryRoleDTO.setSendReqParam(params);
        DataDTO dataDTO = openApiConfigService.callOpenUrlToGetObject(queryRoleDTO, DataDTO.class);
        List<JzRoleDTO> getByApi = JacksonUtil.convertArray(dataDTO.getItems(), JzRoleDTO.class);
        if (!CollectionUtils.isEmpty(getByApi)) {
            return getByApi.get(0).getRoleId();
        }

        JzRoleInfoDTO build = JzRoleInfoDTO.builder()
                .roleName(sysRoleEntity.getName())
                .remark(sysRoleEntity.getDescription())
                .tag("dfs").build();

        if (StringUtils.isBlank(token)) {
            token = ExtApiUtil.getTokenBasedOnContext();
        }
        try {
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .sendReqObject(build)
                    .modelCode(OpenApiEnum.ADD_JZ_ROLE.getModelCode())
                    .interfaceCode(OpenApiEnum.ADD_JZ_ROLE.getInterfaceCode())
                    .token(token)
                    .build();
            JzRoleInfoDTO roleInfoDTO = openApiConfigService.callOpenUrlToGetObject(openApiDTO, JzRoleInfoDTO.class);
//            JzRoleInfoDTO roleInfoDTO = JacksonUtil.getResponseObject(yelinkAppsInterface.addJzRole(token, build), JzRoleInfoDTO.class);
            return roleInfoDTO.getRoleId();
        } catch (Exception e) {
            log.error("调用精制接口,新增角色失败", e);
            throw new ResponseException(RespCodeEnum.JINZHI_ADD_ROLE_FAIL);
        }
    }

    public Boolean deleteJzRole(SysRoleEntity sysRoleEntity) {
        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return false;
        }*/
        JzRoleDeleteDTO build = JzRoleDeleteDTO.builder()
                .roleName(sysRoleEntity.getName())
                .tag("dfs").build();
        try {
//            Map<String, String> param = CommonUtils.parseAttributeMap(build, "");
//            OpenApiDTO openApiDTO = OpenApiDTO.builder()
//                    .sendReqParam(param)
//                    .modelCode(OpenApiEnum.DELETE_JZ_ROLE.getModelCode())
//                    .interfaceCode(OpenApiEnum.DELETE_JZ_ROLE.getInterfaceCode())
//                    .build();
//            openApiConfigService.callOpenUrl(openApiDTO);
            // 删除精制角色报签名失败，暂时使用token校验方式
            String token = ExtApiUtil.getTokenBasedOnContext();
            yelinkAppsInterface.deleteJzRole(token, build.getRoleName(), build.getTag());
        } catch (Exception e) {
            log.error("调用精制接口,删除角色失败", e);
            return false;
        }
        return true;
    }

    public Boolean resetPassword(String newPassword, String keycloakId) {
        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return false;
        }*/
        JzResetPasswordDTO build = JzResetPasswordDTO.builder().userId(keycloakId).password(newPassword).build();
        try {
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .sendReqObject(build)
                    .modelCode(OpenApiEnum.RESET_JZ_PASSWORD.getModelCode())
                    .interfaceCode(OpenApiEnum.RESET_JZ_PASSWORD.getInterfaceCode())
                    .token(ExtApiUtil.getTokenBasedOnContext())
                    .build();
            openApiConfigService.callOpenUrl(openApiDTO);
            return true;
        } catch (Exception e) {
            log.error("调用精制，重置密码失败");
            throw e;
        }
    }

    public List<String> getRoleBindApps(String keycloakId) {
        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return roleBindApps;
        }*/
        List<String> roleBindApps = new ArrayList<>();

        try {
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .sendReqUrlParam(keycloakId)
                    .modelCode(OpenApiEnum.GET_JZ_ROLE_BIND_APPS.getModelCode())
                    .interfaceCode(OpenApiEnum.GET_JZ_ROLE_BIND_APPS.getInterfaceCode())
                    .token(ExtApiUtil.getTokenBasedOnContext())
                    .build();
            List<AppsEntity> appsEntities = openApiConfigService.callOpenUrlToGetArray(openApiDTO, AppsEntity.class);
            // 解析数据 获取角色绑定的小程序列表
            if (!CollectionUtils.isEmpty(appsEntities)) {
                roleBindApps = appsEntities.stream().map(AppsEntity::getApplicationId).filter(Objects::nonNull).collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("调用精制，获取角色绑定的小程序列表失败");
            return roleBindApps;
        }
        return roleBindApps;

    }

    @Async
    public void syncRole() {
        /*String token = getToken();
        if (StringUtils.isBlank(token)) {
            return false;
        }*/
        try {
            // dfs角色 -> 精制
            /*List<SysRoleEntity> sysRoleEntities = roleService.list();
            for (SysRoleEntity sysRoleEntity : sysRoleEntities) {
                JzRoleInfoDTO build = JzRoleInfoDTO.builder().roleName(sysRoleEntity.getName()).tag("dfs").remark(null).build();
                OpenApiDTO openApiDTO = OpenApiDTO.builder()
                        .sendReqObject(build)
                        .modelCode(OpenApiEnum.ADD_JZ_ROLE.getModelCode())
                        .interfaceCode(OpenApiEnum.ADD_JZ_ROLE.getInterfaceCode())
                        .token(ExtApiUtil.getTokenBasedOnContext())
                        .build();
                openApiConfigService.callOpenUrl(openApiDTO);
//                ResponseData responseData = yelinkAppsInterface.addJzRole(token, build);
            }*/
            boolean syncRoles = Boolean.parseBoolean(businessConfigValueService.getValueByRedis(ConfigConstant.USER_SYNC_CONFIG_SYNC_FROM_JZ_ROLE_ENABLE));
            // dfs角色设置keycloakId
            List<JzRoleDTO> jzRoleAccountDTOS = getJzRoleAccountDTOS();
            for (JzRoleDTO jzRoleEntity : jzRoleAccountDTOS) {
                String name = jzRoleEntity.getRoleName();
                SysRoleEntity sysRoleEntity = roleService.lambdaQuery().eq(SysRoleEntity::getName, name).one();
                if (sysRoleEntity != null) {
                    sysRoleEntity.setKeycloakId(jzRoleEntity.getRoleId());
                    roleService.updateById(sysRoleEntity);
                } else if (syncRoles) {
                    //精制角色 -> dfs
                    SysRoleEntity build = SysRoleEntity.builder()
                            .name(name)
                            .keycloakId(jzRoleEntity.getRoleId())
                            .allWorkCenter(false)
                            .id(null).build();
                    roleService.save(build);
                }
            }
//            return true;
        } catch (Exception e) {
            log.error("调用精制同步角色失败: {}", e.getMessage());
//            return false;
        }
    }

    /**
     * 分页查选所有角色
     *
     * @return
     */
    private List<JzRoleDTO> getJzRoleAccountDTOS() {
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.GET_JZ_ROLE_LIST.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_ROLE_LIST.getInterfaceCode())
                .build();
        Map<String, String> params = new HashMap<>();
        params.put(SIZE_KEY, String.valueOf(SIZE));
        params.put("roleName", "");
        openApiDTO.setSendReqParam(params);
        List<JzRoleDTO> jzRoleEntities = new ArrayList<>();
        int page = 1;
        int resultSize = SIZE;
        while (resultSize == SIZE) {
            params.put(PAGE_KEY, String.valueOf(page));
            DataDTO dataDTO = openApiConfigService.callOpenUrlToGetObject(openApiDTO, DataDTO.class);
            List<JzRoleDTO> getByApi = JacksonUtil.convertArray(dataDTO.getItems(), JzRoleDTO.class);
            jzRoleEntities.addAll(getByApi);
            resultSize = getByApi.size();
            page++;
        }

        return jzRoleEntities;
    }

    /**
     * yelinkoncall用户安装部署到“DFS系统运维”角色和“精制系统管理员”角色
     */
    public void syncYelinlkOncallRoleMappingToJz() {

        List<String> roleNames = new ArrayList<>();
        roleNames.add("精制-系统管理员");
        roleNames.add("系统运维");
        SyncAddRoleInfoDTO build = SyncAddRoleInfoDTO.builder().roleNames(roleNames).userName("yelinkoncall").build();
        ArrayList<SyncAddRoleInfoDTO> syncAddRoleInfoDTOS = new ArrayList<>();
        syncAddRoleInfoDTOS.add(build);
        SyncAddInfoEntity syncAddInfoEntity = SyncAddInfoEntity.builder().tag("dfs").syncInfo(syncAddRoleInfoDTOS).build();
        try {
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .sendReqObject(syncAddInfoEntity)
                    .modelCode(OpenApiEnum.SYNC_JZ_ADD_ROLE_USER.getModelCode())
                    .interfaceCode(OpenApiEnum.SYNC_JZ_ADD_ROLE_USER.getInterfaceCode())
                    .token(ExtApiUtil.getTokenBasedOnContext())
                    .build();
            openApiConfigService.callOpenUrl(openApiDTO);
//            yelinkAppsInterface.syncAddRoleUser(getToken(), syncAddInfoEntity);
        } catch (Exception e) {
            log.error("yelinkoncall用户同步精制角色失败");
        }
    }

    /**
     * 获取精制下载地址
     */
    public ResponseData getJzDownloadAddr() {
        try {
            OpenApiDTO openApiDTO = OpenApiDTO.builder()
                    .modelCode(OpenApiEnum.GET_JZ_DOWNLOAD_ADDR.getModelCode())
                    .interfaceCode(OpenApiEnum.GET_JZ_DOWNLOAD_ADDR.getInterfaceCode())
                    .build();
//            return yelinkAppsInterface.getJzDownloadAddr();
            JSONObject res = openApiConfigService.callOpenUrl(openApiDTO);
            // 如果为空说明服务不可用
            if (res == null) {
                throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
            }
            return JSONArray.parseObject(res.toJSONString(), new TypeReference<ResponseData>() {
            });
        } catch (Exception e) {
            log.error("获取精制下载地址失败", e);
        }
        return null;
    }

    public void syncUserFromJz(List<SysUserEntity> sysUserEntities) {
        boolean syncUsers = Boolean.parseBoolean(businessConfigValueService.getValueByRedis(ConfigConstant.USER_SYNC_CONFIG_SYNC_FROM_JZ_USER_ENABLE));
        if (!syncUsers) {
            return;
        }
        List<String> existUser = sysUserEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());

        try {
            List<JzUserAccountDTO> jzUserEntities = getJzUserAccountDTOS();
            for (JzUserAccountDTO jzUser : jzUserEntities) {
                if (existUser.contains(jzUser.getLoginName())) {
                    continue;
                }
                SysUserEntity build = SysUserEntity.builder()
                        .username(jzUser.getLoginName())
                        .nickname(StringUtils.isNotBlank(jzUser.getNickName()) ? jzUser.getNickName() : jzUser.getLoginName())
                        .password(Constant.BLANK)
                        .departmentName(Constant.BLANK)
                        .keycloakId(jzUser.getUserId())
                        .creatByJz(true)
                        .mobile(jzUser.getPhone())
                        .email(jzUser.getEmail())
                        .compId(1)
                        .build();
                build.setCreateTime(new Date());
                build.setUpdateTime(new Date());
                try {
                    sysUserService.save(build);
                } catch (Exception e) {
                    log.error("精制用户：" + jzUser.getLoginName() + "同步至dfs异常", e);
                }
                if (!CollectionUtils.isEmpty(jzUser.getRealmRoles())) {
                    List<SysUserRoleEntity> userRoleEntities = new ArrayList<>();
                    for (String realmRole : jzUser.getRealmRoles()) {
                        SysRoleEntity one = sysRoleService.lambdaQuery().eq(SysRoleEntity::getName, realmRole).one();
                        if (one == null) {
                            continue;
                        }
                        userRoleEntities.add(SysUserRoleEntity.builder().roleId(one.getId()).userId(build.getId()).build());
                    }
                    sysUserRoleService.saveBatch(userRoleEntities);
                }
            }
        } catch (Exception e) {
            log.error("精制用户同步至dfs", e);
        }
    }

    private List<JzUserAccountDTO> getJzUserAccountDTOS() {
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.GET_JZ_USER_LIST.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_USER_LIST.getInterfaceCode())
                .build();
        Map<String, String> params = new HashMap<>();
        params.put(SIZE_KEY, String.valueOf(SIZE));
        openApiDTO.setSendReqParam(params);
        List<JzUserAccountDTO> jzUserEntities = new ArrayList<>();
        int page = 1;
        int resultSize = SIZE;
        while (resultSize == SIZE) {
            params.put(PAGE_KEY, String.valueOf(page));
            DataDTO dataDTO = openApiConfigService.callOpenUrlToGetObject(openApiDTO, DataDTO.class);
            List<JzUserAccountDTO> getByApi = JacksonUtil.convertArray(dataDTO.getItems(), JzUserAccountDTO.class);
            jzUserEntities.addAll(getByApi);
            resultSize = getByApi.size();
            page++;
        }

        return jzUserEntities;
    }
}
