package com.yelink.dfscommon.api.dfs;


import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "dfs", path = "/api")
public interface AppendixInterface {


    /**
     * 新增附件
     *
     * @param list
     * @return
     */
    @RequestMapping("/inner/appendix/add")
    ResponseData addAppendix(@RequestBody List<AppendixEntity> list);

    /**
     * 获取关联的附件
     *
     * @param code 附件类型typeCode
     * @param id   附件relateId
     * @return
     */
    @RequestMapping("/inner/appendix/get")
    ResponseData getFilesById(@RequestParam String id,@RequestParam String code);

    /**
     * 删除关联的附件
     *
     * @param id      附件relateId
     * @param code    附件typeCode
     * @return
     */
    @RequestMapping("/inner/appendix/delete")
    ResponseData deleteAppendix(@RequestParam String id, @RequestParam String code);
}
