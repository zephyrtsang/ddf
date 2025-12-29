package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;

/**
 * @author sunwu
 * @Date 2022/9/1 19:14
 */
@FeignClient(value = "dfs", path = "/api")
public interface CraftInterface {

    /**
     * 获取通过id获取工艺
     *
     * @param craftId
     * @return
     */
    @RequestMapping("/inner/get/craft/{id}")
    ResponseData getCraftById(@PathVariable(value = "id") Integer craftId);

    /**
     * 获取通过物料编号获取最新工艺
     *
     * @param materialCode
     * @return
     */
    @RequestMapping("/inner/get/craft")
    ResponseData getCraftByMaterialCode(@RequestParam String materialCode);

    /**
     * 查询物料所有生效状态的工艺
     *
     * @param materialCodes 多个逗号分割
     * @return
     */
    @GetMapping("/inner/list/craft")
    ResponseData listCraftByCode(@RequestParam String materialCodes);

    /**
     * 查询物料所有生效状态的工艺
     *
     * @param types 多个逗号分割
     * @return
     */
    @RequestMapping("/inner/list/default/craft")
    ResponseData listDefaultCraftByType(@RequestBody Collection<Integer> types);


}
