package com.yelink.dfs.entity.pack.dto;

import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 包装方案过滤dto
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PackageSchemeDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 包装方案编码
     */
    private String schemeCode;

    /**
     * 包装方案名称
     */
    private String schemeName;

    /**
     * 状态 多个逗号分割
     */
    private String states;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建时间 -开始
     */
    private String createTimeStart;

    /**
     * 创建时间 -结束
     */
    private String createTimeEnd;

    /**
     * 更新时间 -开始
     */
    private String updateTimeStart;

    /**
     * 更新时间 -结束
     */
    private String updateTimeEnd;

    /**
     * 创建人姓名
     */
    private String createByName;

    /**
     * 更新人姓名
     */
    private String updateByName;

    /**
     * 层级
     */
    private Integer packageLevel;


    /**
     * 适用物料
     */
    private String materialCode;

    /**
     * 分页
     */
    private Integer current;

    private Integer size;

    /**
     * 物料字段（被包装物料）
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

}
