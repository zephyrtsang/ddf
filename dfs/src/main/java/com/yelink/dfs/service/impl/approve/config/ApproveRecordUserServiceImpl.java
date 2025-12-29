package com.yelink.dfs.service.impl.approve.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.entity.approve.config.ApproveRecordUserEntity;
import com.yelink.dfs.mapper.approve.config.ApproveRecordUserMapper;
import com.yelink.dfs.service.approve.config.ApproveRecordUserService;
import com.yelink.dfscommon.constant.approve.config.NodeApproveTypeEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Service
@AllArgsConstructor
public class ApproveRecordUserServiceImpl extends ServiceImpl<ApproveRecordUserMapper, ApproveRecordUserEntity> implements ApproveRecordUserService {

    @Override
    public void add(List<ApproveRecordEntity> recordEntities) {
        if (CollectionUtils.isEmpty(recordEntities)) {
            return;
        }
        List<ApproveRecordUserEntity> list = new ArrayList<>();
        for (ApproveRecordEntity recordEntity : recordEntities) {
            List<ApproveRecordUserEntity> recordUserEntities = recordEntity.getRecordUserEntities();
            for (ApproveRecordUserEntity recordUserEntity : recordUserEntities) {
                recordUserEntity.setRecordId(recordEntity.getId());
                recordUserEntity.setFullPathCode(recordEntity.getFullPathCode());
                recordUserEntity.setOrderNumber(recordEntity.getOrderNumber());
                list.add(recordUserEntity);
            }
        }
        this.saveBatch(list);
    }

    @Override
    public List<ApproveRecordUserEntity> buildRecordUsers(List<ApproveRecordEntity> list) {
        List<ApproveRecordUserEntity> userList = new ArrayList<>();
        for (ApproveRecordEntity entity : list) {
            String[] approverId = entity.getApproverId().split(Constant.SEP);
            String[] approver = entity.getApprover().split(Constant.SEP);
            for (int i = 0; i < approverId.length; i++) {
                ApproveRecordUserEntity recordUserEntity = JacksonUtil.convertObject(entity, ApproveRecordUserEntity.class);
                recordUserEntity.setId(null);
                recordUserEntity.setRecordId(entity.getId());
                recordUserEntity.setApproverId(approverId[i]);
                recordUserEntity.setApprover(approver[i]);
                recordUserEntity.setProcessNode(NodeApproveTypeEnum.getNameByCode(entity.getNodeApproveType()));
                userList.add(recordUserEntity);
            }
        }
        return userList;
    }
}
