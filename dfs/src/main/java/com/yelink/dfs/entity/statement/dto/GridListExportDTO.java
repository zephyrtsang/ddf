package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.model.GridEntity;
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
public class GridListExportDTO {
    //车间名称	车间编号	负责人姓名	手机号

    @ExcelProperty(value = "车间名称")
    private String gname;

    @ExcelProperty(value = "车间编号")
    private String gcode;

    @ExcelProperty(value = "负责人姓名")
    private String magNickname;

    @ExcelProperty(value = "手机号")
    private String magPhone;


    public static GridListExportDTO convertToExportDTO(GridEntity gridEntity) {
        return GridListExportDTO.builder()
                .gname(gridEntity.getGname())
                .gcode(gridEntity.getGcode())
                .magNickname(gridEntity.getMagNickname())
                .magPhone(gridEntity.getMagPhone())
                .build();
    }
}
