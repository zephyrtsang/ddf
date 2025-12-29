package com.yelink.dfs.open.v2.code;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.open.v2.code.dto.ScannerCheckMaterialDTO;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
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
@Tag(name = "标识中心/V2/上料记录接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/feeds")
public class FeedOpenV2Controller extends BaseController {

    private FeedRecordService feedRecordService;
    private ProcedureControllerConfigService procedureControllerConfigService;

    /**
     * 上料检查
     */
    @Operation(summary = "上料检查", description = "上料检查")
    @PostMapping("/scanner/check/material")
    public Result<MaterialFieldVO> scannerCheckMaterial(@RequestBody @Validated ScannerCheckMaterialDTO dto) {
        MaterialEntity materialEntity = feedRecordService.feedScannerCheckMaterial(dto.getCheckType(),
                dto.getScannerMaterialCode(), dto.getWorkOrderNumber(), dto.getCraftProcedureId());
        return Result.success(materialEntity, MaterialFieldVO.class);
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
    @Parameter(name = "id", description = "", in = ParameterIn.PATH, required = true)
    @Operation(summary = "删除上料记录", description = "删除上料记录")
    @DeleteMapping("/delete/record/{id}")
    public Result deleteFeedRecord(@PathVariable Integer id) {
        feedRecordService.deleteFeedRecord(id, getUsername());
        return Result.success();
    }

}
