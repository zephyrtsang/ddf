package com.yelink.dfs.service.statement.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.statement.ManageReportDownloadRecordEntity;
import com.yelink.dfs.mapper.statement.ManageReportDownloadRecordMapper;
import com.yelink.dfs.service.statement.ManageReportDownloadRecordService;
import org.springframework.stereotype.Service;

/**
 * 报表管理定时任务关联表表服务实现类
 *
 * @author makejava
 * @since 2023-07-31 10:42:22
 */
@Service
public class ManageReportDownloadRecordServiceImpl extends ServiceImpl<ManageReportDownloadRecordMapper, ManageReportDownloadRecordEntity> implements ManageReportDownloadRecordService {

}

