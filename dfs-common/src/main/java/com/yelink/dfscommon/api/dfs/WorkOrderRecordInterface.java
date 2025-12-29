package com.yelink.dfscommon.api.dfs;


import com.yelink.dfscommon.dto.ReporterRecordDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 调用dfs生产工单接口，用于多条件查询
 * @author liangyurong
 * @date 2022-08-30 10:19
 */
@FeignClient(value = "dfs", path = "/api")
public interface WorkOrderRecordInterface {

    /**
     * 根据作业工单的报工记录查询条件dto，找到对应的物料列表
     * @param dto
     * @return
     */
    @PostMapping("/inner/material/get/list")
    ResponseData getMaterialListByDto(@RequestBody ReporterRecordDTO dto);

    /**
     * 根据作业工单的报工记录查询条件dto，找到对应的工单列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/inner/work/order/get/list")
    ResponseData getWorkOrderListByDto(@RequestBody ReporterRecordDTO dto);

    /**
     * 根据生产工单id列表，从工单工序关联表获取列表
     * @return
     */
    @PostMapping("/inner/work/order/get/relation/list")
    ResponseData getRelationEntities(@RequestBody List<Integer> wordIds);

}

