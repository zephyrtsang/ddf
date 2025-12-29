package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zhenghengqiu
 * 工位统一调用接口
 * @Date 2022/7/28 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface FacilitiesInterface {

    /**
     * 根据产线ids查询工位列表
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/facilities/list")
    ResponseData getListByLindIds(@RequestBody WorkOrderReqDTO dto);

    /**
     * 根据工位ids查询工位列表
     *
     * @param fids
     * @return
     */
    @RequestMapping("/inner/facilities/list/by/fid")
    ResponseData getListByFids(@RequestBody List<Integer> fids);

    /**
     * 根据工位facNames查询工位ID列表
     *
     * @param facNames
     * @return
     */
    @RequestMapping("/inner/facilities/list/by/names")
    ResponseData getListByFacNames(@RequestBody List<String> facNames);

    /**
     * 判断是否支持同时采集多个工单
     *
     * @param fid
     * @return
     */
    @RequestMapping("/inner/is_cal_concurrently")
    ResponseData getIsCalConcurrently(@RequestParam Integer fid);

    /**
     * 根据工位facName查询工位ID
     *
     * @param facCode
     * @return
     */
    @RequestMapping("/inner/facilities/get/by/code")
    ResponseData getByFacCode(@RequestParam String facCode);


    /**
     * 根据工位facName查询工位名称
     *
     * @param facCode
     * @return
     */
    @RequestMapping("/inner/facilities/get/name/by/code")
    ResponseData getNameByFacCode(@RequestParam String facCode);
}
