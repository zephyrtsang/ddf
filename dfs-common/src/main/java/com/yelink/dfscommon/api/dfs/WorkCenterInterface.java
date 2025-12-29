package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @Description: 调用dfs对内工作中心接口
 * @Author: zengzhengfu
 * @Date: 2022/10/8
 */
@FeignClient(value = "dfs", path = "/api")
public interface WorkCenterInterface {

    /**
     * 通过id获取工作中心
     *
     * @param id
     * @return
     */
    @RequestMapping("/inner/work_center/id")
    ResponseData getWorkCenterById(@RequestParam(value = "id") Integer id);

    /**
     * 通过id获取工作中心详情
     *
     * @param id
     * @return
     */
    @RequestMapping("/inner/work_center/detail")
    ResponseData getDetailById(@RequestParam(value = "id") Integer id);

    /**
     * 通过类型查询工作中心, 例：查询工作中心为制造单元类型 的工作中心
     *
     * @param type
     * @return
     */
    @GetMapping("/inner/work_center/list/by/type")
    ResponseData listByType(@RequestParam String type);

    /**
     * 根据工作中心id 工作中心 + 获取生产基本单元列表
     * @param workCenterId 工作中心id
     * @return 工作中心 + 生产基本单元列表
     */
    @GetMapping("/inner/work_center/getWithBasicUnits")
    ResponseData getWithBasicUnits(@RequestParam Integer workCenterId, @RequestParam(required = false) String craftProcedureIds);
}
