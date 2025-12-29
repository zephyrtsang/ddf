package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @description: 解码规则
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "dfs", path = "/api")
public interface ScanCodeRuleInterface {
    /**
     * 获取解码逻辑
     *
     * @param scanCodeRuleGetDTO
     * @return
     */
    @RequestMapping("/inner/scan/code/rule/get")
    ResponseData getRule(@RequestBody ScanCodeRuleGetDTO scanCodeRuleGetDTO);

}
