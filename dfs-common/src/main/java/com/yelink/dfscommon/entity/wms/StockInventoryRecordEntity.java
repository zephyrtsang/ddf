package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-04-30 10:24
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_stock_inventory_record")
public class StockInventoryRecordEntity extends Model<StockInventoryRecordEntity> {

    /**
     * 主键
     */
    private Integer inventoryRecordId;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 库房id
     */
    private Integer warehouseId;

    /**
     * 变化类型
     */
    private String changeType;

    /**
     * 变化子类型
     */
    private String changeSubType;

    /**
     * 关联主键
     */
    private Integer relateId;

    /**
     * 原库存
     */
    private Double originalQuantity;

    /**
     * 当前库存
     */
    private Double currentQuantity;

    /**
     * 变化量
     */
    private Double changeAmount;

    /**
     * 操作人
     */
    private String changeBy;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date changeTime;

    /**
     * 库房名称
     */
    private String warehouseName;


    /**
     * 库房类型
     */
    private String warehouseType;

    /**
     * 批号
     */
    private String barCode;

}
