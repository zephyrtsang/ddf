package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author
 * @date 2022-08-10
 **/
@FeignClient(value = "dfs", path = "/api")
public interface LineModelWorkOrderInterface {

    /**
     * 产线类型下当天数据
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/today/data", method = RequestMethod.GET)
    ResponseData getTodayData(@RequestParam(value = "lineModelId") Integer lineModelId);

    /**
     * 产线模型报工记录
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/today/report/data", method = RequestMethod.GET)
    ResponseData getTodayReportData(@RequestParam(value = "lineModelId") Integer lineModelId);

    /**
     * 产线查出信息
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/line/product/data", method = RequestMethod.GET)
    ResponseData getLineProductData(@RequestParam(value = "lineModelId") Integer lineModelId);

    /**
     * 上工序流转超时
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/previous/procedure/overtime", method = RequestMethod.GET)
    ResponseData getPreviousProcedureOvertimeData(@RequestParam(value = "lineModelId") Integer lineModelId);

    /**
     * 上工序流转未超时
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/previous/procedure/normal", method = RequestMethod.GET)
    ResponseData getPreviousProcedureNormalData(@RequestParam(value = "lineModelId") Integer lineModelId);

    /**
     * 下工序流转超时
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/next/procedure/overtime", method = RequestMethod.GET)
    ResponseData getNextProcedureOvertimeData(@RequestParam(value = "lineModelId") Integer lineModelId);

    /**
     * 下工序流转未超时
     *
     * @param lineModelId
     * @return
     */
    @RequestMapping(value = "/inner/get/next/procedure/normal", method = RequestMethod.GET)
    ResponseData getNextProcedureNormalData(@RequestParam(value = "lineModelId") Integer lineModelId);
}
