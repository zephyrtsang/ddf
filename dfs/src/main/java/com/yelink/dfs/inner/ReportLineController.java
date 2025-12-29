package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.ReportType;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.service.target.record.ReportCountService;
import com.yelink.dfs.service.target.record.ReportLineService;
import com.yelink.dfscommon.api.dfs.ReportLineInterface;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.dto.ReportCountDTO;
import com.yelink.dfscommon.entity.dfs.CheckReportDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.yelink.dfscommon.pojo.ResponseData.success;

/**
 * @author sunwu
 * @Date 2022/11/25 10:10
 */
@AllArgsConstructor
@RestController
public class ReportLineController implements ReportLineInterface {

    private final ReportLineService reportLineService;
    private final ReportCountService reportCountService;


    @Override
    public ResponseData listReportRecordByWorkOrderNum(String workOrderNumbers) {
        List<ReportLineEntity> list = new ArrayList<>();
        if (StringUtils.isNotBlank(workOrderNumbers)) {
            List<String> workOrderNums = Arrays.stream(workOrderNumbers.split(Constants.SEP)).collect(Collectors.toList());
            list = reportLineService.lambdaQuery()
                    .eq(ReportLineEntity::getType, ReportType.REPORT.getType())
                    .in(ReportLineEntity::getWorkOrder, workOrderNums)
                    .orderByDesc(ReportLineEntity::getCreateTime)
                    .list();
        }
        return success(list);
    }

    @Override
    public ResponseData reportLineDetail(Integer id) {
        return success(reportLineService.getById(id));
    }

    @Override
    public ResponseData countOutput(@RequestBody ReportCountDTO entity) {
        ReportLineEntity reportLineEntity = JSON.parseObject(JSON.toJSONString(entity), ReportLineEntity.class);
        reportCountService.countOutput(reportLineEntity);
        return success(reportLineEntity.getId());
    }

    @Override
    public ResponseData updateCount(com.yelink.dfscommon.entity.dfs.ReportLineEntity entity) {
        ReportLineEntity reportLineEntity = JSON.parseObject(JSON.toJSONString(entity), ReportLineEntity.class);
        reportCountService.updateCount(reportLineEntity);
        return success();
    }

    @Override
    public ResponseData checkReport(CheckReportDTO checkReportDTO) {
        CheckReportBackDTO reportBackDTO = reportCountService.checkReport(checkReportDTO);
        return success(reportBackDTO);
    }

}
