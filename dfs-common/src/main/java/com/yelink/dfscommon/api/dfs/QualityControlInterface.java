package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author yejiarun
 * @description: 调用dfs质检分析接口
 * @time 2021/07/28
 */
@FeignClient(value = "dfs", path = "/api")
public interface QualityControlInterface {

    /**
     * 获取质量分析曲线
     *
     * @param start
     * @param end
     * @param lines
     * @param materialCodes
     * @return
     */
    @RequestMapping("/qc/curve")
    ResponseData getQCLine(@RequestParam(value = "lineType") String lineType,
                           @RequestParam(value = "start", required = false) String start,
                           @RequestParam(value = "end", required = false) String end,
                           @RequestParam(value = "lines", required = false) String lines,
                           @RequestParam(value = "materialCodes", required = false) String materialCodes);

    /**
     * 根据产线类型获取产线
     *
     * @param lineType
     * @return
     */
    @RequestMapping("/set/pass/standard")
    ResponseData getLinesAndCodesByType(@RequestParam(value = "lineType") String lineType);

    @RequestMapping("/qc/line")
    void setStandard(@RequestBody Object o);

    @RequestMapping("/get/pass/standard")
    ResponseData getPassStandard(@RequestParam(value = "lineType") String lineType);
}
