package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2022/6/20 14:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkCenterExportDTO {
    //工作中心名称	工作中心编号	生产基本单元	关联资源

    @ExcelProperty(value = "工作中心名称")
    private String name;

    @ExcelProperty(value = "工作中心编号")
    private String code;

    @ExcelProperty(value = "生产基本单元")
    private String productionBasicUnit;

    @ExcelProperty(value = "关联资源")
    private String productionResources;


    public static WorkCenterExportDTO convertToExportDTO(WorkCenterEntity workCenter) {
        return WorkCenterExportDTO.builder()
                .name(workCenter.getName())
                .code(workCenter.getCode())
                .productionBasicUnit(workCenter.getProductionBasicUnit())
                .productionResources(workCenter.getProductionResources())
                .build();
    }
}
