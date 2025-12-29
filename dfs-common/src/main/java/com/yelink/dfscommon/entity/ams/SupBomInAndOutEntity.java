package com.yelink.dfscommon.entity.ams;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author xiong
 * @Date 2021-04-16 17:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("ams_sup_bom_in_out")
public class SupBomInAndOutEntity extends Model<SupBomInAndOutEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 出入库id
     */
    @TableField(value = "stock_order_id")
    private Integer stockOrderId;

    /**
     * 供应商物料清单id
     */
    @TableField(value = "supplier_bom_id")
    private Integer supplierBomId;

    /**
     * 出入库单号
     */
    @TableField(value = "stock_order_code")
    private String stockOrderCode;
    /**
     * 供应商物料清单号
     */
    @TableField(value = "supplier_bom_code")
    private String supplierBomCode;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
