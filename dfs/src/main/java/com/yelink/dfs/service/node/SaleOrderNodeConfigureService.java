package com.yelink.dfs.service.node;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.entity.node.SaleOrderNodeConfigureEntity;
import com.yelink.dfs.entity.node.dto.OrderListDTO;
import com.yelink.dfscommon.entity.ams.SaleOrderEntity;

import java.util.Date;
import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-24 09:57
 */
public interface SaleOrderNodeConfigureService extends IService<SaleOrderNodeConfigureEntity> {
    /**
     * 列表
     *
     * @param size
     * @param current
     * @param customerName    客户名称
     * @param saleOrderNumber 销售订单编号
     * @param materialCode    物料编号
     * @param materialName    物料名称
     * @param approvalStatus  审批状态
     * @param actualApprover  实际审批人
     * @return
     */
    Page<SaleOrderNodeConfigureEntity> getList(Integer size, Integer current, String customerName, String saleOrderNumber, String materialCode,
                                               String materialName, Integer approvalStatus, String actualApprover);

    /**
     * 小程序获取订单列表
     *
     * @param customerName
     * @param materialName
     * @param remark 订单备注
     * @param start
     * @param end
     * @return
     */
    OrderListDTO getListForApp(String customerName, String materialName, String remark, String start, String end);

    /**
     * 处理正常/延期状态
     *
     * @param time
     * @param plannedDeliveryDate
     * @param deliveryDate
     * @return
     */
    String getNormalOrDelayName(Date time, Date plannedDeliveryDate, Date deliveryDate);

    /**
     * 获取订单物料的节点明细列表
     *
     * @param order
     * @param materialCode
     * @param nodeConfigureCode
     * @return
     */
    List<NodeDefinitionEntity> orderDetail(String order, String materialCode, String nodeConfigureCode);

    /**
     * 销售订单状态改变时，销售订单关联多个物料，根据物料数量拆分多个订单进行保存,并绑定节点定义
     *
     * @param orderEntity
     */
    void updateState(SaleOrderEntity orderEntity);

    /**
     * 查询已绑定的配置代号的订单编号列表
     *
     * @return
     */
    List<String> getBingdingNodeOrderList();


    /**
     * 查询销售订单物料关联的上报节点的配置代码
     * @param orderNumber
     * @param materialCode
     * @return
     */
    List<NodeSequenceEntity> getByMaterial(String orderNumber, String materialCode);

    /**
     * 查询多个销售订单的节点配置信息
     * @param saleOrderNumbers
     * @return
     */
    List<SaleOrderNodeConfigureEntity> selectBySaleOrderNumbers(String saleOrderNumbers);

}
