package com.yelink.dfs.open.v1.task;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.task.OrderRelationEntity;
import com.yelink.dfs.entity.task.dto.OrderRelationDeleteDTO;
import com.yelink.dfs.entity.task.dto.OrderRelationInsertDTO;
import com.yelink.dfs.entity.task.dto.OrderRelationSelectDTO;
import com.yelink.dfs.entity.task.dto.OrderRelationUpdateDTO;
import com.yelink.dfs.service.task.OrderRelationService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/order_relation")
@Tag(name = "任务中心/V1/单据关系配置")
public class OrderRelationOpenController extends BaseController {

    private OrderRelationService orderRelationService;

    /**
     * 查询单据关系
     *
     */
    @PostMapping("/list")
    @Operation(summary = "查询单据关系列表")
    public Result<List<OrderRelationEntity>> getFormRelation(@RequestBody OrderRelationSelectDTO dto) {
        List<OrderRelationEntity> list = orderRelationService.getList(dto);
        return Result.success(list);
    }

    /**
     * 新增单据关系
     */
    @Operation(summary = "新增单据关系")
    @PostMapping("/add")
    public Result<?> addFromRelation(@RequestBody @Validated OrderRelationInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        OrderRelationEntity entity = JacksonUtil.convertObject(dto, OrderRelationEntity.class);
        orderRelationService.add(entity);
        return Result.success();
    }

    /**
     * 更新单据关系
     *
     */
    @Operation(summary = "更新单据关系")
    @PostMapping("/update")
    public Result<?> updateFromRelation(@RequestBody @Validated OrderRelationUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        OrderRelationEntity entity = JacksonUtil.convertObject(dto, OrderRelationEntity.class);
        orderRelationService.updateByCondition(entity);
        return Result.success();
    }

    /**
     * 删除单据关系
     */
    @Operation(summary = "删除单据关系")
    @PostMapping("/delete")
    public Result<?> deleteFromRelation(@RequestBody OrderRelationDeleteDTO dto) {
        orderRelationService.delete(dto);
        return Result.success();
    }
}
