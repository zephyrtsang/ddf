package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.CodeInfoSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @description: 标签
 * @author: zhuang
 * @time: 2022/4/13
 */
@FeignClient(value = "dfs", path = "/api")
public interface BarCodeRuleInterface {

    /**
     * 通过id查询标签
     *
     * @param ruleId 标签id
     * @return
     */
    @GetMapping("/inner/bar_code_rule/one")
    ResponseData getById(@RequestParam Integer ruleId);

    /**
     * 获取打印时占位符的值
     * sliceDigits 按 - 字符截取位数，例如 批次号：123456 ， sliceDigits：2-4，截取后字符串为：234
     *
     * @param selectDTO 查询条件
     */
    @PostMapping("/inner/plece_holder/value")
    ResponseData getPlaceholderValue(@RequestBody CodeInfoSelectDTO selectDTO);


}
