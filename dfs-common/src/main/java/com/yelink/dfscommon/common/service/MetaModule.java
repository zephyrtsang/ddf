package com.yelink.dfscommon.common.service;


import com.yelink.dfscommon.entity.TruncateTaskDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 继承该接口的feign接口类， 命名应以 模块名 + MetaInterface
 * @author idea
 */
public interface MetaModule {

    /**
     * 用于首次通讯使用
     * @return 无
     */
    @RequestMapping(value = "/inner/meta/ping", method = RequestMethod.GET)
    ResponseData ping();

    /**
     * 返回所有表名
     * @return 表名列表
     */
    @RequestMapping(value = "/inner/meta/table-list", method = RequestMethod.GET)
    ResponseData getModuleTableList();

    /**
     * 截断表
     * @param dto 任务
     * @return 无
     */
    @RequestMapping(value = "/inner/meta/delete-table", method = RequestMethod.POST)
    ResponseData truncateTable(@RequestBody TruncateTaskDTO dto);

    /**
     * 获取任务进度
     * @param moduleName 模块名称
     * @return 进度
     */
    @RequestMapping(value = "/inner/meta/task-progress", method = RequestMethod.POST)
    ResponseData getTruncateTaskProgress(@RequestParam String moduleName);

}
