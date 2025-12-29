package com.yelink.dfs.entity.supplier;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_supplier_related_type")
public class SupplierRelatedTypeEntity extends Model<SupplierRelatedTypeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 供应商编号
     */
    @TableField(value = "supplier_code")
    private String supplierCode;

    /**
     * 供应商类型编号
     */
    @TableField(value = "type_code")
    private Integer typeCode;

    /**
     * 供应商类型名称
     */
    @TableField(value = "type_name")
    private String typeName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
