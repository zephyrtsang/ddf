package com.yelink.dfs.manager;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * @description: ccu接口调用
 * @author: shuang
 * @time: 2022/11/2
 */
@FeignClient(name = "video", url = "${ccu.requestHost}")
public interface YelinkCcuInterface {


    /**
     * 获取token
     * @param username
     * @param password
     * @return
     */
    @RequestMapping(value = "/ccu/auth/oauth/token/password", method = RequestMethod.POST)
    ResponseData getToken(@RequestParam String username,@RequestParam String password);


    /**
     * 任务新建接口
     * @param token
     * @param params 参数key命名为tempId ：展厅环境测试模板ID用11，展厅正式演示模板ID用14。用正式模板ID创建任务需现场测试。
     *               比如{"tempId":11}
     * @return
     */
    @RequestMapping(value = "/ccu/core/task/add", method = RequestMethod.POST)
    ResponseData taskAdd(@RequestHeader(value = "Authorization") String token, @RequestBody Map<String, Object> params);


}
