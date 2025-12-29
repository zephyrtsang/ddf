package com.yelink.dfs.open.v1.feed;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.feed.FeedBackDefinitionEntity;
import com.yelink.dfs.open.v1.feed.dto.FeedBackDefinitionDTO;
import com.yelink.dfs.open.v1.feed.dto.FeedBackDefinitionEditDTO;
import com.yelink.dfs.open.v1.feed.dto.FeedBackDefinitionSelectDTO;
import com.yelink.dfs.service.feed.FeedBackDefinitionService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @author shiqidi
 */
@Tag(name = "工作中心/V1/品质反馈定义接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/feed/back")
public class FeedBackDefinitionOpenController extends BaseController {

    private FeedBackDefinitionService feedBackDefinitionService;


    @Operation(summary = "获取品质反馈列表")
    @PostMapping("/list")
    public Result<PageResult<FeedBackDefinitionDTO>> listPage(@RequestBody FeedBackDefinitionSelectDTO dto) {
        Page<FeedBackDefinitionEntity> list = feedBackDefinitionService.getList(FeedBackDefinitionSelectDTO.convertToEntity(dto));
        return Result.covertPageSuccess(list, FeedBackDefinitionDTO::convertToDTO);
    }


    @Operation(summary = "新增品质反馈定义")
    @PostMapping("/add")
    public Result<?> add(@RequestBody FeedBackDefinitionEditDTO dto) {
        FeedBackDefinitionEntity entity = FeedBackDefinitionEditDTO.convertToEntity(dto);
        entity.setId(null);
        entity.setCreateBy(this.getUsername());
        entity.setCreateTime(new Date());
        feedBackDefinitionService.save(entity);
        return Result.success();
    }


    @Operation(summary = "修改品质反馈定义")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody FeedBackDefinitionEditDTO dto) {
        FeedBackDefinitionEntity entity = FeedBackDefinitionEditDTO.convertToEntity(dto);
        entity.setUpdateBy(this.getUsername());
        entity.setUpdateTime(new Date());
        feedBackDefinitionService.updateById(entity);
        return Result.success();
    }

    @Parameters({
            @Parameter(name = "id", description = "id"),
    })
    @Operation(summary = "删除品质反馈定义")
    @DeleteMapping("/del/{id}")
    public Result<?> edit(@PathVariable Integer id) {
        feedBackDefinitionService.removeById(id);
        return Result.success();
    }


}
