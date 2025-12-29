package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用于流水码查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RelevanceSelectDTO {

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String materialCode;

    /**
     * 物料编号
     */
    @Schema(description = "关联单号")
    private String materialName;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private Integer relationType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relationNumber;

    /**
     * 最新投产时间开始
     */
    @Schema(description = "最新投产时间开始")
    private String productTimeStart;

    /**
     * 最新投产时间结束
     */
    @Schema(description = "最新投产时间结束")
    private String productTimeEnd;

    /**
     * 关联导出项
     */
    @Schema(description = "关联导出项")
    private List<MaterialEntity> relevanceMaterialList;

    /**
     * 关联导出项，逗号拼接
     */
    @Schema(description = "关联导出项，逗号拼接")
    private String relevanceMaterialCodes;

    /**
     * 导出sheet页的物料列表
     */
    private List<String> materialList;
    /**
     * 当前页最小的id
     */
    private Integer currentMinId;

    /**
     * 总数
     */
    private Long total;

    /**
     * 总数
     */
    private Integer limit;

    /**
     * 排序
     */
    private Integer sort;
}
