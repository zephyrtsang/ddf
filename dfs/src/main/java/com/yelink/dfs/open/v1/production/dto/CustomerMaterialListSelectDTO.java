package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 19:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomerMaterialListSelectDTO extends BaseSortPageDTO {
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 当前页条数
     */
    @Schema(description = "当前页条数")
    private Integer size;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    private String customerCode;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码精确查询")
    private String fullCustomerMaterialCode;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;


    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    private String customerMaterialStandard;

    /**
     * 状态（创建1 生效2 停用3 废弃4)
     */
    @Schema(description = "客户状态（创建1 生效2 停用3 废弃4)")
    private String cusStates;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;


    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @SortField(column = "update_time")
    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "扩展字段1")
    private String customerMaterialExtendFieldOne;
    @Schema(description = "扩展字段2")
    private String customerMaterialExtendFieldTwo;
    @Schema(description = "扩展字段3")
    private String customerMaterialExtendFieldThree;
    @Schema(description = "扩展字段4")
    private String customerMaterialExtendFieldFour;
    @Schema(description = "扩展字段5")
    private String customerMaterialExtendFieldFive;
    @Schema(description = "扩展字段6")
    private String customerMaterialExtendFieldSix;
    @Schema(description = "扩展字段7")
    private String customerMaterialExtendFieldSeven;
    @Schema(description = "扩展字段8")
    private String customerMaterialExtendFieldEight;
    @Schema(description = "扩展字段9")
    private String customerMaterialExtendFieldNine;
    @Schema(description = "扩展字段10")
    private String customerMaterialExtendFieldTen;


}
