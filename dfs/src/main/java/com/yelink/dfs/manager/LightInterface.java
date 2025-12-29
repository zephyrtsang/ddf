package com.yelink.dfs.manager;

import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.constant.aode.LightDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 入库告警指示灯接口
 *
 * @author huangxiaocheng
 * @Date 2021-12-06 11:46
 */

@FeignClient(name = "iot", url = "${iot.serviceUrl}")
public interface LightInterface {

    /**
     * 控制指示灯
     *
     * @param lightDTO
     * @return
     */
    @RequestMapping(value = "/device/device/controlTricolor", method = RequestMethod.POST)
    ResponseData controlTricolor(@RequestBody LightDTO lightDTO);

}
