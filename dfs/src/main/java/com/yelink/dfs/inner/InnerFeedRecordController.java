package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfscommon.api.dfs.FeedRecordInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2022/8/4 12:01
 */
@AllArgsConstructor
@RestController
public class InnerFeedRecordController implements FeedRecordInterface {

    private FeedRecordService feedRecordService;

    @Override
    public ResponseData batchAddFeedRecords(String feedRecordEntitiesStr) {
        List<FeedRecordEntity> feedRecordEntities = JSON.parseArray(feedRecordEntitiesStr, FeedRecordEntity.class);
        return ResponseData.success(feedRecordService.saveBatch(feedRecordEntities));
    }

    @Override
    public ResponseData addFeedRecord(com.yelink.dfscommon.entity.dfs.FeedRecordEntity feedRecordEntity) {
        return ResponseData.success(feedRecordService.addFeedRecord(JacksonUtil.convertObject(feedRecordEntity, FeedRecordEntity.class)));
    }

    @Override
    public ResponseData deleteFeedRecord(Integer feedRecordId, String userName) {
        feedRecordService.deleteFeedRecord(feedRecordId, userName);
        return ResponseData.success();
    }

    @Override
    public ResponseData unbind(Integer feedRecordId, Integer newCodeRecordId, String userName) {
        feedRecordService.unbind(feedRecordId, newCodeRecordId, userName);
        return ResponseData.success();
    }

}
