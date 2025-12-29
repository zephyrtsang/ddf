package com.yelink.dfs.service.impl.node;


import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.node.NodeStateEnum;
import com.yelink.dfs.constant.node.ReportBillTypeEnum;
import com.yelink.dfs.constant.node.ReportNodeTypeEnum;
import com.yelink.dfs.entity.defect.dto.StateEnumDTO;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfs.entity.node.NodeDefinitionExceptionEntity;
import com.yelink.dfs.entity.node.NodeExceptionEntity;
import com.yelink.dfs.mapper.node.NodeDefinitionMapper;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.node.NodeDefinitionExceptionService;
import com.yelink.dfs.service.node.NodeDefinitionService;
import com.yelink.dfs.service.node.NodeExceptionService;
import com.yelink.dfs.service.node.NodeReportFiledService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.CommonEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Service
public class NodeDefinitionServiceImpl extends ServiceImpl<NodeDefinitionMapper, NodeDefinitionEntity> implements NodeDefinitionService {
    @Resource
    private SysUserService userService;
    @Resource
    private NodeExceptionService nodeExceptionService;
    @Resource
    private NodeDefinitionExceptionService nodeDefinitionExceptionService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private NodeReportFiledService reportFiledService;
    @Lazy
    @Resource
    private NodeDefinitionServiceImpl nodeDefinitionService;


    @Override
    public Page<NodeDefinitionEntity> getList(Integer size, Integer current, String nodeDefinitionName, String reportType, Integer state, String approver) {
        LambdaQueryWrapper<NodeDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, NodeDefinitionEntity::getReportType, reportType);
        WrapperUtil.eq(wrapper, NodeDefinitionEntity::getState, state);
        WrapperUtil.eq(wrapper, NodeDefinitionEntity::getApprover, approver);
        WrapperUtil.like(wrapper, NodeDefinitionEntity::getNodeDefinitionName, nodeDefinitionName);
        wrapper.orderByDesc(NodeDefinitionEntity::getCreateTime);
        wrapper.orderByDesc(NodeDefinitionEntity::getId);
        Page<NodeDefinitionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<NodeDefinitionEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        if (!CollectionUtils.isEmpty(page.getRecords())) {
            page.getRecords().forEach(this::showNameAndState);
        }
        return page;

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(NodeDefinitionEntity entity) {
        //校验编号唯一性
        checkRepetition(entity);
        // 如果需要审批，则缺省为待审核状态
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.NODE_DEFINITION.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        entity.setState(NodeStateEnum.CREATE.getCode());
        boolean save = this.save(entity);
        if (save) {
            //绑定节点异常
            bindingNodeException(entity);
        }
        return save;
    }

    /**
     * 新增生效定义
     *
     * @param entity
     */
    @Override
    public void addReleasedDefinition(NodeDefinitionEntity entity) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.NODE_DEFINITION.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        nodeDefinitionService.add(entity);
        entity.setState(NodeStateEnum.RELEASE.getCode());
        nodeDefinitionService.edit(entity);
    }

    /**
     * 绑定节点异常
     *
     * @param entity
     */
    private void bindingNodeException(NodeDefinitionEntity entity) {
        List<Integer> nodeExceptionIds = entity.getNodeExceptionIds();
        if (!CollectionUtils.isEmpty(nodeExceptionIds)) {
            List<NodeDefinitionExceptionEntity> list = new ArrayList<>();
            for (Integer nodeExceptionId : nodeExceptionIds) {
                list.add(NodeDefinitionExceptionEntity.builder().nodeDefinitionId(entity.getId()).nodeExceptionId(nodeExceptionId).build());
            }
            nodeDefinitionExceptionService.saveBatch(list);
        }
    }

    /**
     * 校验编号重复
     *
     * @param entity
     */
    private void checkRepetition(NodeDefinitionEntity entity) {
        LambdaQueryWrapper<NodeDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeDefinitionEntity::getNodeDefinitionCode, entity.getNodeDefinitionCode()).last("limit 1");
        NodeDefinitionEntity nodeDefinitionEntity = this.getOne(wrapper);
        if (nodeDefinitionEntity != null) {
            throw new ResponseException(RespCodeEnum.NODE_DEFINITION_CODE_REPEAT);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean edit(NodeDefinitionEntity entity) {
        if (entity.getApprovalStatus() != null && entity.getApprovalStatus().equals(ApprovalStatusEnum.REJECTED.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        boolean update = this.updateById(entity);
        if (update) {
            List<Integer> nodeExceptionIds = entity.getNodeExceptionIds();
            if (!CollectionUtils.isEmpty(nodeExceptionIds)) {
                //解绑节点异常信息
                unboundNodeException(entity);
                //绑定节点异常信息
                bindingNodeException(entity);
            }
        }
        return update;
    }

    /**
     * 解绑节点异常
     *
     * @param entity
     */
    private void unboundNodeException(NodeDefinitionEntity entity) {
        List<NodeDefinitionExceptionEntity> list = nodeDefinitionExceptionService.getListByNodeDefinitionId(entity.getId());
        List<Integer> collect = list.stream().map(NodeDefinitionExceptionEntity::getId).collect(Collectors.toList());
        nodeDefinitionExceptionService.removeByIds(collect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(Integer id) {
        NodeDefinitionEntity entity = this.getById(id);
        boolean remove = this.removeById(id);
        if (remove) {
            //解绑节点异常
            unboundNodeException(entity);
        }
        return remove;
    }

    @Override
    public NodeDefinitionEntity detail(Integer id) {
        NodeDefinitionEntity entity = this.getById(id);
        List<NodeDefinitionExceptionEntity> list = nodeDefinitionExceptionService.getListByNodeDefinitionId(entity.getId());
        List<Integer> collect = list.stream().map(NodeDefinitionExceptionEntity::getNodeExceptionId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(collect)) {
            List<NodeExceptionEntity> nodeExceptionEntities = nodeExceptionService.listByIds(collect);
            entity.setNodeExceptionEntities(nodeExceptionEntities);
        }
        //展示状态、类型、名称
        showNameAndState(entity);
        return entity;
    }

    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        LambdaQueryWrapper<NodeDefinitionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(NodeDefinitionEntity::getId, NodeDefinitionEntity::getState, NodeDefinitionEntity::getApprovalStatus)
                .eq(NodeDefinitionEntity::getId, id);
        NodeDefinitionEntity entity = this.getOne(wrapper);
        if (entity == null || entity.getState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        //赋予默认审批状态
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(NodeStateEnum.CREATE.getCode()) ? ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<NodeDefinitionEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(NodeDefinitionEntity::getId, id)
                    .set(NodeDefinitionEntity::getApprovalStatus, approvalStatus)
                    .set(NodeDefinitionEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(NodeDefinitionEntity::getActualApprover, username)
                    .set(NodeDefinitionEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(NodeDefinitionEntity::getState, NodeStateEnum.RELEASE.getCode());
            }
            this.update(uw);
        }
    }

    @Override
    public List<CommonEnum> getReportTypeList() {
        CommonEnum.CommonEnumBuilder builder = CommonEnum.builder();
        return Arrays.stream(ReportNodeTypeEnum.values())
                .map(o -> builder.code(o.getType()).name(o.getName()).build())
                .collect(Collectors.toList());

    }

    @Override
    public List<StateEnumDTO> getStateList() {
        StateEnumDTO.StateEnumDTOBuilder builder = StateEnumDTO.builder();
        return Arrays.stream(NodeStateEnum.values())
                .map(o -> builder.code(o.getCode()).name(o.getName()).build())
                .collect(Collectors.toList());
    }

    /**
     * 展示状态、类型、名称
     *
     * @param entity
     */
    private void showNameAndState(NodeDefinitionEntity entity) {
        //上报类型
        entity.setReportTypeName(ReportNodeTypeEnum.getNameByCode(entity.getReportType()));
        //上报子类型
        entity.setReportSubTypeName(reportFiledService.getTypeNameByType(entity.getReportSubType()));
        //上报单据
        entity.setReportBillName(ReportBillTypeEnum.getNameByCode(entity.getReportBill()));
        //状态
        entity.setStateName(NodeStateEnum.getNameByCode(entity.getState()));
        //创建人
        String userNickName = userService.getNicknameByUsername(entity.getCreateBy());
        entity.setCreateByName(userNickName);
        // 展示审核状态名称
        entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
        //审批人
        String approverName = userService.getNicknameByUsername(entity.getApprover());
        entity.setApproverName(approverName);
        //实际审批人
        String actualApproverName = userService.getNicknameByUsername(entity.getActualApprover());
        entity.setActualApproverName(actualApproverName);
        entity.setActualApproverSignatureUrl(userService.getSignatureUrlByUsername(entity.getActualApprover()));
    }

    /**
     * 通过节点定义id获取异常描述列表
     *
     * @param nodeDefinitionCode
     * @return
     */
    @Override
    public List<String> getExceptionListByDefineCode(String nodeDefinitionCode) {
        if (StringUtils.isBlank(nodeDefinitionCode)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<NodeDefinitionEntity> definitionWrapper = new LambdaQueryWrapper<>();
        definitionWrapper.eq(NodeDefinitionEntity::getNodeDefinitionCode, nodeDefinitionCode)
                .last("limit 1");
        NodeDefinitionEntity entity = this.getOne(definitionWrapper);
        if (entity == null) {
            return new ArrayList<>();
        }
        LambdaUpdateWrapper<NodeDefinitionExceptionEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(NodeDefinitionExceptionEntity::getNodeDefinitionId, entity.getId());
        List<NodeDefinitionExceptionEntity> list = nodeDefinitionExceptionService.list(wrapper);
        List<Integer> collect = list.stream().map(NodeDefinitionExceptionEntity::getNodeExceptionId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return new ArrayList<>();
        }
        List<NodeExceptionEntity> entities = nodeExceptionService.listByIds(collect);
        return entities.stream().map(NodeExceptionEntity::getNodeExceptionDescribe).collect(Collectors.toList());
    }

    @Override
    public NodeDefinitionEntity getByNodeDefinition(String nodeDefinitionCode) {
        QueryWrapper<NodeDefinitionEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(NodeDefinitionEntity::getNodeDefinitionCode, nodeDefinitionCode);
        return getOne(queryWrapper);
    }
}

