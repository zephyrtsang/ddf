package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 19:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface ModelInterface {

    /**
     * 获取工厂信息
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/model/one")
    ResponseData getById(@RequestParam(value = "modelId") Integer modelId);

    /**
     * 根据制造单元类型查询模型
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/model/names")
    ResponseData getByLineModelNames(@RequestBody List<String> lineModelNames);

}
