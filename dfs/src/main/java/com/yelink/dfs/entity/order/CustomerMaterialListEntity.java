package com.yelink.dfs.entity.order;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_customer_material_list")
// @LogTag(bean = "customerMaterialListServiceImpl", method = "getById", param = "id")
public class CustomerMaterialListEntity extends Model<CustomerMaterialListEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    @TableField(value = "customer_code")
    @NotBlank(groups = {Insert.class}, message = "客户编码不能为空")
    @ExcelProperty(value = "客户编码")
    private String customerCode;

    /**
     * 状态(1-创建 2-生效 3-停用 4-废弃)
     */
    @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)")
    @TableField(value = "state")
    @ExcelIgnore
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    @OpLogField(name = "状态")
    @ExcelProperty(value = "状态")
    private String stateName;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    // @LogTag(name = "物料编码")
    @OpLogField(name = "物料编码")
    @ExcelProperty(value = "物料编码")
    private String materialCode;


    /**
     * ERP关联物料行id
     */
    @Schema(description = "ERP关联物料行id")
    @TableField(value = "external_material_id")
    @ExcelIgnore
    private String externalMaterialId;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(exist = false)
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 客户物料编码
     */
    @Schema(description = "客户物料编码")
    @TableField(value = "customer_material_code")
    // @LogTag(name = "客户物料编码")
    @OpLogField(name = "客户物料编码")
    @ExcelProperty(value = "客户物料编码")
    private String customerMaterialCode;

    /**
     * 客户物料名称
     */
    @Schema(description = "客户物料名称")
    @TableField(value = "customer_material_name")
    // @LogTag(name = "客户物料名称")
    @OpLogField(name = "客户物料名称")
    @ExcelProperty(value = "客户物料名称")
    private String customerMaterialName;

    /**
     * 客户物料规格
     */
    @Schema(description = "客户物料规格")
    @TableField(value = "customer_material_standard")
    // @LogTag(name = "客户物料规格")
    @OpLogField(name = "客户物料规格")
    @ExcelProperty(value = "客户物料规格")
    private String customerMaterialStandard;

    /**
     * 物料对象
     */
    @Schema(description = "物料对象")
    @TableField(exist = false)
    @ExcelIgnore
    private MaterialEntity materialFields;

    /**
     * 客户对象
     */
    @Schema(description = "客户对象")
    @TableField(exist = false)
    @ExcelIgnore
    private CustomerEntity customerFields;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time")
    @ExcelIgnore
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @ExcelIgnore
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    @ExcelProperty(value = "创建人")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    @ExcelIgnore
    private String updateBy;

    /**
     * 更新人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    @ExcelProperty(value = "更新人")
    private String updateByName;

    /**
     * 价格
     */
    @ExcelProperty(value = "价格")
    @Schema(description = "价格")
    @TableField(value = "price")
    private Double price;

    @ExcelProperty(value = "扩展字段1")
    @TableField(value = "customer_material_extend_field_one")
    private String customerMaterialExtendFieldOne;

    @ExcelProperty(value = "扩展字段2")
    @TableField(value = "customer_material_extend_field_two")
    private String customerMaterialExtendFieldTwo;

    @ExcelProperty(value = "扩展字段3")
    @TableField(value = "customer_material_extend_field_three")
    private String customerMaterialExtendFieldThree;

    @ExcelProperty(value = "扩展字段4")
    @TableField(value = "customer_material_extend_field_four")
    private String customerMaterialExtendFieldFour;

    @ExcelProperty(value = "扩展字段5")
    @TableField(value = "customer_material_extend_field_five")
    private String customerMaterialExtendFieldFive;

    @ExcelProperty(value = "扩展字段6")
    @TableField(value = "customer_material_extend_field_six")
    private String customerMaterialExtendFieldSix;

    @ExcelProperty(value = "扩展字段7")
    @TableField(value = "customer_material_extend_field_seven")
    private String customerMaterialExtendFieldSeven;

    @ExcelProperty(value = "扩展字段8")
    @TableField(value = "customer_material_extend_field_eight")
    private String customerMaterialExtendFieldEight;

    @ExcelProperty(value = "扩展字段9")
    @TableField(value = "customer_material_extend_field_nine")
    private String customerMaterialExtendFieldNine;

    @ExcelProperty(value = "扩展字段10")
    @TableField(value = "customer_material_extend_field_ten")
    private String customerMaterialExtendFieldTen;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }
}
