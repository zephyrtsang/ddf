package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.open.v2.approve.dto.ApproveRecordTreeSelectDTO;
import com.yelink.dfs.open.v2.approve.dto.BatchUpdateUnderApprovalDTO;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveRecordService extends IService<ApproveRecordEntity> {

    List<ApproveRecordEntity> tree(ApproveRecordTreeSelectDTO dto);

    void batchUpdateUnderApproval(List<BatchUpdateUnderApprovalDTO> dtos);

    void syncWeChatApproveRecord(String outerApproveNumber);

    ApproveRecordEntity getApproveResult(String outerApproveNumber, Integer approveType);
}
