package com.yelink.inner.manager;

import com.yelink.dfscommon.config.CustomErrorDecoder;
import com.yelink.dfscommon.config.IgnoreHttpsSSLClient;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.constant.iot.CommandDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 调用IOT接口
 *
 * @author shenzm
 * @Date 2022/11/8
 */
@FeignClient(name = "iot", url = "${iot.commandUrl}", /*decode404 = true,*/ configuration = {IgnoreHttpsSSLClient.class, CustomErrorDecoder.class})
public interface YelinkiotInterface {

    /**
     * 点亮电子料架指示灯
     *
     * @param token
     * @return
     */
    @RequestMapping(value = "/device/device/command", method = RequestMethod.POST)
    ResponseData command(@RequestHeader(value = "Authorization") String token, @RequestBody CommandDTO commandDTO);

}
