package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.ams.PurchaseEntity;
import com.yelink.dfscommon.entity.dfs.WorkOrderEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author xiong
 * @Date 2022/1/7 11:59
 */
@FeignClient(value = "dfs", path = "/api")
public interface NodeInterface {


    /**
     * 获取工厂配置节点
     *
     * @return
     */
    @RequestMapping("/inner/base/nodes")
    ResponseData getBaseNodes();

    /**
     * 未完成的销售订单物料行的节点列表
     *
     * @param dataType
     * @param current
     * @param size
     * @return
     */
    @RequestMapping("/inner/material/nodes")
    ResponseData getMaterialNodes(@RequestParam(value = "dataType") String dataType,
                                  @RequestParam(value = "current") Integer current,
                                  @RequestParam(value = "size") Integer size);

    /**
     * 订单大屏订单数量统计
     *
     * @return
     */
    @RequestMapping("/inner/node/material/count")
    ResponseData getSaleMaterialCount();

    /**
     * 处理采购自动上报消息-》dfs
     *
     * @param purchaseEntity 采购订单
     * @return
     */
    @RequestMapping("/inner/node/purchase/report")
    ResponseData purchaseAutoReport(@RequestBody PurchaseEntity purchaseEntity);

    /**
     * 处理工单自动上报消息-》dfs
     *
     * @param workOrderEntity 生产工单
     * @return
     */
    @RequestMapping("/inner/node/work_order/report")
    ResponseData workOrderAutoReport(@RequestBody WorkOrderEntity workOrderEntity);

    /**
     * 获取节点定义
     *
     * @param materialCode    物料编码
     * @param saleOrderNumber 销售订单号
     * @return
     */
    @RequestMapping("/inner/node/definition")
    ResponseData getNodeDefinition(@RequestParam(value = "materialCode") String materialCode,
                                   @RequestParam(value = "saleOrderNumber") String saleOrderNumber);


}
