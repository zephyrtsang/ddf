package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.attendance.AttendanceRecordEntity;
import com.yelink.dfs.open.v2.user.vo.AttendanceRecordV2VO;
import com.yelink.dfs.service.attendance.AttendanceRecordService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 报工记录
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AttendanceRecordSearchHandler extends AbstractModelWebSearchHandler<AttendanceRecordEntity, AttendanceRecordV2VO> {

    private final AttendanceRecordService attendanceRecordService;
    private final CommonQueryService commonQueryService;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.ATTENDANCE_RECORD;
    }

    @Override
    public WebPageResult<AttendanceRecordV2VO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();
        Page<AttendanceRecordEntity> page = commonQueryService.queryByConditions(getModelName(), queryDTO,
                AttendanceRecordEntity.class);
        List<AttendanceRecordEntity> records = page.getRecords();
        WebPageResult<AttendanceRecordV2VO> pageResult = JacksonUtil.convertMyPage(page, AttendanceRecordV2VO.class);
        attendanceRecordService.setAdditionInfo(records, queryAddition, pageResult.getRecords());
        return pageResult;
    }

}
