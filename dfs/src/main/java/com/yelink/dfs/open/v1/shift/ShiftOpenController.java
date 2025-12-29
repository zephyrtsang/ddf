package com.yelink.dfs.open.v1.shift;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.open.v1.shift.dto.ShiftInsertDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftSelectDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftUpdateDTO;
import com.yelink.dfs.open.v1.shift.dto.ShiftVO;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@Tag(name = "配置中心/V1/班次配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/shifts")
public class ShiftOpenController extends BaseController {

    private ShiftService shiftService;


    @Operation(summary = "查询班次配置列表", description = "班次配置")
    @PostMapping("/page")
    public Result<PageResult<ShiftVO>> getList(@RequestBody ShiftSelectDTO dto) {
        Page<ShiftEntity> page = shiftService.getList(dto.getShiftType(), dto.getCurrent(), dto.getSize());

        return Result.covertPageSuccess(page, ShiftVO::convertToDto);
    }


    @Parameters({
            @Parameter(name = "id", description = "班次id")
    })
    @Operation(summary = "获取班次配置详情", description = "班次配置")
    @GetMapping("/detail/{id}")
    public Result<ShiftVO> getShiftDetail(@PathVariable Integer id) {
        ShiftEntity entity = shiftService.selectById(id);
        ShiftVO dto = ShiftVO.convertToDto(entity);
        return Result.success(dto);
    }


    @Operation(summary = "新增班次配置", description = "班次配置")
    @PostMapping("/add")
    public Result<?> addShift(@RequestBody @Validated ShiftInsertDTO dto) {
        ShiftEntity entity = dto.convertToEntity();
        entity.setCreateTime(new Date());
        shiftService.addEntity(entity);
        return Result.success();
    }


    @Operation(summary = "更新班次配置", description = "班次配置")
    @PutMapping("/update")
    public Result<?> updateShift(@RequestBody @Validated ShiftUpdateDTO dto) {
        ShiftEntity entity = dto.convertToEntity();
        entity.setUpdateTime(new Date());
        shiftService.updateEntity(entity);
        return Result.success();
    }

    @Parameters({
            @Parameter(name = "id", description = "班次id")
    })
    @Operation(summary = "删除班次配置", description = "班次配置")
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteShift(@PathVariable Integer id) {
        shiftService.delEntity(id);
        return Result.success();
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            shift.add：新增班次
            shift.update：修改班次
            shift.delete：删除班次""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增班次", description = "shift.add"),
                    @Parameter(name = "修改班次", description = "shift.update"),
                    @Parameter(name = "删除班次", description = "shift.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<ShiftEntity>> message() {
        return KafkaMessageResult.success();
    }

}







