package com.yelink.dfs.service.impl.target.record;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.ReportLineAuditLogEntity;
import com.yelink.dfs.entity.target.record.dto.ReportLineAuditSelectDTO;
import com.yelink.dfs.entity.target.record.vo.ReportLineAuditLogVO;
import com.yelink.dfs.mapper.target.record.ReportLineAuditLogMapper;
import com.yelink.dfs.service.target.record.ReportLineAuditLogService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class ReportLineAuditLogServiceImpl extends ServiceImpl<ReportLineAuditLogMapper, ReportLineAuditLogEntity> implements ReportLineAuditLogService {

    @Resource
    private SysUserService userService;
    @Override
    public Page<ReportLineAuditLogVO> getPage(ReportLineAuditSelectDTO dto) {
        Page<ReportLineAuditLogEntity> originPage = dto.buildPage();
        this.page(originPage,
                Wrappers.lambdaQuery(ReportLineAuditLogEntity.class)
                        .eq(ReportLineAuditLogEntity::getReportLineId, dto.getReportLineId())
                        .orderByDesc(ReportLineAuditLogEntity::getId)
        );
        Page<ReportLineAuditLogVO> page = JacksonUtil.convertPage(originPage, ReportLineAuditLogVO.class);
        showName(page.getRecords());
        return page;
    }

    private void showName(List<ReportLineAuditLogVO> records) {
        if(CollUtil.isEmpty(records)) {
            return;
        }
        List<String> auditors = records.stream().map(ReportLineAuditLogVO::getAuditor).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> auditorNickMap = userService.getUserNameNickMap2(auditors);

        for (ReportLineAuditLogVO e : records) {
            e.setAuditorName(auditorNickMap.get(e.getAuditor()));
        }
    }


}
