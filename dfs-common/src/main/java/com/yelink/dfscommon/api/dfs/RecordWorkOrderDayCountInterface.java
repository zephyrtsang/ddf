package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.RecordWorkOrderDayCountDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/22
 */
@FeignClient(value = "dfs", path = "/api")
public interface RecordWorkOrderDayCountInterface {

    /**
     * 通过时间和产线更新工单每日完成量
     *
     * @param build
     */
    @RequestMapping("/inner/work_order/day/count/update")
    void saveOrUpdateByTimeAndLine(@RequestBody RecordWorkOrderDayCountDTO build);

    /**
     * 获取指定日期的记录
     *
     * @param date
     * @return
     */
    @RequestMapping(value = "/inner/work/order/day/count/date", method = RequestMethod.GET)
    ResponseData getByDate(@RequestParam(value = "date") Long date);

    /**
     * 获取指定日期之后的记录
     *
     * @param gridId
     * @param dateAfter
     * @return
     */
    @RequestMapping(value = "/inner/work/order/day/count/after/date", method = RequestMethod.GET)
    ResponseData getByGridAndDate(@RequestParam(value = "gridId", required = false) Integer gridId,
                                  @RequestParam(value = "dateAfter") Long dateAfter);
}
