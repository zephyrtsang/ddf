package com.yelink.dfscommon.api.qms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.qms.InspectionSheetScreenDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zhuangwq
 * @description: 调用质量管理模块  统一接口
 * @time 2022/03/05
 */
@FeignClient(value = "qms", path = "/qms")
public interface InspectionSheetInterface {

    /**
     * 修改送检单生产数量
     */
    @ExceptionCatch
    @RequestMapping("/inspection/update/quantity")
    ResponseData updateProductQuality(@RequestParam(value = "total") Double total, @RequestParam(value = "batch") String batch);

    /**
     * 查询大屏所需数据
     *
     * @param dto
     * @return
     */
    @ExceptionCatch
    @PostMapping("/inspection/list/screen")
    ResponseData selectSheetListForScreen(@RequestBody InspectionSheetScreenDTO dto);

    /**
     * 查询大屏所需数据
     *
     * @param workOrder
     * @return
     */
    @ExceptionCatch
    @GetMapping("/v1/open/inspection/sheets/get/simple/by/work")
    ResponseData getInspectSheetByWorkOrder(@RequestParam String workOrder,@RequestParam Integer inspectionSheetType,@RequestParam String batchCode);
}

