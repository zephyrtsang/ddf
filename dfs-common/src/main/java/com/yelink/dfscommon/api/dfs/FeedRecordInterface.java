package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.FeedRecordEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author zhenghengqiu
 * @description: 调用dfs上料记录统一接口
 * @time 2022/8/4 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface FeedRecordInterface {

    /**
     * 批量保存上料记录
     *
     * @param feedRecordEntitiesStr
     * @return
     */
    @PostMapping("/inner/feed/records/batch/insert")
    ResponseData batchAddFeedRecords(@RequestParam String feedRecordEntitiesStr);

    /**
     * 保存上料记录
     *
     * @param feedRecordEntity
     * @return
     */
    @RequestMapping("/inner/feed/records/insert")
    ResponseData addFeedRecord(@RequestBody FeedRecordEntity feedRecordEntity);

    /**
     * 保存上料记录
     *
     * @param feedRecordId
     * @return
     */
    @DeleteMapping("/inner/feed/records/delete")
    ResponseData deleteFeedRecord(@RequestParam Integer feedRecordId, @RequestParam(required = false) String userName);

    /**
     * 解绑上料记录
     *
     * @param feedRecordId
     * @return
     */
    @DeleteMapping("/inner/feed/records/unbind")
    ResponseData unbind(@RequestParam Integer feedRecordId, @RequestParam Integer newCodeRecordId, @RequestParam(required = false) String userName);

}
