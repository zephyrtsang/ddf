package com.yelink.dfs.controller.intelligentcreation.production;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.intelligentcreation.production.ProcedureHoursVO;
import com.yelink.dfs.entity.intelligentcreation.production.ProcedureProcessVO;
import com.yelink.dfs.entity.intelligentcreation.production.ProcessDetailsVO;
import com.yelink.dfs.service.intelligentcreation.production.ProductionOrderProgressService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author xiong
 * 生产订单进度看板控制器
 * @Date 2022/5/26 11:31
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/machine/work/screens")
public class ProductionOrderProgressController extends BaseController {

    private ProductionOrderProgressService orderProgressService;


    /**
     * 获取工序详情
     */
    @GetMapping("/product/list")
    public ResponseData getProcedureDetail(@RequestParam(value = "productionOrderNumber") String productionOrderNumber,
                                           @RequestParam(value = "craftProcedureId") Integer craftProcedureId) {
        ProcessDetailsVO processDetailsVO = orderProgressService.getProcedureDetail(productionOrderNumber, craftProcedureId);
        return success(processDetailsVO);
    }

    /**
     * 获取生产订单工序进度/不良/流转数
     */
    @GetMapping("/procedure/progress/list")
    public ResponseData getProcedureProgress(@RequestParam(value = "productionOrderNumber") String productionOrderNumber) {
        List<ProcedureProcessVO> list = orderProgressService.getProcedureProgress(productionOrderNumber);
        return success(list);
    }

    /**
     * 获取生产订单工序工时流转时长
     */
    @GetMapping("/procedure/hours/list")
    public ResponseData getProcedureHours(@RequestParam(value = "productionOrderNumber") String productionOrderNumber) {
        ProcedureHoursVO vo = orderProgressService.getProcedureHours(productionOrderNumber);
        return success(vo);
    }


}
