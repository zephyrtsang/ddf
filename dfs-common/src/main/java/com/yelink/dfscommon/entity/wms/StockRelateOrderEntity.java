package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-04-09 12:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockRelateOrderEntity extends Model<StockRelateOrderEntity> {

    /**
     * 主键
     */
    private Integer relateOrderId;

    /**
     * 库单id
     */
    private Integer inventoryOrderId;

    /**
     * 出入库单号
     */
    private String inventoryOrderNumber;

    /**
     * 出入库类型
     */
    private String inOrOutType;

    /**
     * 关联单号类型
     */
    private String orderType;

    /**
     * 关联单号
     */
    private String orderNumber;

}
