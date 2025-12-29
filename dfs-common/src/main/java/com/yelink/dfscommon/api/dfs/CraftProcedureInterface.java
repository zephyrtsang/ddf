package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.qms.CraftProcedureImpactAnalysisSelectDTO;
import com.yelink.dfscommon.entity.dfs.CraftProcedureEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 20:20
 */
@FeignClient(value = "dfs", path = "/api")
public interface CraftProcedureInterface {

    /**
     * 通过生产订单获取工艺工序
     *
     * @param materialCode
     * @param productOrderId
     * @return
     */
    @RequestMapping("/inner/craft/procedure/order_id")
    ResponseData getCraftProcedureListByOrderId(@RequestParam String materialCode,
                                                @RequestParam Integer productOrderId);

    /**
     * 通过物料code获取该物料工艺的所有工序
     *
     * @param materialCode
     * @return
     */
    @RequestMapping("/inner/list/craft/procedure")
    ResponseData listCraftProcedureByMaterialCode(@RequestParam String materialCode);

    /**
     * 查询生产订单关联工单，工单关联的工艺工序
     *
     * @param productOrderId
     * @return
     */
    @RequestMapping("/inner/list/craft/procedure/by/id")
    ResponseData listCraftProcedureByProductOrderId(@RequestParam Integer productOrderId);

    /**
     * 获取工艺路线Tree
     *
     * @param craftId
     * @return
     */
    @RequestMapping("/inner/get/craft/tree")
    ResponseData getCraftTree(@RequestParam Integer craftId);

    /**
     * 通过工艺id，获取工艺工序
     *
     * @param craftId
     * @return
     */
    @RequestMapping("/inner/get/craft/procedure/list")
    ResponseData getCraftProcedureList(@RequestParam Integer craftId);

    /**
     * 获取工艺工序by id
     *
     * @param craftProcedureId
     * @return
     */
    @RequestMapping("/inner/get/craft/procedure/by/id")
    ResponseData getCraftProcedureById(@RequestParam(value = "craftProcedureId") Integer craftProcedureId);

    /**
     * 获取工艺工序by id
     *
     * @param craftProcedureIds
     * @return
     */
    @RequestMapping("/inner/get/craft/procedure/by/ids")
    ResponseData getCraftProcedureByIds(@RequestBody List<Integer> craftProcedureIds);

    /**
     * 查询工艺工序关联的附件列表
     *
     * @param craftId
     * @param craftProcedureId
     * @return
     */
    @GetMapping("/inner/list/appendix/file")
    ResponseData listAppendixFile(@RequestParam Integer craftId, @RequestParam Integer craftProcedureId);

    /**
     * 通过工艺id获取最后一个工序信息
     *
     * @param craftId
     * @return
     */
    @GetMapping("/inner/last/procedure")
    ResponseData getLastProcedure(@RequestParam(value = "craftId") Integer craftId);

    /**
     * 工艺工序如果是一条直线,保证一条直线顺序后返回
     *
     * @param craftProcedures
     * @return
     */
    @PostMapping("/inner/sort/craft_procedure/line")
    ResponseData sortCraftProceduresLine(@RequestBody List<CraftProcedureEntity> craftProcedures);

    /**
     * 通过工位名称和工单获取工艺工序信息
     *
     * @param fid
     * @param workOrderNumber
     * @return
     */
    @GetMapping("/inner/craft/procedure/by/fid")
    ResponseData getCraftProcedureListByFidAndWorkOrder(@RequestParam(value = "fid") Integer fid,
                                                        @RequestParam(value = "workOrderNumber") String workOrderNumber);

    /**
     * 通过工艺工序id获取配置信息
     *
     * @param craftProcedureId
     * @return
     */
    @GetMapping("/inner/craft/procedure/config")
    ResponseData getEntityByCraftProcedureId(@RequestParam Integer craftProcedureId);

    /**
     * 获取工艺工序关联的检验方案控制配置
     *
     * @param selectDTO 查询条件
     * @return
     */
    @PostMapping("/inner/craft_procedure/inspect/controller/config")
    ResponseData getCraftProcedureBySchemeName(@RequestBody CraftProcedureImpactAnalysisSelectDTO selectDTO);

    /**
     * 获取工艺工序by 工艺ids
     *
     * @param craftIds
     * @return
     */
    @RequestMapping("/inner/get/craft-procedure/by/craft-ids")
    ResponseData getCraftProcedureByCraftIds(@RequestBody List<Integer> craftIds);
}
