package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 用于工单排程查询条件的对象
 *
 * @author zhuang
 * @Date 2021/12/22 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderWorkOrderScheduleDTO {
    /**
     * 公共部分
     */
    private String gridCodes;
    private Boolean isConcludeInComplete;
    private Integer current = 1;
    private Integer size = 9999;
    private String keys;
    private String numberFilterList;
    /**
     * 生产订单部分
     */
    private String saleOrderCode;
    private String orderNumber;
    private String materialTypeId;
    private String plannedDeliveryStartTime;
    private String plannedDeliveryEndTime;
    private String materialCode;
    private Boolean materialIsComplete;
    private String scheduleStatusName;
    private String gridName;
    private String materialName;
    private String modelType;
    private String productName;
    private Integer saleOrderIsChange;
    private Integer shipmentStatus;
    private String plannedDeliveryDate;
    private String plannedShipDate;
    private String deliveryDeadline;
    private String orderDate;
    private String saleOrderChangeTime;
    private String deliveryDate;
    private String createTime;
    private String updateTime;
    private String synchronizationTime;
    private String approvalTime;
    private String arrangementDate;
    private String customerName;
    private String synchronizationTimeStartTime;
    private String synchronizationTimeEndTime;
    private String customerOrderNumber;
    /**
     * 工单部分
     */
    private String workOrderNumber;
    private String lineName;
    private String startDate;
    private String endDate;
    private Date actualStartDate;
    private Date actualEndDate;
    private String stateName;
    private String state;
    private List<ExtendFieldDTO> extendMaterialList;
    /**
     * 甘特图排序 time/line
     */
    private String sortType;

}
