package com.yelink.dfscommon.api.scr;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author xiong
 * scr对外调用接口
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs-scr", path = "/scr")
public interface ScrOutInterface {

    /**
     * 获取近七天生产的不良数和完成量(yml可配置天数)-产量统计
     *
     * @param
     * @return
     */
    @GetMapping("/home/unqualified/finish/count")
    ResponseData getUnqualifiedAndFinishCountOnDay(@RequestParam(value = "date", required = false) String dateIn);

}
