package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.common.VersionChangeRecordEntity;
import com.yelink.dfs.entity.common.VersionChangeRecordSelectDTO;


/**
 * Service
 * @author idea
 */
public interface VersionChangeRecordService extends IService<VersionChangeRecordEntity> {
    /**
     * 触发版本变更
     * @param dto 入参
     */
    void changeVersion(VersionChangeDTO dto);

    /**
     * 工艺工序触发版本变更
     * @param dto 入参
     */
    void changeVersionCraftProcedure(VersionChangeCraftProcedureDTO dto);

    /**
     * 分页查询
     * @param dto 入参
     * @return 版本变更记录
     */
    Page<VersionChangeRecordEntity> selectPage(VersionChangeRecordSelectDTO dto);

    /**
     * 获取最大的修订次数
     * @param
     * @return
     */
    Integer getLatestVersionRevision(VersionChangeRecordSelectDTO dto);
}
