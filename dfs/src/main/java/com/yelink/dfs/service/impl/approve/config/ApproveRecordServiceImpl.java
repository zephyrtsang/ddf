package com.yelink.dfs.service.impl.approve.config;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.entity.approve.config.ApproveRecordUserEntity;
import com.yelink.dfs.mapper.approve.config.ApproveRecordMapper;
import com.yelink.dfs.open.v2.approve.dto.ApproveRecordTreeSelectDTO;
import com.yelink.dfs.open.v2.approve.dto.BatchUpdateUnderApprovalDTO;
import com.yelink.dfs.service.approve.config.ApproveRecordService;
import com.yelink.dfs.service.approve.config.ApproveRecordUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.IsApproveEnum;
import com.yelink.dfscommon.constant.approve.config.NodeApproveTypeEnum;
import com.yelink.dfscommon.constant.approve.config.WechatApprovalStatusEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.wechat.client.exception.ClientException;
import com.yelink.wechat.client.manager.WeChatApproveManager;
import com.yelink.wechat.core.entity.Detail;
import com.yelink.wechat.core.entity.Info;
import com.yelink.wechat.core.entity.Notifyer;
import com.yelink.wechat.core.entity.SPRecord;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
public class ApproveRecordServiceImpl extends ServiceImpl<ApproveRecordMapper, ApproveRecordEntity> implements ApproveRecordService {

    @Resource
    private ApproveRecordUserService approveRecordUserService;
    @Resource
    private WeChatApproveManager weChatApproveManager;

    /**
     * 树结构：
     * 提交节点
     * --审批节点
     * ----审批人
     * --抄送节点
     *
     * @param dto
     * @return
     */
    @Override
    public List<ApproveRecordEntity> tree(ApproveRecordTreeSelectDTO dto) {
        List<ApproveRecordEntity> list = this.lambdaQuery().in(ApproveRecordEntity::getFullPathCode, dto.getFullPathCodes())
                .eq(ApproveRecordEntity::getOrderNumber, dto.getOrderNumber())
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        showName(list);
        // 提交节点
        List<ApproveRecordEntity> firstNodes = list.stream().filter(o -> WechatApprovalStatusEnum.SUBMITTED.getCode().equals(o.getApprovalStatus())).toList();
        // 其他节点
        Map<String, List<ApproveRecordEntity>> nodeMap = list.stream()
                .filter(o -> !WechatApprovalStatusEnum.SUBMITTED.getCode().equals(o.getApprovalStatus()))
                .collect(Collectors.groupingBy(ApproveRecordEntity::getUuid));
        // 审批节点状态
        Set<Integer> approveNodeStatus = new HashSet<>();
        approveNodeStatus.add(WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        approveNodeStatus.add(WechatApprovalStatusEnum.APPROVED.getCode());
        approveNodeStatus.add(WechatApprovalStatusEnum.REJECTED.getCode());
        approveNodeStatus.add(WechatApprovalStatusEnum.CANCELLED.getCode());
        approveNodeStatus.add(WechatApprovalStatusEnum.UNDER_APPROVAL.getCode());
        for (ApproveRecordEntity firstNode : firstNodes) {
            // 将其他节点设置为子节点
            List<ApproveRecordEntity> children = nodeMap.get(firstNode.getUuid());
            if (CollectionUtils.isEmpty(children)) {
                continue;
            }
            for (ApproveRecordEntity child : children) {
                // 如果是审批节点并且有多个审批人，则将审批人设置为子节点
                if (approveNodeStatus.contains(child.getApprovalStatus()) && child.getRecordUserEntities().size() > 1) {
                    child.setChildren(JacksonUtil.convertArray(child.getRecordUserEntities(), ApproveRecordEntity.class));
                }
            }
            firstNode.setChildren(children);
        }
        return firstNodes;
    }

    private void showName(List<ApproveRecordEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Integer> ids = list.stream().map(ApproveRecordEntity::getId).toList();
        Map<Integer, List<ApproveRecordUserEntity>> recordUserMap = approveRecordUserService.lambdaQuery()
                .in(ApproveRecordUserEntity::getRecordId, ids).list()
                .stream().collect(Collectors.groupingBy(ApproveRecordUserEntity::getRecordId));
        for (ApproveRecordEntity entity : list) {
            entity.setApproveTypeName(IsApproveEnum.getNameByCode(entity.getApproveType()));
            entity.setApprovalStatusName(WechatApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            entity.setNodeApproveTypeName(NodeApproveTypeEnum.getNameByCode(entity.getNodeApproveType()));
            entity.setRecordUserEntities(recordUserMap.get(entity.getId()));
            entity.setIsHighlight(WechatApprovalStatusEnum.getIsHighlight(entity.getApprovalStatus()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void batchUpdateUnderApproval(List<BatchUpdateUnderApprovalDTO> dtos) {
        if (CollectionUtils.isEmpty(dtos)) {
            return;
        }
        Date now = new Date();
        List<ApproveRecordEntity> updateList = new ArrayList<>();
        List<ApproveRecordUserEntity> userList = new ArrayList<>();
        for (BatchUpdateUnderApprovalDTO dto : dtos) {
            Integer approvalStatus = dto.getApprovalStatus();
            if (!WechatApprovalStatusEnum.APPROVED.getCode().equals(approvalStatus) && !WechatApprovalStatusEnum.REJECTED.getCode().equals(approvalStatus)) {
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_RECORD_APPROVAL_STATUS_ERROR.fmtDes(dto.getOrderNumber()));
            }
            List<ApproveRecordEntity> list = this.lambdaQuery().eq(ApproveRecordEntity::getFullPathCode, dto.getFullPathCode())
                    .eq(ApproveRecordEntity::getOrderNumber, dto.getOrderNumber())
                    .eq(ApproveRecordEntity::getApprovalStatus, WechatApprovalStatusEnum.UNDER_APPROVAL.getCode())
                    .list();
            if (CollectionUtils.isEmpty(list)) {
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_RECORD_NOT_EXISTS.fmtDes(dto.getOrderNumber()));
            }
            if (list.size() > 1) {
                throw new ResponseException(RespCodeEnum.DFS_APPROVE_RECORD_UNDER_APPROVAL_REPEAT.fmtDes(dto.getOrderNumber()));
            }
            ApproveRecordEntity underApproval = list.getFirst();
            underApproval.setApprovalStatus(approvalStatus);
            underApproval.setApproverId(dto.getApproverId());
            underApproval.setApprover(dto.getApprover());
            underApproval.setApprovalTime(dto.getApprovalTime() == null ? now : dto.getApprovalTime());
            underApproval.setApprovalSuggestion(dto.getApprovalSuggestion());
            underApproval.setUpdateBy(dto.getApproverId());
            underApproval.setUpdateTime(now);
            updateList.add(underApproval);
            ApproveRecordUserEntity recordUser = approveRecordUserService.lambdaQuery()
                    .eq(ApproveRecordUserEntity::getRecordId, underApproval.getId())
                    .eq(ApproveRecordUserEntity::getApprovalStatus, WechatApprovalStatusEnum.UNDER_APPROVAL.getCode())
                    .eq(ApproveRecordUserEntity::getApproverId, underApproval.getApproverId())
                    .one();
            if (recordUser == null) {
                List<ApproveRecordUserEntity> userEntities = approveRecordUserService.buildRecordUsers(Collections.singletonList(underApproval));
                userList.addAll(userEntities);
            } else {
                recordUser.setApprovalStatus(underApproval.getApprovalStatus());
                recordUser.setApprovalTime(underApproval.getApprovalTime());
                recordUser.setApprovalSuggestion(underApproval.getApprovalSuggestion());
                userList.add(recordUser);
            }
        }
        this.updateBatchById(updateList);
        approveRecordUserService.saveOrUpdateBatch(userList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void syncWeChatApproveRecord(String outerApproveNumber) {
        List<ApproveRecordEntity> recordEntities = this.lambdaQuery().eq(ApproveRecordEntity::getOuterApproveNumber, outerApproveNumber)
                .eq(ApproveRecordEntity::getApproveType, IsApproveEnum.WECHAT.getCode())
                .list();
        if (CollectionUtils.isEmpty(recordEntities)) {
            return;
        }
        // 提交节点
        ApproveRecordEntity submitEntity = recordEntities.getFirst();
        // 非提交节点
        List<Integer> ids = recordEntities.stream()
                .filter(entity -> !WechatApprovalStatusEnum.SUBMITTED.getCode().equals(entity.getApprovalStatus()))
                .map(ApproveRecordEntity::getId).toList();
        // 1、删除非提交节点数据重新同步
        if (CollectionUtils.isNotEmpty(ids)) {
            this.removeByIds(ids);
            approveRecordUserService.lambdaUpdate().in(ApproveRecordUserEntity::getRecordId, ids).remove();
        }
        List<ApproveRecordEntity> list = new ArrayList<>();
        // 2、获取审批申请详情
        Info info = null;
        try {
            Object object = weChatApproveManager.getApprovalDetail(outerApproveNumber).get("info");
            info = JSON.parseObject(JSON.toJSONString(object), Info.class);
        } catch (Exception e) {
            log.error("查询企微审批申请详情失败", e);
            throw new ResponseException("查询企微审批申请详情失败，企微单号：" + outerApproveNumber);
        }
        List<SPRecord> spRecords = info.getSpRecord();
        Map<String, String> nickNameMap = new HashMap<>();
        // 第一个审批中节点标识
        boolean isFirstUnderApproval = true;
        Date now = new Date();
        // 2.1、审批节点
        for (int i = 0; i < spRecords.size(); i++) {
            SPRecord record = spRecords.get(i);
            List<Detail> details = record.getDetails();
            if (CollectionUtils.isEmpty(details)) {
                continue;
            }
            int seq = i + 1;
            ApproveRecordEntity recordEntity = buildRecordEntity(submitEntity, now);
            recordEntity.setProcessNode(Constant.APPROVE_NODE_APPROVE + seq);
            // 有多个审批人时，才设置审批方式
            if (details.size() > 1) {
                recordEntity.setNodeApproveType(record.getApproverattr());
            }
            recordEntity.setApprovalStatus(WechatApprovalStatusEnum.getCodeByWechatCode(record.getSpStatus()));
            // 因为企微节点默认状态都是审批中，需求需要将第一个审批中以后的节点状态改为待审批
            if (WechatApprovalStatusEnum.UNDER_APPROVAL.getCode().equals(recordEntity.getApprovalStatus())) {
                if (isFirstUnderApproval) {
                    isFirstUnderApproval = false;
                } else {
                    recordEntity.setApprovalStatus(WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                }
            }
            long maxApprovalTime = 0;
            List<ApproveRecordUserEntity> recordUserEntities = new ArrayList<>();
            // 审批人遍历
            for (Detail detail : details) {
                ApproveRecordUserEntity recordUserEntity = ApproveRecordUserEntity.builder()
                        .approverId(detail.getApprover().getUserid())
                        .approver(getWeChatNickName(detail.getApprover().getUserid(), nickNameMap))
                        .approvalStatus(WechatApprovalStatusEnum.getCodeByWechatCode(detail.getSpStatus()))
                        .approvalTime(getApprovalTime(detail.getSptime()))
                        .approvalSuggestion(detail.getSpeech())
                        .build();
                // 有多个审批人时，才设置审批节点名称
                if (details.size() > 1) {
                    recordUserEntity.setProcessNode(NodeApproveTypeEnum.getNameByCode(recordEntity.getNodeApproveType()));
                }
                // 审批人为审批中，而节点为待审批，则修改为待审批
                if (WechatApprovalStatusEnum.UNDER_APPROVAL.getCode().equals(recordUserEntity.getApprovalStatus())
                        && WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode().equals(recordEntity.getApprovalStatus())) {
                    recordUserEntity.setApprovalStatus(WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                }
                // 节点审批完成
                if (!WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode().equals(recordEntity.getApprovalStatus())
                        && !WechatApprovalStatusEnum.UNDER_APPROVAL.getCode().equals(recordEntity.getApprovalStatus())) {
                    // 或签
                    if (NodeApproveTypeEnum.OR_SIGN.getCode().equals(record.getApproverattr())) {
                        if (detail.getSptime() != null && detail.getSptime() != 0) {
                            recordEntity.setApprovalTime(recordUserEntity.getApprovalTime());
                            recordEntity.setApprovalSuggestion(recordUserEntity.getApprovalSuggestion());
                        } else {
                            // 或签结束后其余子节点审批状态改为空
                            recordUserEntity.setApprovalStatus(null);
                        }
                    } else {
                        // 会签，取最新的审批信息赋值给节点
                        if (detail.getSptime() != null && detail.getSptime() > maxApprovalTime) {
                            maxApprovalTime = detail.getSptime();
                            recordEntity.setApprovalTime(recordUserEntity.getApprovalTime());
                            recordEntity.setApprovalSuggestion(recordUserEntity.getApprovalSuggestion());
                        }
                    }
                }
                // 单据审批完成
                if (!WechatApprovalStatusEnum.UNDER_APPROVAL.getWechatCode().equals(info.getSpStatus())) {
                    // 将待审批，审批中节点和用户的审批状态改为空
                    if (WechatApprovalStatusEnum.UNDER_APPROVAL.getCode().equals(recordUserEntity.getApprovalStatus())
                            || WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode().equals(recordUserEntity.getApprovalStatus())) {
                        recordUserEntity.setApprovalStatus(null);
                    }
                }
                recordUserEntities.add(recordUserEntity);
            }
            // 审批人ID
            List<String> approverIds = recordUserEntities.stream().map(ApproveRecordUserEntity::getApproverId).toList();
            recordEntity.setApproverId(String.join(Constant.SEP, approverIds));
            // 审批人名称
            List<String> approvers = recordUserEntities.stream().map(ApproveRecordUserEntity::getApprover).toList();
            recordEntity.setApprover(String.join(Constant.SEP, approvers));
            recordEntity.setUpdateTime(recordEntity.getApprovalTime());
            recordEntity.setRecordUserEntities(recordUserEntities);
            // 单据审批完成
            if (!WechatApprovalStatusEnum.UNDER_APPROVAL.getWechatCode().equals(info.getSpStatus())) {
                // 将待审批，审批中节点和用户的审批状态改为空
                if (WechatApprovalStatusEnum.UNDER_APPROVAL.getCode().equals(recordEntity.getApprovalStatus())
                        || WechatApprovalStatusEnum.TO_BE_APPROVAL.getCode().equals(recordEntity.getApprovalStatus())) {
                    recordEntity.setApprovalStatus(null);
                }
            }
            list.add(recordEntity);
        }
        // 2.2、抄送节点
        List<Notifyer> notifyers = info.getNotifyer();
        if (CollectionUtils.isNotEmpty(notifyers)) {
            ApproveRecordEntity recordEntity = buildRecordEntity(submitEntity, now);
            recordEntity.setProcessNode(Constant.APPROVE_NODE_NOTIFYER);
            // 单据审批完成
            if (!WechatApprovalStatusEnum.UNDER_APPROVAL.getWechatCode().equals(info.getSpStatus())) {
                recordEntity.setApprovalStatus(WechatApprovalStatusEnum.NOTIFIED.getCode());
                recordEntity.setApprovalTime(now);
            }
            List<ApproveRecordUserEntity> recordUserEntities = new ArrayList<>();
            // 抄送人遍历
            for (Notifyer notifyer : notifyers) {
                ApproveRecordUserEntity recordUserEntity = ApproveRecordUserEntity.builder()
                        .processNode(recordEntity.getProcessNode())
                        .approverId(notifyer.getUserid())
                        .approver(getWeChatNickName(notifyer.getUserid(), nickNameMap))
                        .approvalStatus(recordEntity.getApprovalStatus())
                        .approvalTime(recordEntity.getApprovalTime())
                        .build();
                recordUserEntities.add(recordUserEntity);
            }
            // 抄送人ID
            List<String> approverIds = recordUserEntities.stream().map(ApproveRecordUserEntity::getApproverId).toList();
            recordEntity.setApproverId(String.join(Constant.SEP, approverIds));
            // 抄送人名称
            List<String> approvers = recordUserEntities.stream().map(ApproveRecordUserEntity::getApprover).toList();
            recordEntity.setApprover(String.join(Constant.SEP, approvers));
            recordEntity.setUpdateTime(recordEntity.getApprovalTime());
            recordEntity.setRecordUserEntities(recordUserEntities);
            list.add(recordEntity);
        }
        // 3、保存记录
        this.saveBatch(list);
        approveRecordUserService.add(list);
    }

    private ApproveRecordEntity buildRecordEntity(ApproveRecordEntity submitEntity, Date now) {
        return ApproveRecordEntity.builder()
                .fullPathCode(submitEntity.getFullPathCode())
                .orderNumber(submitEntity.getOrderNumber())
                .outerApproveNumber(submitEntity.getOuterApproveNumber())
                .approveType(submitEntity.getApproveType())
                .createTime(now)
                .updateTime(now)
                .uuid(submitEntity.getUuid())
                .build();
    }

    private Date getApprovalTime(Long sptime) {
        if (sptime == null || sptime == 0) {
            return null;
        }
        return new Date(sptime * 1000);
    }

    /**
     * 获取企微用户名称
     *
     * @param userId
     * @param nickNameMap
     * @return
     * @throws ClientException
     */
    private String getWeChatNickName(String userId, Map<String, String> nickNameMap) {
        String nickName = nickNameMap.get(userId);
        if (StringUtils.isNotBlank(nickName)) {
            return nickName;
        }
        // 查询企微用户名称
        try {
            nickName = weChatApproveManager.getNickName(userId);
        } catch (Exception e) {
            log.error("获取企微用户信息错误：", e);
        }
        if (StringUtils.isBlank(nickName)) {
            nickName = userId;
        }
        nickNameMap.put(userId, nickName);
        return nickName;
    }

    @Override
    public ApproveRecordEntity getApproveResult(String outerApproveNumber, Integer approveType) {
        return this.lambdaQuery().eq(ApproveRecordEntity::getOuterApproveNumber, outerApproveNumber)
                .eq(ApproveRecordEntity::getApproveType, approveType)
                .in(ApproveRecordEntity::getApprovalStatus, WechatApprovalStatusEnum.APPROVED.getCode(), WechatApprovalStatusEnum.REJECTED.getCode())
                .orderByDesc(ApproveRecordEntity::getId)
                .last("limit 1")
                .one();
    }

}
