package com.yelink.dfs.service.node;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeConfigureEntity;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfscommon.constant.CommonEnum;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
public interface NodeConfigureService extends IService<NodeConfigureEntity> {
    /**
     * 列表
     *
     * @param size
     * @param current
     * @param appointTyp
     * @param state
     * @param approver
     * @return
     */
    Page<NodeConfigureEntity> getList(Integer size, Integer current, String appointTyp, String materialCode, String materialName, String saleOrderNumber, Integer materialType, Integer state, String addType, String approver);

    /**
     * 新增
     *
     * @param entity
     * @return
     */
    Boolean add(NodeConfigureEntity entity);

    /**
     * 新增生效配置
     *
     * @param entity
     */
    void addReleasedConfigure(NodeConfigureEntity entity);

    /**
     * 编辑
     *
     * @param entity
     * @return
     */
    Boolean edit(NodeConfigureEntity entity);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    Boolean delete(Integer id);

    /**
     * 详情
     *
     * @param id
     * @return
     */
    NodeConfigureEntity detail(Integer id);

    /**
     * 审批
     *
     * @param approvalStatus
     * @param approvalSuggestion
     * @param id
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    /**
     * 通过配置编号获取节点列表
     *
     * @param nodeConfigureCode
     * @return
     */
    List<NodeDefinitionEntity> getNodeListByConfigureCode(String nodeConfigureCode);

    /**
     * 上报单据列表
     *
     * @return
     */
    List<CommonEnum> getReportBillList();

    /**
     * 获取指定对象
     *
     * @return
     */
    List<CommonEnum> getAppointTypeList();

    /**
     * 新增工厂配置
     *
     * @param entity
     * @return
     */
    Boolean addFactoryConfiguration(NodeConfigureEntity entity);

    /**
     * 新增生效工厂配置
     *
     * @param entity
     */
    void addReleasedFactoryConfiguration(NodeConfigureEntity entity);

    /**
     *
     * @return
     */
    NodeConfigureEntity getFactoryConfiguration();


}
