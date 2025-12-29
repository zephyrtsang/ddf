package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-12-20 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderMaterialListInsertDTO {

    /**
     * 生产订单用料清单编号
     */
    @Schema(description = "生产订单用料清单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "material_list_code")
    @NotBlank(message = "编号不能为空")
    private String materialListCode;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relate_type")
    @NotBlank(message = "关联单据类型不能为空")
    private String relateType;

    /**
     * 关联单据编号
     */
    @Schema(description = "关联单据编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relate_number")
    @NotBlank(message = "关联单据编号不能为空")
    private String relateNumber;

    /**
     * 关联单据物料编码
     */
    @Schema(description = "关联单据物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relate_material_code")
    @NotBlank(message = "关联单据物料编码不能为空")
    private String relateMaterialCode;

    /**
     * 关联单据数量
     */
    @Schema(description = "关联单据数量", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "relate_quantity")
    @NotBlank(message = "关联单据数量不能为空")
    private Double relateQuantity;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @LogTag(name = "创建人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @LogTag(name = "修改人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 关联的物料列表
     */
    @Schema(description = "关联的物料列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "关联的物料列表不能为空")
    @TableField(exist = false)
    private List<ProductOrderMaterialListMaterialEntity> relatedMaterialList;

}
