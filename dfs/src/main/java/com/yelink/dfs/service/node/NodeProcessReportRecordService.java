package com.yelink.dfs.service.node;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeProcessReportRecordEntity;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-24 16:58
 */
public interface NodeProcessReportRecordService extends IService<NodeProcessReportRecordEntity> {
    /**
     * 项目查询页面查询节点配置信息
     *
     * @param saleOrderNumber
     * @param materialCode
     * @param nodeConfigureCode
     * @return
     */
    List<NodeProcessReportRecordEntity> getNodeConfigureList(String saleOrderNumber, String materialCode, String nodeConfigureCode);

    /**
     * 查询节点上报列表信息
     *
     * @param saleOrderNumber
     * @param materialCode
     * @param nodeDefinitionCode
     * @return
     */
    List<NodeProcessReportRecordEntity> getNodeReportList(String saleOrderNumber, String materialCode, String nodeDefinitionCode);

    /**
     * 通过编号获取最新记录
     *
     * @param order
     * @param materialCode
     * @param nodeDefinitionCode
     * @return
     */
    NodeProcessReportRecordEntity getLastRecordByOrderAndCode(String order, String materialCode, String nodeDefinitionCode);

    /**
     * 获取订单物料的节点上报记录
     *
     * @param order
     * @param materialCode
     * @param nodeDefinitionCode
     * @return
     */
    List<NodeProcessReportRecordEntity> getReportRecord(String order, String materialCode, String nodeDefinitionCode);

    /**
     * 新增记录
     *
     * @param entity
     */
    void addEntity(NodeProcessReportRecordEntity entity);

    /**
     * 修改记录
     *
     * @param entity
     */
    void updateEntity(NodeProcessReportRecordEntity entity);

}
