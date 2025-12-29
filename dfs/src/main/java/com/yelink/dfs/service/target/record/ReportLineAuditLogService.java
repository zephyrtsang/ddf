package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.ReportLineAuditLogEntity;
import com.yelink.dfs.entity.target.record.dto.ReportLineAuditSelectDTO;
import com.yelink.dfs.entity.target.record.vo.ReportLineAuditLogVO;


/**
 * @author idea
 */
public interface ReportLineAuditLogService extends IService<ReportLineAuditLogEntity> {

    Page<ReportLineAuditLogVO> getPage(ReportLineAuditSelectDTO dto);
}
