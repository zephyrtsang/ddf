package com.yelink.dfscommon.api.pms;

import com.yelink.dfscommon.annotation.ExceptionCatch;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelect2DTO;
import com.yelink.dfscommon.dto.pms.ProjectOrderSelectDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @description: 物料批次
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "pms", path = "/pms")
public interface ProjectTaskOrderInterface {

    /**
     * 查询任务单据关联列表
     * @param dto
     * @return
     */
    @RequestMapping("/v1/open/project/node/task/order/list/by/order")
    ResponseData getListByOrder(@RequestBody ProjectOrderSelectDTO dto);

    /**
     * 根据项目查询关联单据
     * @param dto
     * @return
     */
    @RequestMapping("/v1/open/project/node/task/order/list/by/project")
    ResponseData getListByProject(@RequestBody ProjectOrderSelect2DTO dto);

}
