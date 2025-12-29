package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.WorkOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 20:50
 */
@FeignClient(value = "dfs", path = "/api")
public interface WorkOrderProcedureRelationInterface {

    /**
     * 查询工序下关联所有的工单
     *
     * @param craftProcedureIds
     * @return
     */
    @PostMapping("/inner/list/workOrderProcedureRelation")
    ResponseData listWorkOrderProcedureRelationByCraftProcedureIds(@RequestBody List<Integer> craftProcedureIds);

    /**
     * 工单关联的工艺工序
     *
     * @param workOrderNumber
     * @return
     */
    @PostMapping("/inner/relation/list/craft/procedure")
    ResponseData listCraftProcedureByWorkOrderNumber(@RequestParam String workOrderNumber);

    /**
     * 关联表获取工艺工序名称
     *
     * @param workOrderId
     * @param craftProcedureId
     * @return
     */
    @RequestMapping("/inner/get/craft/procedure/name")
    ResponseData getCraftProcedureName(@RequestParam Integer workOrderId, @RequestParam Integer craftProcedureId);

    /**
     * 插入到工单工序关联表
     *
     * @param workOrderEntity 工单
     * @return
     */
    @RequestMapping("/inner/set/craft/procedure/relation")
    ResponseData insertWorkOrderProcedureRelation(@RequestBody WorkOrderEntity workOrderEntity);

    /**
     * 通过工单号查询工单工序关联表
     * @param
     * @return
     */
    @RequestMapping("/inner/work_order_procedure/list")
    ResponseData getWorkOrderProcedureRelationEntities(@RequestParam String workOrderNumber);

}
