package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.ParseException;

/**
 * 调用dfs产线产量统一接口
 * @author liangyurong
 * @date 2022-08-10
 **/
@FeignClient(value = "dfs", path = "/api")
public interface ProductionLineOutputInterface {

    /**
     * 产线信息
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     * @throws ParseException
     */
    @RequestMapping(value = "/inner/get/line/info", method = RequestMethod.GET)
    ResponseData getLineInfo(@RequestParam(value = "gid") Integer gid,
                             @RequestParam(value = "startDate", required = false) String startDate,
                             @RequestParam(value = "endDate", required = false) String endDate);


}
