package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/1/4 17:57
 */
@FeignClient(value = "dfs", path = "/api")
public interface CapacityInterface {

    /**
     * 默认产能
     *
     * @return
     */
    @GetMapping("/inner/capacity/default")
    ResponseData getDefaultCapacity();

    /**
     * 该产品在该产线上的产能
     *
     * @param lineCode
     * @param code
     * @return
     */
    @GetMapping("/inner/capacity/get")
    ResponseData getCapacity(@RequestParam String lineCode,
                             @RequestParam String code);

    /**
     * 批量获取生产订单的单件理论工时
     * @param allProductOrderNumbers 生产订单集合
     * @return 订单号-单件理论工时 Map
     */
    @PostMapping("/inner/productOrder/theoryHour")
    ResponseData getTheoryHourMap(@RequestBody List<String> allProductOrderNumbers);

}
