package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * @Description: 调用dfs对内工作中心接口
 * @Author: zengzhengfu
 * @Date: 2022/10/8
 */
@FeignClient(value = "dfs", path = "/api")
public interface SysTeamInterface {

    /**
     * 获取班主列表
     *
     * @param teamIds
     * @return
     */
    @RequestMapping("/inner/sys/team/ids")
    ResponseData getTeamListByIds(@RequestBody List<Integer> teamIds);

    /**
     * 获取班主
     *
     * @param teamId
     * @return
     */
    @RequestMapping("/inner/sys/team/id")
    ResponseData getTeamById(@RequestParam Integer teamId);
}
