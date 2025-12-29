package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author xiong
 * 产线同意调用接口
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface LineInterface {

    /**
     * 获取产线信息
     *
     * @param id
     * @return
     */
    @RequestMapping("/inner/get/line/{id}")
    ResponseData getLineDetail(@PathVariable(value = "id") Integer id);

    /**
     * 获取产线列表
     *
     * @return
     */
    @RequestMapping("/inner/line/list")
    ResponseData getLineList();

    /**
     * 获取产线entity
     *
     * @param lineId
     * @return
     */
    @RequestMapping("/inner/line/one")
    ResponseData getSimpleEntity(@RequestParam(value = "lineId") Integer lineId);

    /**
     * 查询工位所在产线
     *
     * @param fid
     * @return
     */
    @RequestMapping("/inner/line/fid")
    ResponseData getLineEntityByFid(@RequestParam(value = "fid") Integer fid);

    /**
     * 通过产线编号获取产线信息
     *
     * @param lineCode
     * @return
     */
    @RequestMapping("/inner/line/code")
    ResponseData getByLineCode(@RequestParam(value = "lineCode") String lineCode);


    /**
     * 获取最新的报工记录
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/line/report/last")
    ResponseData getLastReportLine(@RequestBody WorkOrderReqDTO dto);

    /**
     * 获取最新的节拍记录
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/line/beat/last")
    ResponseData getLastLineBeat(@RequestBody WorkOrderReqDTO dto);

    /**
     * 获取产线列表
     *
     * @param lineIds
     * @return
     */
    @RequestMapping(value = "/inner/line/list/ids", method = RequestMethod.POST)
    ResponseData listByIds(@RequestBody List<Integer> lineIds);

    /**
     * 模糊查询产线id
     *
     * @param lineName
     * @return
     */
    @RequestMapping(value = "/inner/line/list/by/name", method = RequestMethod.GET)
    ResponseData listIdsByName(@RequestParam String lineName);

    /**
     * 获取产线列表
     *
     * @param lineCodes
     * @return
     */
    @RequestMapping(value = "/inner/line/list/codes", method = RequestMethod.POST)
    ResponseData listByCodes(@RequestBody List<String> lineCodes);

    /**
     * 工作中心id 查询产线
     *
     * @param workCenterId
     * @return
     */
    @GetMapping(value = "/inner/list/by/work_center_id")
    ResponseData listByWorkCenterId(@RequestParam Integer workCenterId);
}
