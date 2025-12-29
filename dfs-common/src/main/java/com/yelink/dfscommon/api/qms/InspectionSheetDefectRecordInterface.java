package com.yelink.dfscommon.api.qms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/30 16:08
 */
@FeignClient(value = "qms", path = "/qms")
public interface InspectionSheetDefectRecordInterface {

    /**
     * 根据送检单ids 查询列表
     * @param inspectionSheetIds
     * @return
     */
    @ExceptionCatch
    @PostMapping("/inner/inspection_sheet_defect_record/list")
    ResponseData listInspectionSheetDefectRecord(@RequestBody List<Integer> inspectionSheetIds);

}
