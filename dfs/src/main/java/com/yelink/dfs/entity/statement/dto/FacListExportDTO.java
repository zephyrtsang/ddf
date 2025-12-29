package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yelink.dfs.entity.model.FacilitiesEntity;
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
public class FacListExportDTO {
    // 工位名称	工位类型	制造单元名称	位置	负责人姓名	手机号

    @ExcelProperty(value = "工位名称")
    private String fname;

    @ExcelProperty(value = "工位类型")
    private String modelName;

    @ExcelProperty(value = "制造单元名称")
    private String lineName;

    @ExcelProperty(value = "位置")
    private String place;

    @ExcelProperty(value = "负责人姓名")
    private String magNickname;

    @ExcelProperty(value = "手机号")
    private String magPhone;


    public static FacListExportDTO convertToExportDTO(FacilitiesEntity facEntity) {
        return FacListExportDTO.builder()
                .fname(facEntity.getFname())
                .modelName(facEntity.getModelName())
                .lineName(facEntity.getLinename())
                .place(facEntity.getPlace())
                .magNickname(facEntity.getMagNickname())
                .magPhone(facEntity.getMagPhone())
                .build();
    }
}
