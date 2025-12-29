package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ReportCountDTO;
import com.yelink.dfscommon.entity.dfs.CheckReportDTO;
import com.yelink.dfscommon.entity.dfs.ReportLineEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2022/11/25 10:06
 */
@FeignClient(value = "dfs", path = "/api")
public interface ReportLineInterface {

    /**
     * 查询对应工单的报工记录
     *
     * @param workOrderNumbers 工单号,多个逗号分割
     * @return
     */
    @GetMapping("/inner/report/list")
    ResponseData listReportRecordByWorkOrderNum(@RequestParam(value = "workOrderNumbers") String workOrderNumbers);

    /**
     * 根据记录id获取详情
     * @param id
     * @return
     */
    @GetMapping("/inner/report/detail")
    ResponseData reportLineDetail(@RequestParam Integer id);

    /**
     * 产线报工--输入工单产量
     *
     * @param entity
     * @return
     */
    @PostMapping("/inner/report/input/count")
    ResponseData countOutput(@RequestBody ReportCountDTO entity);

    /**
     * 产线报工--修改工单产量
     *
     * @param entity
     * @return
     */
    @PostMapping("/inner/report/update/count")
    ResponseData updateCount(@RequestBody ReportLineEntity entity);

    /**
     * 检查报工
     *
     * @param checkReportDTO
     * @return
     */
    @PostMapping("/inner/check/report")
    ResponseData checkReport(@RequestBody CheckReportDTO checkReportDTO);

}
