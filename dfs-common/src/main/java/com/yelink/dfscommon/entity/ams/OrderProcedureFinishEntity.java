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
 * @author Chensn
 * @Date 2022-04-28 15:54
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_procedure_finish")
public class OrderProcedureFinishEntity extends Model<OrderProcedureFinishEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 订单号
     */
    @TableField(value = "order_number")
    private String orderNumber;

    /**
     * 工艺工序id
     */
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工艺工序名称
     */
    @TableField(value = "craft_procedure_name")
    private String craftProcedureName;

    /**
     * 完成数
     */
    @TableField(value = "finish_sum")
    private Double finishSum;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
