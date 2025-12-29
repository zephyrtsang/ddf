package com.yelink.dfs.open.v1.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.order.TakeOutApplicationEntity;
import com.yelink.dfs.entity.order.dto.TakeOutApplicationSelectDTO;
import com.yelink.dfs.service.order.TakeOutApplicationService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Description: 生产领料申请单对外开放接口
 * @Author: Chensn
 * @Date: 2022/09/16
 */
@Tag(name = "任务中心/V1/生产领料申请单接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/take/out/application")
public class TakeOutApplicationOpenController extends BaseController {

    private TakeOutApplicationService takeOutApplicationService;


    /**
     * 查询生产领料申请单列表
     */
    @Operation(summary = "查询生产领料申请单列表")
    @PostMapping("/list")
    public Result<PageResult<TakeOutApplicationEntity>> takeOutApplicationList(@RequestBody TakeOutApplicationSelectDTO selectDTO) {
        Page<TakeOutApplicationEntity> list = takeOutApplicationService.getTakeOutApplicationList(selectDTO);
        return Result.success(list);
    }

    /**
     * 通过id查询生产领料申请单详情
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过id查询生产领料申请单详情")
    @GetMapping("/detail/{id}")
    public Result<TakeOutApplicationEntity> takeOutApplicationById(@PathVariable(value = "id") Integer id) {
        TakeOutApplicationEntity entity = takeOutApplicationService.getTakeOutApplication(id);
        return Result.success(entity);
    }

    /**
     * 通过生产领料申请单号查询生产领料申请单详情
     *
     * @param applicationNum
     * @return
     */
    @Operation(summary = "通过生产领料申请单号查询生产领料申请单详情")
    @GetMapping("/detail/by/number")
    public Result<TakeOutApplicationEntity> takeOutApplicationByNumber(@RequestParam(value = "applicationNum") String applicationNum) {
        TakeOutApplicationEntity entity = takeOutApplicationService.getTakeOutApplicationByNumber(applicationNum);
        return Result.success(entity);
    }

    /**
     * 创建生产领料单
     *
     * @param entity
     * @return
     */
    @Operation(summary = "创建生产领料申请单")
    @PostMapping("/add")
    // @OperLog(module = "工单管理", type = OperationType.ADD, desc = "创建了单号为#{applicationNum}的生产领料申请单")
    @OpLog(module = "工单管理",
            opType = OperationType.ADD,
            objectType = "生产领料单",
            detail = "创建了单号为#{applicationNum}的生产领料单",
            serviceClass = TakeOutApplicationService.class
    )
    public Result createTakeOutApplication(@RequestBody @Validated({TakeOutApplicationEntity.Insert.class}) TakeOutApplicationEntity entity,
                                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        TakeOutApplicationEntity takeOutApplication = takeOutApplicationService.createTakeOutApplication(entity);
        return Result.success(takeOutApplication.getId());
    }

    /**
     * 创建生效生产领料单
     *
     * @param entity
     * @return
     */
    @Operation(summary = "创建生效生产领料申请单")
    @PostMapping("/add/released")
    // @OperLog(module = "工单管理", type = OperationType.ADD, desc = "创建了单号为#{applicationNum}的生产领料申请单")
    @OpLog(module = "工单管理",
            opType = OperationType.ADD,
            objectType = "生产领料单",
            detail = "创建了单号为#{applicationNum}的生产领料单",
            serviceClass = TakeOutApplicationService.class
    )
    public Result addReleasedApplication(@RequestBody @Validated({TakeOutApplicationEntity.Insert.class}) TakeOutApplicationEntity entity,
                                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        TakeOutApplicationEntity applicationEntity = takeOutApplicationService.addReleasedApplication(entity, null);
        return Result.success(applicationEntity.getId());
    }

    /**
     * 更新生产领料申请单
     *
     * @param entity
     * @return
     */
    @Operation(summary = "更新生产领料申请单")
    @PutMapping("/update")
    // @OperLog(module = "工单管理", type = OperationType.UPDATE, desc = "更新了单号为#{applicationNum}的生产领料申请单")
    @OpLog(module = "工单管理",
            opType = OperationType.UPDATE,
            objectType = "生产领料单",
            detail = "更新了单号为#{applicationNum}的生产领料单",
            serviceClass = TakeOutApplicationService.class,
            queryMethod = "getTakeOutApplication",
            idField = "#entity.id"
    )
    public Result updateTakeOutApplication(@RequestBody @Validated({TakeOutApplicationEntity.Update.class}) TakeOutApplicationEntity entity,
                                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        TakeOutApplicationEntity takeOutApplicationEntity = takeOutApplicationService.updateTakeOutApplication(entity, getUsername());
        return Result.success(takeOutApplicationEntity);
    }

    /**
     * 删除生产领料申请单
     *
     * @param id
     * @return
     */
    @Operation(summary = "删除生产领料申请单")
    @DeleteMapping("/delete/{id}")
    // @OperLog(module = "工单管理", type = OperationType.DELETE, desc = "删除了单号为#{applicationNum}的生产领料申请单")
    @OpLog(module = "工单管理",
            opType = OperationType.DELETE,
            objectType = "生产领料单",
            detail = "删除了单号为#{applicationNum}的生产领料单",
            serviceClass = TakeOutApplicationService.class,
            idField = "#id"
    )
    public Result deleteTakeOutApplication(@PathVariable("id") Integer id) {
        return Result.success(takeOutApplicationService.deleteTakeOutApplication(id));
    }


}
