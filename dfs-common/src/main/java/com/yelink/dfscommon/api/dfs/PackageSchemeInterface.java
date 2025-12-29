package com.yelink.dfscommon.api.dfs;


import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "dfs", path = "/api")
public interface PackageSchemeInterface {
    /**
     * 通过包装层级id获取对应包装方案的所有的包装层级
     *
     * @param packageLevelId
     * @return
     */
    @GetMapping("/inner/package/list/package/level")
    ResponseData listPackageLevelByPackageLevelId(@RequestParam Integer packageLevelId);

    /**
     * 通过code获取包装方案列表
     *
     * @param code
     * @return
     */
    @GetMapping("/inner/get/package/scheme")
    ResponseData getByCode(@RequestParam(value = "code") String code);


    /**
     * 通过id获取包装层级
     *
     * @param id 包装层级id
     * @return
     */
    @GetMapping("/inner/get/package/level/{id}")
    ResponseData getPackageLevelById(@PathVariable Integer id);
}
