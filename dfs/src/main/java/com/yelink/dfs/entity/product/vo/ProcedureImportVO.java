package com.yelink.dfs.entity.product.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 工单导出：工序信息VO
 * @author liangyurong
 * @date 2022-9-28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureImportVO {

    /**
     * 工序编号
     */
    @ExcelProperty(value = "序号")
    private String seq;

    /**
     * 工序编号
     */
    @ExcelProperty(value = "工序编号")
    private String procedureCode;
    /**
     * 工序名称
     */
    @ExcelProperty(value = "工序名称")
    private String name;
    @ExcelProperty(value = "工序别名")
    private String alias;
    /**
     * 工位类型
     */
    @ExcelProperty(value = "工位类型")
    private String facModel;
    /**
     * 检验工序
     */
    @ExcelProperty(value = "检验工序")
    private String isInspectionOperation;
    /**
     * 质检工序
     */
    @ExcelProperty(value = "质检工序")
    private String isQualityProcess;
    /**
     * 维修工序
     */
    @ExcelProperty(value = "维修工序")
    private String isMaintenanceProcedure;

    public static List<ProcedureImportVO> setProcedureImport(List<CraftProcedureEntity> craftProcedureEntities) {
        List<ProcedureImportVO> procedureImportVOS = new ArrayList<>(16);
        for (int i = 0; i < craftProcedureEntities.size(); i++) {
            ProcedureImportVO build = ProcedureImportVO.builder()
                    .seq(String.valueOf(i + 1))
                    .name(craftProcedureEntities.get(i).getProcedureName())
                    .alias(craftProcedureEntities.get(i).getAlias())
                    .procedureCode(craftProcedureEntities.get(i).getProcedureCode())
                    .facModel(craftProcedureEntities.get(i).getFacType())
                    .isMaintenanceProcedure(craftProcedureEntities.get(i).getIsMaintenanceProcedure() ? "是" : "否")
                    .isQualityProcess(craftProcedureEntities.get(i).getIsQualityProcess()? "是" : "否")
                    .isInspectionOperation(craftProcedureEntities.get(i).getIsInspectionOperation() ? "是" : "否")
                    .build();
            procedureImportVOS.add(build);
        }
        return procedureImportVOS;
    }
}
