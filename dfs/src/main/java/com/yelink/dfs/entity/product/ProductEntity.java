package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:32
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_product")
public class ProductEntity extends Model<ProductEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 产品id
     */
    @TableId(value = "product_id", type = IdType.AUTO)
    private Integer productId;

    /**
     * 产品名称
     */
    @TableField(value = "product_name")
    private String productName;

    /**
     * 产品编号
     */
    @TableField(value = "product_code")
    private String productCode;

    /**
     * 产品版本号
     */
    @TableField(value = "product_version")
    private String productVersion;

    /**
     * 产品规格
     */
    @TableField(value = "product_spec")
    private Integer productSpec;

    /**
     * 规格单位
     */
    @TableField(value = "unit")
    private String unit;

    /**
     * 单份单位
     */
    @TableField(value = "per_unit")
    private String perUnit;

    /**
     * 总规格（如：每吨多少箱）
     */
    @TableField(value = "total_spec")
    private Integer totalSpec;

    /**
     * 总规格单位（总单位）
     */
    @TableField(value = "total_unit")
    private String totalUnit;

    /**
     * 审批状态(0：未审批 1：已审批)
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 创建时间
     */
    @TableField(value = "create_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    /**
     * 更新时间
     */
    @TableField(value = "update_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.productId;
    }

}
