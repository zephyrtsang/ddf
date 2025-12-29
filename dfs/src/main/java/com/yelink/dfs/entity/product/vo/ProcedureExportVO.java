package com.yelink.dfs.entity.product.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum;
import com.yelink.dfscommon.utils.converter.AddOrDelBooleanConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.stream.Collectors;

/**
 * 工序导出
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureExportVO {
    @ExcelProperty(value = "工序编号")
    private String procedureCode;

    @ExcelProperty(value = "工序名称")
    private String name;

    @ExcelProperty(value = "生产基本单元")
    private String typeName;

    @ExcelProperty(value = "工位类型")
    private String facType;

    @ExcelProperty(value = "状态")
    private String stateName;
    /**
     * 审批状态
     */
    @ExcelProperty("审批状态")
    private String approvalStatusName;

    @ExcelProperty(value = "委外工序")
    private String isSubContractingOperationStr;

    @ExcelProperty(value = "工作中心名称")
    private String workCenterNames;

    @ExcelProperty(value = "委外供应商")
    private String outSourcingSupplier;

    @ExcelProperty(value = "检验工序", converter = AddOrDelBooleanConverter.class)
    private Boolean isInspectionOperation;

    @ExcelProperty(value = "创建人")
    private String createByNickname;

    @ExcelProperty(value ="审批人")
    private String approverName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelProperty(value = "修改时间")
    private Date updateTime;

    @ExcelProperty(value = "备注")
    private String remark;

    public static ProcedureExportVO convertToExport(ProcedureEntity procedure) {
        String facType = null;
        if (!CollectionUtils.isEmpty(procedure.getFacModel())) {
            facType = procedure.getFacModel().stream().map(ModelEntity::getName).collect(Collectors.joining(Constant.SEP));
        }
        return ProcedureExportVO.builder()
                .procedureCode(procedure.getProcedureCode())
                .name(procedure.getName())
                .typeName(procedure.getTypeName())
                .facType(facType)
                .stateName(procedure.getStateName())
                .approvalStatusName(procedure.getApprovalStatusName())
                .isSubContractingOperationStr(OutsourcingProcedureEnum.getNameByCode(procedure.getIsSubContractingOperation()))
                .workCenterNames(procedure.getWorkCenterNames())
                .outSourcingSupplier(procedure.getOutSourcingSupplier())
                .isInspectionOperation(procedure.getIsInspectionOperation())
                .createByNickname(procedure.getCreateByNickname())
                .approverName(procedure.getApproverName())
                .createTime(procedure.getCreateTime())
                .updateTime(procedure.getUpdateTime())
                .remark(procedure.getRemark())
                .build();
    }
}
