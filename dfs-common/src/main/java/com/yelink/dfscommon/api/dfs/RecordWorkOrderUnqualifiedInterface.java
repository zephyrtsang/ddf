package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.WorkOrderReqDTO;
import com.yelink.dfscommon.dto.dfs.DefectRecordDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;



/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/6/22
 */
@FeignClient(value = "dfs", path = "/api")
public interface RecordWorkOrderUnqualifiedInterface {


    /**
     * 获取指定时间之后的不良类型数据
     *
     * @param gridId
     * @param dateAfter
     * @return
     */
    @GetMapping("/inner/unqualified/after/date")
    ResponseData getUnqualifiedAfterDate(@RequestParam(value = "gridId", required = false) Integer gridId,
                                         @RequestParam(value = "dateAfter") Long dateAfter);

    /**
     * 获取指定工位的不良数
     *
     * @param dto
     * @return
     */
    @RequestMapping("/inner/work/order/unqualified/fid")
    ResponseData getUnqualifiedByFidAndWorkOrders(@RequestBody WorkOrderReqDTO dto);

    /**
     * 保存工位质检记录
     *
     * @param dto
     * @param username
     * @return
     */
    @PostMapping("/inner/save/record")
    ResponseData saveRecord(@RequestBody DefectRecordDTO dto,
                            @RequestParam(required = false) String username);
}
