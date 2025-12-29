package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * 工艺工序物料导入对象
 * @Date 2022/5/10 12:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureDeviceParameterImportDTO {

    /**
     * 工艺编号
     */
    private String craftCode;

    /**
     * 工艺工序名称
     */
    private String procedureName;

    /**
     * 设备类型
     */
    private String deviceModel;
//
//    /**
//     * 用量
//     */
//    private Integer dosage;
//
//    /**
//     * 配方号
//     */
//    private String formulaNum;
//
//    /**
//     * 参数名称
//     */
//    private String parameterName;
//
//    /**
//     * 参数编码
//     */
//    private String parameterCode;
//
//    /**
//     * 上限值
//     */
//    private String upperLimitValue;
//
//    /**
//     * 下限值
//     */
//    private String lowerLimitValue;
//
//    /**
//     * 参考值
//     */
//    private String referenceValue;


}
