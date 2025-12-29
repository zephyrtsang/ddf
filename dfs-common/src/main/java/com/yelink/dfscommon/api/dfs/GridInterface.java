package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author xiong
 * 车间调用接口
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface GridInterface {


    /**
     * 获取车间entity
     *
     * @param gridId
     * @return
     */
    @RequestMapping("/inner/get/grid")
    ResponseData getSimpleEntity(@RequestParam(value = "gridId") Integer gridId);

    /**
     * 获取车间entity
     *
     * @param gridCode
     * @return
     */
    @RequestMapping("/inner/get/grid/by/code")
    ResponseData getSimpleEntityByCode(@RequestParam(value = "gridCode") String gridCode);

    /**
     * * 分页获取设备的生产工单列表
     *      * 条件如下：
     *             * 1. 生产工单状态为生效、投产、挂起；
     *             * 2. 生产工单状态为完成，完成时间为当天(0-24);
     * @param current
     * @param size
     * @param gridId
     * @return
     */
    @RequestMapping("/inner/grid/work/order/page")
    ResponseData workOrderByPage(@RequestParam(value = "gridId")Integer gridId,
                                 @RequestParam(value = "current", required = false,defaultValue = "1") Integer current,
                                 @RequestParam(value = "size", required = false,defaultValue = "10") Integer size);

    /**
     * * 统计设备下的生产工单数量情况：生产中、已完成、待生产
     *      * 统计条件如下：
     *      * 1. 生产工单状态为生效、投产、挂起；
     *      * 2. 生产工单状态为完成，完成时间为当天(0-24);
     * @param gridId
     * @return
     */
    @RequestMapping("/inner/grid/state/classification")
    ResponseData statusClassification(@RequestParam(value = "gridId")Integer gridId);

    /**
     * 通过工厂ID查询车间
     * @param dto
     * @return
     */
    @RequestMapping("/inner/grid/page")
    ResponseData gridByAid(@RequestBody DeviceReqDTO dto);

    /**
     * 通过gridCodes查询对应车间
     *
     * @param gridCodes
     * @return
     */
    @PostMapping("/inner/grid/list")
    ResponseData listGridByCodes(@RequestBody List<String> gridCodes);

    /**
     * 获取所有的车间
     * @param
     * @return
     */
    @RequestMapping("/inner/grid/all/list")
    ResponseData getAllGridList();

    /**
     * 通过gridNames查询对应车间
     *
     * @param gridName
     * @return
     */
    @PostMapping("/inner/get/grid/by/name")
    ResponseData getGridByName(@RequestParam String gridName);

    /**
     * 通过gridNames查询对应车间
     *
     * @param gridNames
     * @return
     */
    @PostMapping("/inner/list/grid")
    ResponseData listGridByNames(@RequestBody List<String> gridNames);
}
