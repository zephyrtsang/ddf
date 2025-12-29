package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveRecordEntity;
import com.yelink.dfs.entity.approve.config.ApproveRecordUserEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveRecordUserService extends IService<ApproveRecordUserEntity> {

    void add(List<ApproveRecordEntity> list);

    List<ApproveRecordUserEntity> buildRecordUsers(List<ApproveRecordEntity> list);
}
