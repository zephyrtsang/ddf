package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2023/1/4 17:32
 */
@FeignClient(value = "dfs", path = "/api")
public interface WorkCalendarInterface {

    /**
     * 获取工作日历
     *
     * @param instanceId
     * @param modelType
     * @return
     */
    @GetMapping("/inner/work_calendar/list/work/calendar")
    ResponseData listWorkCalendar(@RequestParam Integer instanceId,
                                  @RequestParam String modelType);

    /**
     * 获取停产日历
     *
     * @param instanceId
     * @param modelType
     * @return
     */
    @GetMapping("/inner/work_calendar/list/down/calendar")
    ResponseData listWorkCalendarDown(@RequestParam Integer instanceId,
                                      @RequestParam String modelType);
}
