package com.yelink.dfscommon.api.qms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author sunwu
 * @Date 2023/6/6 10:28
 */
@FeignClient(value = "qms", path = "/qms")
public interface IncomingInspectionInterface {

    /**
     * 通过物料code来料检验单列表
     *
     * @param materialCode
     * @return
     */
    @ExceptionCatch
    @GetMapping("/incoming/inspection/list/by/code")
    ResponseData listIncomingInspectionByMaterialCode(@RequestParam String materialCode);
}
