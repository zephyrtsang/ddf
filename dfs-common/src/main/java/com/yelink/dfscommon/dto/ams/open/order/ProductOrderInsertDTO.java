package com.yelink.dfscommon.dto.ams.open.order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 生产订单实体
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderInsertDTO {

    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "product_order_number")
    @NotBlank(message = "生产订单编号不能为空")
    private String productOrderNumber;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    private String customerCode;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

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
     * 生产订单关联的物料
     */
    @Schema(description = "生产订单关联的物料", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(exist = false)
    @NotBlank(message = "关联的物料列表不能为空")
    private List<ProductOrderMaterialInsertDTO> productOrderMaterials;

    /**
     * 新增生产订单时关联的销售订单
     */
    @Schema(description = "新增生产订单时关联的销售订单")
    @TableField(exist = false)
    private String saleOrderCode;

    public interface Insert {
    }

    public interface Update {
    }

}
