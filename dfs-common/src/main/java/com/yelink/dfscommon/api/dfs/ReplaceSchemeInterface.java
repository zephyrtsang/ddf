package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 19:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface ReplaceSchemeInterface {

    /**
     * 通过替代物id获取替代物详情
     *
     * @param replaceSchemeMaterialIds
     * @return
     */
    @RequestMapping("/inner/replace/material/list")
    ResponseData getDetailByReplaceSchemeMaterialIds(@RequestBody List<Integer> replaceSchemeMaterialIds);

}
