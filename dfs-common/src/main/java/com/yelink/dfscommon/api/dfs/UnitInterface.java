package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;



/**
 * 单位
 * @author shiqidi
 */
@FeignClient(value = "dfs", path = "/api")
public interface UnitInterface {


    /**
     * 精度 格式化
     * @param materialCode 物料编码
     * @return 转换后：值
     */
    @RequestMapping("/inner/unit/query_by_material")
    ResponseData queryByMaterial(@RequestParam(value = "materialCode") String materialCode);



    /**
     * 精度 格式化
     * @param unitCode 单位
     * @return 转换后：值
     */
    @RequestMapping("/inner/unit/query_by_unit")
    ResponseData queryByUnit(@RequestParam(value = "unitCode") String unitCode);
}
