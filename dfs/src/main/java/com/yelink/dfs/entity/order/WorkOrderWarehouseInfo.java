package com.yelink.dfs.entity.order;

import com.yelink.dfscommon.entity.wms.StockInAndOutEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 工单仓库信息对象
 * 封装工单相关的各种仓库出入库单列表
 * 
 * @author system
 */
@Data
public class WorkOrderWarehouseInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 领料出库单列表
     */
    @Schema(description = "领料出库单列表")
    private List<StockInAndOutEntity> takeOutList;

    /**
     * 补料出库单列表
     */
    @Schema(description = "补料出库单列表")
    private List<StockInAndOutEntity> replenishList;

    /**
     * 入库单列表
     */
    @Schema(description = "入库单列表")
    private List<StockInAndOutEntity> inputList;

    /**
     * 退库单列表
     */
    @Schema(description = "退库单列表")
    private List<StockInAndOutEntity> returnList;
}
