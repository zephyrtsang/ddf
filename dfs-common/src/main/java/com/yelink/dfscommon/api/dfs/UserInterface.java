package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author xiong
 * @description: 调用dfs用户模块工单统一接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface UserInterface {

    /**
     * 获取登录用户名
     *
     * @return
     * @author
     */
    @RequestMapping("/inner/username/get")
    ResponseData getUserName();

    @RequestMapping("/username/get")
    ResponseData originGetUserName();

    /**
     * 获取用户中文名
     *
     * @param userName
     * @return
     */
    @RequestMapping("/inner/nickname/get")
    ResponseData getUserNickName(@RequestParam(value = "userName", required = false) String userName);

    /**
     * 获取用户列表
     *
     * @return
     * @author
     */
    @RequestMapping("/inner/list")
    ResponseData selectList();

    /**
     * 获取用户中文名
     *
     * @param userNames
     * @return
     */
    @RequestMapping(value = "/inner/username/list", method = RequestMethod.POST)
    ResponseData getUserNickNameMap(@RequestBody List<String> userNames);

    /**
     * 获取用户列表
     *
     * @return
     */
    @RequestMapping(value = "/inner/user/list", method = RequestMethod.GET)
    ResponseData getUserList();

    /**
     * 获取用户列表
     *
     * @param username
     * @return
     */
    @GetMapping(value = "/inner/get/user")
    ResponseData getUserByUsername(@RequestParam(value = "username", required = false) String username);

    /**
     * 通过用户账号集合查询列表
     *
     * @param usernames
     * @return
     */
    @PostMapping(value = "/inner/get/user/by_username")
    ResponseData selectByUsernames(@RequestBody String[] usernames);

    /**
     * 通过用户id集合查询列表
     *
     * @param userIds
     * @return
     */
    @PostMapping(value = "/inner/get/user/by_ids")
    ResponseData selectByIds(@RequestBody List<Integer> userIds);

    /**
     * 通过用户昵称模糊查询用户列表
     *
     * @param nickName
     * @return
     */
    @GetMapping(value = "/inner/list/user/like/nick")
    ResponseData listUserLikeNick(@RequestParam String nickName);

    /**
     * 通过用户手机模糊查询用户列表
     *
     * @param phone
     * @return
     */
    @GetMapping(value = "/inner/list/user/like/phone")
    ResponseData listUserLikePhone(@RequestParam String phone);

    /**
     * 获取用户签名
     *
     * @param userName
     * @return
     */
    @RequestMapping("/inner/user/signature")
    ResponseData getSignatureUrlByUsername(@RequestParam(value = "userName", required = false) String userName);

    /**
     * 获取用户签名map
     *
     * @param userNames
     * @return
     */
    @RequestMapping(value = "/inner/user/signature/map", method = RequestMethod.POST)
    ResponseData getSignatureUrlMap(@RequestBody List<String> userNames);

}
