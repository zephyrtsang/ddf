package com.yelink.dfs.manager;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.keycloak.AccessTokenResponse;
import com.yelink.dfscommon.config.CustomErrorDecoder;
import com.yelink.dfscommon.config.IgnoreHttpsSSLClient;
import com.yelink.dfscommon.entity.sync.SyncAddInfoEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * 获取精制信息接口
 * decode404 = true 会使用解码器SpringEncoder，解析为返回值对象，而不是抛出异常，
 * 404时解析的对象属性都为null （特殊业务,精制404需作为接口请求成功处理,其他报错为请求失败）
 *
 * @author Chensn
 * @Date 2022/1/5
 */
@FeignClient(name = "apps", url = "${iot.serviceUrl}", /*decode404 = true,*/ configuration = {IgnoreHttpsSSLClient.class, CustomErrorDecoder.class})
public interface YelinkAppsInterface {
//
//    /**
//     * 获取小程序详情
//     *
//     * @param token
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/organization/detail", method = RequestMethod.GET)
//    ResponseData getAppDetail(@RequestHeader(value = "Authorization") String token);

//    /**
//     * pad 注册免密登录用户
//     *
//     * @param freeLoginDTO 是否开启免密登录DTO
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/user/create", method = RequestMethod.POST)
//    void registeredPad(@RequestHeader(value = "Authorization") String token, @RequestBody FreeLoginDTO freeLoginDTO);

//    /**
//     * 全量同步修改角色用户权限信息
//     *
//     * @param syncInfoEntity 同步用户-角色-小程序权限信息实体类
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/role", method = RequestMethod.POST)
//    ResponseData syncRoleUserPermission(@RequestHeader(value = "Authorization") String token, @RequestBody SyncInfoEntity syncInfoEntity);

    /**
     * 增量同步修改角色用户权限信息
     *
     * @param syncAddInfoEntity 同步用户-角色信息实体类
     * @return
     */
    @RequestMapping(value = "/jingzhi/role/userRoleMap", method = RequestMethod.POST)
    ResponseData syncAddRoleUser(@RequestHeader(value = "Authorization") String token, @RequestBody SyncAddInfoEntity syncAddInfoEntity);
//
//    /**
//     * 发送新消息至精制
//     *
//     * @param token
//     * @param appMessageDTO
//     */
//    @RequestMapping(value = "/jingzhi/push/batchMsg", method = RequestMethod.POST)
//    ResponseData pushMessage(@RequestHeader(value = "Authorization") String token, @RequestBody AppMessageDTO appMessageDTO);

//    /**
//     * 通过精制新增keycloak用户
//     *
//     * @param registerEntity
//     */
//    @RequestMapping(value = "/jingzhi/user/account/register", method = RequestMethod.POST)
//    ResponseData addUserByJz(@RequestBody SyncJzUserEntity registerEntity);
//
//
//    @RequestMapping(value = "/jingzhi/user/account/info/{username}", method = RequestMethod.GET)
//    ResponseData getJzUserByUsername(@RequestHeader(value = "Authorization") String token, @PathVariable String username);

//    /**
//     * 更新精制用户
//     *
//     * @param token
//     * @param jzUserInfoDTO
//     */
//    @RequestMapping(value = "/jingzhi/user/account", method = RequestMethod.PUT)
//    ResponseData updateJzUser(@RequestHeader(value = "Authorization") String token, @RequestBody JzUserInfoDTO jzUserInfoDTO);

//    /**
//     * 新增精制角色
//     *
//     * @param token
//     * @param jzRoleInfoDTO
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/role/add", method = RequestMethod.POST)
//    ResponseData addJzRole(@RequestHeader(value = "Authorization") String token, @RequestBody JzRoleInfoDTO jzRoleInfoDTO);

    /**
     * 删除精制角色
     *
     * @param roleName
     * @param tag
     * @return
     */
    @RequestMapping(value = "/jingzhi/role/client", method = RequestMethod.DELETE)
    ResponseData deleteJzRole(@RequestHeader(value = "Authorization") String token, @RequestParam("roleName") String roleName, @RequestParam("tag") String tag);

    @RequestMapping(value = "/jingzhi/auth/oauth/token", method = RequestMethod.GET)
    JSONObject getTokenByJz(@RequestParam("name") String name, @RequestParam("password") String password);

//    /**
//     * 根据角色名称检查精制角色是否存在 **
//     *
//     * @param roleName
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/user/role/check/{roleName}", method = RequestMethod.GET)
//    ResponseData checkJzRoleByName(@RequestHeader(value = "Authorization") String token, @PathVariable String roleName);

//    /**
//     * 调用精制修改密码
//     *
//     * @param token
//     * @param build
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/user/account/resetPassword", method = RequestMethod.PUT)
//    ResponseData resetJzPassword(@RequestHeader(value = "Authorization") String token, @RequestBody JzResetPasswordDTO build);

//    /**
//     * 获取某个角色绑定的小程序|集合信息
//     *
//     * @param token
//     * @param roleId
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/role/apps/{roleId}", method = RequestMethod.GET)
//    ResponseData getRoleBindApps(@RequestHeader(value = "Authorization") String token, @PathVariable String roleId);

//    /**
//     * 获取所有角色时调用
//     *
//     * @param token
//     * @param tag   dfs标识
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/role/client/{tag}", method = RequestMethod.GET)
//    ResponseData syncRoleKeycloakId(@RequestHeader(value = "Authorization") String token, @PathVariable String tag);

//    /**
//     * 获取精制下载地址（apk、windows）
//     *
//     * @return
//     */
//    @RequestMapping(value = "/jingzhi/organization/package", method = RequestMethod.GET)
//    ResponseData getJzDownloadAddr();
}
