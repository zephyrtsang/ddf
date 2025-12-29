package com.yelink.dfs.service.impl.node;


import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.node.AppointTypeEnum;
import com.yelink.dfs.constant.node.NodeAddTypeEnum;
import com.yelink.dfs.constant.node.NodeStateEnum;
import com.yelink.dfs.constant.node.ReportBillTypeEnum;
import com.yelink.dfs.entity.node.NodeConfigureEntity;
import com.yelink.dfs.entity.node.NodeDefinitionEntity;
import com.yelink.dfs.entity.node.NodeSequenceEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.node.NodeConfigureMapper;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.node.NodeConfigureService;
import com.yelink.dfs.service.node.NodeDefinitionService;
import com.yelink.dfs.service.node.NodeSequenceService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.CommonEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.WrapperUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-22 10:34
 */
@Service
public class NodeConfigureServiceImpl extends ServiceImpl<NodeConfigureMapper, NodeConfigureEntity> implements NodeConfigureService {
    @Resource
    private SysUserService userService;
    @Resource
    private DictService dictService;
    @Resource
    private NodeSequenceService nodeSequenceService;
    @Resource
    private NodeDefinitionService nodeDefinitionService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private MaterialService materialService;
    @Lazy
    @Resource
    private NodeConfigureServiceImpl nodeConfigureService;


    @Override
    public Page<NodeConfigureEntity> getList(Integer size, Integer current, String appointTyp, String materialCode, String materialName,
                                             String saleOrderNumber, Integer materialType, Integer state, String addType, String approver) {
        LambdaQueryWrapper<NodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper, NodeConfigureEntity::getSpecifyObject, appointTyp);
        WrapperUtil.like(wrapper, NodeConfigureEntity::getMaterialCode, materialCode);
        WrapperUtil.like(wrapper, NodeConfigureEntity::getSaleOrderNumber, saleOrderNumber);
        WrapperUtil.eq(wrapper, NodeConfigureEntity::getMaterialType, materialType);
        WrapperUtil.eq(wrapper, NodeConfigureEntity::getState, state);
        WrapperUtil.eq(wrapper, NodeConfigureEntity::getApprover, approver);
        WrapperUtil.eq(wrapper, NodeConfigureEntity::getAddType, addType);
        if (StringUtils.isNotBlank(materialName)) {
            MaterialEntitySelectDTO dto = new MaterialEntitySelectDTO();
            dto.setName(materialName);
            List<String> materialCodes = materialService.materialCodesByMaterialFields(dto);
            if (org.springframework.util.CollectionUtils.isEmpty(materialCodes)) {
                Page<NodeConfigureEntity> page = current == null || size == null ? new Page<>() : new Page<>(current, size);
                page.setRecords(new ArrayList<>());
                return page;
            }
            wrapper.in(NodeConfigureEntity::getMaterialCode, materialCodes);
        }
        wrapper.orderByDesc(NodeConfigureEntity::getCreateTime);
        wrapper.orderByDesc(NodeConfigureEntity::getId);
        Page<NodeConfigureEntity> page = new Page<>();
        if (current == null || size == null) {
            List<NodeConfigureEntity> list = list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        setNameAndStateForList(page.getRecords());
        return page;
    }

    private void setNameAndStateForList(List<NodeConfigureEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        List<String> materialCodes = records.stream().map(NodeConfigureEntity::getMaterialCode).distinct().collect(Collectors.toList());
        Map<String, MaterialEntity> materialMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(materialCodes)) {
            List<MaterialEntity> list = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
            materialMap = list.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        }
        List<String> userNames = new ArrayList<>();
        List<Integer> dictIds = new ArrayList<>();
        for (NodeConfigureEntity entity : records) {
            userNames.add(entity.getCreateBy());
            userNames.add(entity.getApprover());
            userNames.add(entity.getActualApprover());
            dictIds.add(entity.getMaterialType());
        }
        List<SysUserEntity> userEntities = userService.getListByUserNames(userNames);
        Map<String, String> userMap = userEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
        Map<String, String> signatureUrlMap = userService.getSignatureUrlMap(userNames);
        HashMap<Integer, String> dictMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(dictIds)) {
            List<DictEntity> dictEntities = dictService.listByIds(dictIds);
            dictEntities.forEach(o -> dictMap.put(o.getId(), o.getName()));
        }
        for (NodeConfigureEntity entity : records) {
            //上报类型
            entity.setSpecifyObjectName(AppointTypeEnum.getNameByCode(entity.getSpecifyObject()));
            //配置类型
            entity.setAddTypeName(NodeAddTypeEnum.getNameByCode(entity.getAddType()));
            // 展示审核状态名称
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            //状态
            entity.setStateName(NodeStateEnum.getNameByCode(entity.getState()));
            //创建人
            entity.setCreateByName(userMap.get(entity.getCreateBy()));
            //审批人
            entity.setApproverName(userMap.get(entity.getApprover()));
            //实际审批人
            entity.setActualApproverName(userMap.get(entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            //物料类型
            entity.setMaterialTypeName(dictMap.get(entity.getMaterialType()));
            entity.setMaterialFields(materialMap.get(entity.getMaterialCode()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(NodeConfigureEntity entity) {
        // 如果需要审批，则缺省为待审核状态
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.NODE_CONFIGURE.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        //校验编号唯一性
        checkRepetition(entity);
        //校验
        entity.setState(NodeStateEnum.CREATE.getCode());
        //赋予默认新增配置(自定义配置)
        entity.setAddType(NodeAddTypeEnum.CUSTOM_CONFIGURATION.getType());
        boolean save = this.save(entity);
        if (save) {
            //绑定节点顺序
            nodeSequenceService.insert(entity.getConfigureCode(), entity.getNodeSequenceList(), entity.getCreateBy());
        }
        return save;
    }

    /**
     * 新增生效配置
     *
     * @param entity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addReleasedConfigure(NodeConfigureEntity entity) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.NODE_CONFIGURE.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        nodeConfigureService.add(entity);
        entity.setState(NodeStateEnum.RELEASE.getCode());
        nodeConfigureService.edit(entity);
    }

    private void checkRepetition(NodeConfigureEntity entity) {
        LambdaQueryWrapper<NodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeConfigureEntity::getConfigureCode, entity.getConfigureCode()).last("limit 1");
        NodeConfigureEntity nodeConfigureEntity = this.getOne(wrapper);
        if (nodeConfigureEntity != null) {
            throw new ResponseException(RespCodeEnum.NODE_CONFIGURE_CODE_REPEAT);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean edit(NodeConfigureEntity entity) {
        if (entity.getApprovalStatus() != null && entity.getApprovalStatus().equals(ApprovalStatusEnum.REJECTED.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        NodeConfigureEntity oldEntity = getById(entity.getId());
        if (oldEntity == null) {
            //未找到数据不更新
            return true;
        }
        boolean update = this.updateById(entity);
        if (update && entity.getState().equals(NodeStateEnum.CREATE.getCode())) {
            nodeSequenceService.deleteByNodeConfigureCode(entity.getConfigureCode());
            //重新绑定节点顺序
            nodeSequenceService.insert(entity.getConfigureCode(), entity.getNodeSequenceList(), entity.getUpdateBy());
        }
        return update;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(Integer id) {
        NodeConfigureEntity entity = this.getById(id);
        boolean remove = this.removeById(id);
        if (remove) {
            //移除绑定关系
            nodeSequenceService.deleteByNodeConfigureCode(entity.getConfigureCode());
        }
        return remove;
    }

    @Override
    public NodeConfigureEntity detail(Integer id) {
        NodeConfigureEntity entity = this.getById(id);
        //展示名称、状态、指定类型
        showNameAndState(entity);
        //展示节点配置顺序信息
        List<NodeSequenceEntity> list = nodeSequenceService.selectByNodeConfigureCode(entity.getConfigureCode());
        if (!CollectionUtils.isEmpty(list)) {
            entity.setNodeSequenceList(list);
        }
        return entity;
    }

    @Override
    public void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        LambdaQueryWrapper<NodeConfigureEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(NodeConfigureEntity::getId, NodeConfigureEntity::getState, NodeConfigureEntity::getApprovalStatus)
                .eq(NodeConfigureEntity::getId, id);
        NodeConfigureEntity entity = this.getOne(wrapper);
        if (entity == null || entity.getState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        //赋予默认审批状态
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getState().equals(NodeStateEnum.CREATE.getCode()) ? ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        //待审批 - 》 已审批
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        // 待审批 - 》 驳回
        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<NodeConfigureEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(NodeConfigureEntity::getId, id)
                    .set(NodeConfigureEntity::getApprovalStatus, approvalStatus)
                    .set(NodeConfigureEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(NodeConfigureEntity::getActualApprover, username)
                    .set(NodeConfigureEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode());
            }
            this.update(uw);
        }
    }

    /***
     * 展示名称、状态、指定类型
     * @param entity
     */
    private void showNameAndState(NodeConfigureEntity entity) {
        //上报类型
        entity.setSpecifyObjectName(AppointTypeEnum.getNameByCode(entity.getSpecifyObject()));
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
        //物料类型
        DictEntity dictEntity = dictService.getById(entity.getMaterialType());
        if (dictEntity != null) {
            entity.setMaterialTypeName(dictEntity.getName());
        }
        //配置类型
        entity.setAddTypeName(NodeAddTypeEnum.getNameByCode(entity.getAddType()));
        String materialCode = entity.getMaterialCode();
        if (StringUtils.isNotBlank(materialCode)) {
            MaterialEntity materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getCode, materialCode).last("limit 1").one();
            entity.setMaterialFields(materialEntity);
        }
    }

    /**
     * 获取配置节点列表
     *
     * @param nodeConfigureCode
     * @return
     */
    @Override
    public List<NodeDefinitionEntity> getNodeListByConfigureCode(String nodeConfigureCode) {
        //获取配置
        LambdaQueryWrapper<NodeConfigureEntity> configureWrapper = new LambdaQueryWrapper<>();
        configureWrapper.eq(NodeConfigureEntity::getConfigureCode, nodeConfigureCode)
                .last("limit 1");
        NodeConfigureEntity one = this.getOne(configureWrapper);
        if (one == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<NodeSequenceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NodeSequenceEntity::getNodeConfigureCode, nodeConfigureCode)
                .eq(NodeSequenceEntity::getIsSelect, true);
        List<NodeSequenceEntity> sequenceEntities = nodeSequenceService.list(wrapper);
        List<String> nodeCodes = sequenceEntities.stream().sorted(Comparator.comparing(NodeSequenceEntity::getSequence))
                .map(NodeSequenceEntity::getNodeDefinitionCode).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(nodeCodes)) {
            return new ArrayList<>();
        }
        //获取节点list
        LambdaQueryWrapper<NodeDefinitionEntity> nodeWrapper = new LambdaQueryWrapper<>();
        nodeWrapper.in(NodeDefinitionEntity::getNodeDefinitionCode, nodeCodes);
        List<NodeDefinitionEntity> list = nodeDefinitionService.list(nodeWrapper);
        list.sort((o1, o2) -> {
            int a = nodeCodes.indexOf(o1.getNodeDefinitionCode());
            int b = nodeCodes.indexOf(o2.getNodeDefinitionCode());
            return a == -1 && b == -1 ? 0 : a - b;
        });
        return list;
    }

    @Override
    public List<CommonEnum> getReportBillList() {
        CommonEnum.CommonEnumBuilder builder = CommonEnum.builder();
        return Arrays.stream(ReportBillTypeEnum.values())
                .map(o -> builder.type(o.getType()).name(o.getName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public List<CommonEnum> getAppointTypeList() {
        CommonEnum.CommonEnumBuilder builder = CommonEnum.builder();
        return Arrays.stream(AppointTypeEnum.values())
                .map(o -> builder.type(o.getType()).name(o.getName()).build())
                .collect(Collectors.toList());
    }

    @Override
    public Boolean addFactoryConfiguration(NodeConfigureEntity entity) {
        // 如果需要审批，则缺省为待审核状态
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.NODE_FACTORY_CONFIGURE.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        //校验编号唯一性
        checkRepetition(entity);
        entity.setState(NodeStateEnum.CREATE.getCode());
        entity.setAddType(NodeAddTypeEnum.FACTORY_CONFIGURATION.getType());
        boolean save = this.save(entity);
        if (save) {
            entity.getNodeSequenceList().forEach(nodeSequenceEntity -> nodeSequenceEntity.setIsSelect(true));
            //绑定节点顺序
            nodeSequenceService.insert(entity.getConfigureCode(), entity.getNodeSequenceList(), entity.getCreateBy());
        }
        return save;
    }

    /**
     * 新增生效工厂配置
     *
     * @param entity
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addReleasedFactoryConfiguration(NodeConfigureEntity entity) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.NODE_FACTORY_CONFIGURE.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        addFactoryConfiguration(entity);
        entity.setState(NodeStateEnum.RELEASE.getCode());
        nodeConfigureService.edit(entity);
    }

    @Override
    public NodeConfigureEntity getFactoryConfiguration() {
        LambdaQueryWrapper<NodeConfigureEntity> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(NodeConfigureEntity::getAddType, NodeAddTypeEnum.FACTORY_CONFIGURATION.getType())
                .eq(NodeConfigureEntity::getState, NodeStateEnum.RELEASE.getCode())
                .orderByDesc(NodeConfigureEntity::getCreateTime)
                .orderByDesc(NodeConfigureEntity::getId)
                .last("limit 1");
        NodeConfigureEntity entity = this.getOne(wrapper1);
        if (entity != null) {
            //展示节点配置顺序信息
            List<NodeSequenceEntity> list = nodeSequenceService.selectByNodeConfigureCode(entity.getConfigureCode());
            if (!CollectionUtils.isEmpty(list)) {
                entity.setNodeSequenceList(list);
            }
        }
        return entity;
    }

}
