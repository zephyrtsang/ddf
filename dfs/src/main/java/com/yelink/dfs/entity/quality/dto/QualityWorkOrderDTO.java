package com.yelink.dfs.entity.quality.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Date 2021/10/20 14:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class QualityWorkOrderDTO {


    /**
     * 工位名称
     */
    private String fname;

    /**
     * 工单编号
     */
    private String workOrderNumber;

    /**
     * 工单名称
     */
    private String workOrderName;

    /**
     * 产品名称
     */
    private String materialName;

    /**
     * 不良总数
     */
    private Integer defectiveQuantity;

    /**
     * 产品标签
     */
    private String barCode;

    /**
     * 产品规格
     */
    private String materialStandard;

    /**
     * 当天已检数量
     */
    private Integer checkedQuantity;

    /**
     * 计划数量
     */
    private Integer actualQuantity;

    /**
     * 良品数
     */
    private Integer qualifiedNumber;

    /**
     * 质检图片
     */
    private String qualityImage;

    /**
     * 质检问题
     */
    private String qualityQuestion;
}
