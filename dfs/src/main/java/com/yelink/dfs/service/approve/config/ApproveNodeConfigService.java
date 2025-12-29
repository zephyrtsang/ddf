package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveNodeConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateControlEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveFullPathCodeDTO;
import com.yelink.dfs.entity.approve.config.dto.ApproveNodeSelectDTO;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveNodeConfigService extends IService<ApproveNodeConfigEntity> {

    /**
     * 查询审批节点树
     *
     * @param dto
     * @return
     */
    List<ApproveNodeConfigEntity> getNodeTree(ApproveFullPathCodeDTO dto);

    /**
     * 查询审批节点和模板信息
     *
     * @param dto
     * @return
     */
    ApproveNodeConfigEntity getNodeDetail(ApproveFullPathCodeDTO dto);

    /**
     * 保存审批节点和模板信息
     *
     * @param entity
     */
    void saveEntity(ApproveNodeConfigEntity entity);

    /**
     * 查询控件和业务字段关联信息
     *
     * @param dto
     * @return
     */
    Map<String, List<ApproveTemplateControlEntity>> getControlFieldRelation(ApproveFullPathCodeDTO dto);

    /**
     * 获取审批配置
     * @param fullPathCode
     * @return
     */
    Integer getApproveConfig(String fullPathCode);

    /**
     * 审批节点列表
     * @param dto
     * @return
     */
    List<ApproveNodeConfigEntity> getNodeList(ApproveNodeSelectDTO dto);

    /**
     * 查询开启了企微审批节点树
     * @return
     */
    List<ApproveNodeConfigEntity> getWeChatNodeTree();

    /**
     * 获取审批配置
     * @param fullPathCode
     * @return
     */
    ApproveNodeConfigEntity getEntity(String fullPathCode);

}
