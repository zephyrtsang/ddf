package com.yelink.dfs.service.node;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.defect.dto.StateEnumDTO;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfscommon.constant.CommonEnum;

import java.util.List;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
public interface NodeDefinitionService extends IService<NodeDefinitionEntity> {
    /**
     * 列表
     *
     * @param size
     * @param current
     * @param nodeDefinitionName
     * @param reportType
     * @param state
     * @param approver
     * @return
     */
    Page<NodeDefinitionEntity> getList(Integer size, Integer current, String nodeDefinitionName, String reportType, Integer state, String approver);

    /**
     * 新增
     *
     * @param entity
     * @return
     */
    Boolean add(NodeDefinitionEntity entity);

    /**
     * 新增生效定义
     *
     * @param entity
     */
    void addReleasedDefinition(NodeDefinitionEntity entity);

    /**
     * 编辑
     *
     * @param entity
     * @return
     */
    Boolean edit(NodeDefinitionEntity entity);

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
    NodeDefinitionEntity detail(Integer id);

    /**
     * 审批
     *
     * @param approvalStatus
     * @param approvalSuggestion
     * @param id
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    /**
     * 获取上报类型
     *
     * @return
     */
    List<CommonEnum> getReportTypeList();

    /**
     * 获取状态列表
     *
     * @return
     */
    List<StateEnumDTO> getStateList();

    ;

    /**
     * 通过节点定义id获取异常描述列表
     *
     * @param nodeDefinitionCode
     * @return
     */
    List<String> getExceptionListByDefineCode(String nodeDefinitionCode);

    /**
     * 通过节点定义code获取节点定义详情
     *
     * @param nodeDefinitionCode
     * @return
     */
    NodeDefinitionEntity getByNodeDefinition(String nodeDefinitionCode);
}
