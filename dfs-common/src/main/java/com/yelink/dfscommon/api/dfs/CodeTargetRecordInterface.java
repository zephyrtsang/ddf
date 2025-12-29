package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.TargetRecordDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;


/**
 * @description:  指标记录
 * @author: shuang
 * @time: 2023/3/15
 */
@FeignClient(value = "dfs", path = "/api")
public interface CodeTargetRecordInterface {


    /**
     * 流水记录添加指标数据
     * 
     * @param codeTargetRecordEntityList
     * @return
     */
    @PostMapping("/inner/target/records/add")
    ResponseData targetRecordsAdd(@RequestBody List<CodeTargetRecordEntity> codeTargetRecordEntityList);

    /**
     * 获取指标名
     * @param targetRecordDTO    指标名称
     * @return
     */
    @RequestMapping("/inner/get/target/data")
    ResponseData getTargetData(@RequestBody TargetRecordDTO targetRecordDTO);
}
