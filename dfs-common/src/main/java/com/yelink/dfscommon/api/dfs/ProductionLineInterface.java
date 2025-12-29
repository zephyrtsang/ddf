package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

/**
 * 调用dfs产线统一接口
 * @author zm
 * @date 2023-02-16
 **/
@FeignClient(value = "dfs", path = "/api")
public interface ProductionLineInterface {

    /**
     * 获取产线列表
     * @return
     */
    @RequestMapping(value = "/inner/get/product/line", method = RequestMethod.GET)
    ResponseData getProductLine();

    /**
     * 通过产线名称获取产线列表
     * @param collect
     * @return
     */
    @RequestMapping(value = "/inner/get/product/line/by/names", method = RequestMethod.GET)
    ResponseData getProductLineByNames(@RequestParam  Set<String> collect);

    /**
     * 通过产线名称获取产线列表
     * @param lineName
     * @return
     */
    @RequestMapping(value = "/inner/get/product/line/by/name", method = RequestMethod.GET)
    ResponseData getProductLineByName(@RequestParam String lineName);
}
