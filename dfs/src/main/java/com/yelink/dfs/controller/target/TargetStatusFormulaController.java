package com.yelink.dfs.controller.target;

import com.yelink.dfs.entity.target.TargetStatusFormulaEntity;
import com.yelink.dfs.service.target.TargetStatusFormulaService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.yelink.dfscommon.pojo.ResponseData.success;

/**
 * @Description 指标状态公式与指标模型的关联表
 * @author yangyang
 * @Date 2022/1/25 10:11
 */
@RestController
@RequestMapping("/formula")
@AllArgsConstructor
public class TargetStatusFormulaController {

    private TargetStatusFormulaService targetStatusFormulaService;


    /**
     * 获取指标状态公式与指标模型的关联表的运算符
     *
     * @return
     */
    @GetMapping("/status/list")
    public ResponseData getComparatorList() {
        return success(targetStatusFormulaService.getFormulaComportorList());
    }

    /**
     * 获取指标状态公式与指标模型的关联表的连接符号
     *
     * @return
     */
    @GetMapping("/symbol/list")
    public ResponseData getTargetSymbolList() {
        return success(targetStatusFormulaService.getTargetSymbolList());
    }

    /**
     * 添加指标状态公式与指标模型的关联表
     *
     * @param targetStatusFormulaEntityList
     * @return
     */
    @PostMapping("/add")
    public ResponseData addTargetStatusFormula(@RequestBody List<TargetStatusFormulaEntity> targetStatusFormulaEntityList) {
        return success(targetStatusFormulaService.saveTargetStatusFormulaEntity(targetStatusFormulaEntityList));
    }


    /**
     * 修改指标状态公式与指标模型的关联表
     *
     * @param targetStatusFormulaEntityList
     * @return
     */
    @PutMapping("/update")
    public ResponseData updateTarget(@RequestBody List<TargetStatusFormulaEntity> targetStatusFormulaEntityList) {
        return success(targetStatusFormulaService.updateEntityById(targetStatusFormulaEntityList));
    }

    /**
     * 获取详情
     * @param modelId
     * @param targetDeviceStatus
     * @return
     */
    @GetMapping("/detail")
    public ResponseData getFormulaDetail(@RequestParam(value = "modelId") Integer modelId,
                                        @RequestParam(value = "targetDeviceStatus") Integer targetDeviceStatus) {
        return success(targetStatusFormulaService.getEntityById(modelId,targetDeviceStatus));
    }
}
