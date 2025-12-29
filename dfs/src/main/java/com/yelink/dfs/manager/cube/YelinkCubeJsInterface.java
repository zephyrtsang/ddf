package com.yelink.dfs.manager.cube;

import com.yelink.dfs.config.CubeDecoder;
import com.yelink.dfscommon.config.IgnoreHttpsSSLClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;


/**
 * @description: CubeJs接口调用
 * @author:
 * @time: 2022/11/2
 */
@FeignClient(name = "cubeJs", url = "${cubeJs.requestHost}", path = "/cubejs-api/v1", configuration = {CubeDecoder.class, IgnoreHttpsSSLClient.class})
public interface YelinkCubeJsInterface {


    /**
     * 获取数据
     *
     * @param queryDTO
     * @return
     */
    @RequestMapping(value = "/load", method = RequestMethod.POST)
    CubeDTO getData(CubeQueryDTO queryDTO);


}
