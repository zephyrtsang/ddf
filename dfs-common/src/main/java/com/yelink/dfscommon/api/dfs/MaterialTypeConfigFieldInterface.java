package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author sunwu
 * @Date 2022/8/8 9:53
 */
@FeignClient(value = "dfs", path = "/api")
public interface MaterialTypeConfigFieldInterface {
    /**
     * 获取有启用字段全集
     * @return
     */
    @RequestMapping("/inner/material/filed/list/using")
    ResponseData listUsingMaterialField();

    /**
     * 获取没有启用的物料字段
     *
     * @return
     */
    @RequestMapping("/material/field/no_enable")
    ResponseData getNoEnableMaterialFields();

    /**
     * 获取启用的物料字段
     *
     * @return
     */
    @RequestMapping("/inner/material/field/enable")
    ResponseData getEnableMaterialFields();

}
