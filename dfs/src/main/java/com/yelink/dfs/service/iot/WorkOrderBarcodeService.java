package com.yelink.dfs.service.iot;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.iot.WorkOrderBarcodeEntity;
import com.yelink.dfscommon.utils.PageData;


/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-20 17:20
 */
public interface WorkOrderBarcodeService extends IService<WorkOrderBarcodeEntity> {

    /**
     * 通过条码获取工单号
     *
     * @param barcode
     */
    String getWorkOrderByBarcode(String barcode);

    /**
     * 之前查工单成品码逻辑（定制的需求）
     *
     * @param current
     * @param size
     * @param workOrderNumber
     * @param barcode
     * @return
     */
    PageData<WorkOrderBarcodeEntity> getBarcodeEntities(Integer current, Integer size, String workOrderNumber, String barcode);

}
