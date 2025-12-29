package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.ShiftListDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author zengzhengfu
 * @description: 调用dfs工单统一接口
 * @time 2021/3/6 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface ShiftInterface {

    /**
     * 获取班次
     *
     * @param id
     * @return
     */
    @RequestMapping("/inner/shift/select")
    ResponseData selectById(@RequestParam(value = "id") Integer id);

    /**
     * 获取所有班次
     * @return 出参
     */

    @PostMapping("/inner/shift/list")
    ResponseData listAll(@RequestBody ShiftListDTO dto);


    /**
     * 获取班次
     *
     * @return
     */
    @RequestMapping("/inner/shift/get/work/time")
    ResponseData getWorkShitByTime(@RequestParam Long date,@RequestParam Long shiftDate);

    /**
     * 获取一段时间内理论休息时间列表
     *
     * @return
     */
    @RequestMapping("/inner/shift/stop/time")
    ResponseData getStopShitByTime(@RequestParam Long startDate,@RequestParam Long endDate);
}
