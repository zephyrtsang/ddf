package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author wuzhipan
 * @description: 调用dfs对内统一接口
 * @time 2023/11/18 17:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface ProcedureInterface {



    @PostMapping("/inner/procedures/listByNames")
    ResponseData listByNames(@RequestBody List<String> names);
}
