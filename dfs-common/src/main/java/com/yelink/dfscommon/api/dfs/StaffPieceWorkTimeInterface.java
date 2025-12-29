package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ReportCountDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author Chensn
 * @description: 人员计时计件接口
 * @time 2021/3/6 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface StaffPieceWorkTimeInterface {

    /**
     * 新增人员计时计件记录
     *
     * @param reportCountDTO
     * @param workOrderNumber
     * @param operationOrderNumber
     */
    @RequestMapping("/inner/set/staff/time/piece")
    void setStaffTimePiece(@RequestBody ReportCountDTO reportCountDTO,
                               @RequestParam(value = "workOrderNumber") String workOrderNumber,
                               @RequestParam(value = "operationOrderNumber") String operationOrderNumber);


    /**
     * 更新人员计时计件记录
     * @param reportCountDTO
     * @param workOrderNum
     * @param operationNumber
     */
    @RequestMapping("/inner/update/staff/piece")
    void updateStaffTimePiece(@RequestBody ReportCountDTO reportCountDTO,
                              @RequestParam(value = "workOrderNumber") String workOrderNum,
                              @RequestParam(value = "operationOrderNumber") String operationNumber);
}
