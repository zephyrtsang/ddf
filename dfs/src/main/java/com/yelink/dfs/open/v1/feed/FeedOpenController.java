package com.yelink.dfs.open.v1.feed;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.open.v1.feed.dto.FeedRecordSelectDTO;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author yangyang
 * @Description 上料记录对外接口
 * @Date 2022/3/31 14:36
 */
@Tag(name = "工作中心/V1/上料记录接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/feeds")
public class FeedOpenController extends BaseController {

    private FeedRecordService feedRecordService;

    /**
     * 查询上料记录
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询上料记录", description = "查询上料记录")
    @PostMapping("/record")
    public Result<PageResult<FeedRecordEntity>> getRecord(@RequestBody FeedRecordSelectDTO dto) {
        Page<FeedRecordEntity> page = feedRecordService.listRecord(dto);
        return Result.success(page);
    }


    /**
     * 批量添加上料记录
     *
     * @param list
     * @return
     */
    @Operation(summary = "批量添加上料记录", description = "批量添加上料记录")
    @PostMapping("/add/record/list")
    public Result addRecordList(@RequestBody List<FeedRecordEntity> list) {
        feedRecordService.addFeedRecordList(list);
        return Result.success();
    }

    /**
     * 修改上料记录
     *
     * @param feedRecordEntity
     * @return
     */
    @Operation(summary = "修改上料记录", description = "修改上料记录")
    @PostMapping("/update/record")
    public Result updateRecord(@RequestBody FeedRecordEntity feedRecordEntity) {
        feedRecordService.updateById(feedRecordEntity);
        return Result.success();
    }

    /**
     * 删除上料记录
     *
     * @param id
     * @return
     */
    @Operation(summary = "删除上料记录", description = "删除上料记录")
    @DeleteMapping("/delete/record/{id}")
    public Result deleteFeedRecord(@PathVariable Integer id) {
        feedRecordService.deleteFeedRecord(id, getUsername());
        return Result.success();
    }

}
