package com.yelink.dfs.entity.stock.dto;


import com.yelink.dfs.entity.stock.StockDeliveryMaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @Description:发货实体类（kafka数据实体类）
 * @Author: SQ
 * @Date: 2022/2/17 11:16
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialSendRecordDTO {
    /**
     * 物料集合
     */
    private List<StockDeliveryMaterialEntity> materialEntities;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 仓库类型
     */
    private String warehouseType;

    /**
     * 物料调入仓库名称
     */
    private String warehouseInputName;

    /**
     * 物料调入仓库类型
     */
    private String warehouseInputType;

    /**
     * 物料调出仓库名称
     */
    private String warehouseOutputName;

    /**
     * 物料调出仓库类型
     */
    private String warehouseOutputType;
    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 状态
     */
    private Integer status;
}
