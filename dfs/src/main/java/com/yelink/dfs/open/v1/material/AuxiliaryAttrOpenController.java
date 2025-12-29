package com.yelink.dfs.open.v1.material;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfscommon.constant.dfs.AuxiliartAttrValueStateEnum;
import com.yelink.dfscommon.constant.dfs.AuxiliaryAttrStateEnum;
import com.yelink.dfs.entity.common.CommonState;
import com.yelink.dfs.entity.product.AuxiliaryAttrSelectDTO;
import com.yelink.dfs.entity.product.dto.AuxiliaryAttrValueSelectDTO;
import com.yelink.dfs.open.v1.material.dto.AuxiliaryAttrValueInsertDTO;
import com.yelink.dfs.service.product.AuxiliaryAttrService;
import com.yelink.dfs.service.product.AuxiliaryAttrValueService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ApproveDTO;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.AuxiliaryAttrValueEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author zhuang
 * @description 物料属性
 * @Date 2021/4/14
 */
@Tag(name = "工艺中心/V1/特征参数和特征值接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/auxiliary/attr")
public class AuxiliaryAttrOpenController extends BaseController {

    private AuxiliaryAttrService auxiliaryAttrService;
    private AuxiliaryAttrValueService auxiliaryAttrValueService;

    /**
     * 分页查询特征参数列表
     *
     * @param
     * @return
     */
    @Operation(summary = "分页查询特征参数列表", description = "分页查询特征参数列表")
    @PostMapping("/list")
    public Result<PageResult<AuxiliaryAttrEntity>> getList(@RequestBody AuxiliaryAttrSelectDTO selectDTO) {
        Page<AuxiliaryAttrEntity> page = auxiliaryAttrService.getList(selectDTO);
        return Result.success(page);
    }

    /**
     * 新增特征参数
     *
     * @param
     * @return
     */
    @Operation(summary = "新增特征参数", description = "新增特征参数")
    @PostMapping("/add")
    @OpLog(module = "物料特征参数",
            opType = OperationType.ADD,
            objectType = "物料特征参数",
            detail = "新增了编码#{auxiliaryAttrCode},名称#{auxiliaryAttrName}物料特征参数",
            serviceClass = AuxiliaryAttrService.class,
            queryMethod = "detail",
            idField = "#entity.auxiliaryAttrCode")
    public Result add(@RequestBody AuxiliaryAttrEntity entity) {
        String username = getUsername();
        entity.setCreateBy(username);
        entity.setUpdateBy(username);
        auxiliaryAttrService.add(entity);
        return Result.success(entity.getId());
    }

    /**
     * 新增生效的特征参数
     *
     * @param
     * @return
     */
    @Operation(summary = "新增生效的特征参数", description = "新增生效的特征参数")
    @PostMapping("/add/release")
    @OpLog(module = "物料特征参数",
            opType = OperationType.ADD,
            objectType = "物料特征参数",
            detail = "新增了编码#{auxiliaryAttrCode},名称#{auxiliaryAttrName}物料特征参数",
            serviceClass = AuxiliaryAttrService.class,
            queryMethod = "detail",
            idField = "#entity.auxiliaryAttrCode")
    public Result addRelease(@RequestBody AuxiliaryAttrEntity entity) {
        String username = getUsername();
        entity.setCreateBy(username);
        entity.setUpdateBy(username);
        auxiliaryAttrService.addRelease(entity);
        return Result.success(entity.getId());
    }

    /**
     * 更新特征参数
     *
     * @param
     * @return
     */
    @Operation(summary = "更新特征参数", description = "更新特征参数")
    @PutMapping("/update")
    @OpLog(module = "物料特征参数",
            opType = OperationType.UPDATE,
            objectType = "物料特征参数",
            detail = "更新了编码#{auxiliaryAttrCode},名称#{auxiliaryAttrName}物料特征参数",
            serviceClass = AuxiliaryAttrService.class,
            queryMethod = "detail",
            idField = "#entity.auxiliaryAttrCode")
    public Result update(@RequestBody AuxiliaryAttrEntity entity) {
        String username = getUsername();
        entity.setUpdateBy(username);
        auxiliaryAttrService.update(entity);
        return Result.success();
    }

    /**
     * 删除特征参数
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "auxiliaryAttrCode", description = "特征参数编号", required = true)
    })
    @Operation(summary = "删除特征参数", description = "删除特征参数")
    @DeleteMapping("/delete")
    @OpLog(module = "物料特征参数",
            opType = OperationType.DELETE,
            objectType = "物料特征参数",
            detail = "删除了编码#{auxiliaryAttrCode},名称#{auxiliaryAttrName}物料特征参数",
            serviceClass = AuxiliaryAttrService.class,
            queryMethod = "detail",
            idField = "#auxiliaryAttrCode")
    public Result delete(@RequestParam(value = "auxiliaryAttrCode") String auxiliaryAttrCode) {
        auxiliaryAttrService.delete(auxiliaryAttrCode);
        return Result.success();
    }

    /**
     * 获取详情
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "auxiliaryAttrCode", description = "特征参数编号", required = true)
    })
    @Operation(summary = "获取详情", description = "获取详情")
    @GetMapping("/detail")
    public Result<AuxiliaryAttrEntity> detail(@RequestParam(value = "auxiliaryAttrCode") String auxiliaryAttrCode) {
        return Result.success(auxiliaryAttrService.detail(auxiliaryAttrCode));
    }

    /**
     * 审批
     */
    @Operation(summary = "审批", description = "审批")
    @PostMapping("/examine/approve")
    @OpLog(module = "物料特征参数",
            opType = OperationType.UPDATE,
            objectType = "物料特征参数",
            detail = "审批了编码#{auxiliaryAttrCode},名称#{auxiliaryAttrName}物料特征参数",
            serviceClass = AuxiliaryAttrService.class,
            idField = "#id")
    public Result examineOrApprove(@RequestBody @Valid ApproveDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        auxiliaryAttrService.examineOrApprove(dto.getApprovalStatus(), dto.getApprovalSuggestion(), dto.getId(), dto.getActualApprover());
        return Result.success();
    }

    /**
     * 批量审批
     *
     * @return
     */
    @Operation(summary = "批量审批", description = "批量审批")
    @PostMapping("/approve/batch")
    @OpLog(
            module = "物料特征参数",
            opType = OperationType.UPDATE,
            objectType = "物料特征参数",
            detail = "审批了编码#{auxiliaryAttrCode},名称#{auxiliaryAttrName}物料特征参数",
            serviceClass = AuxiliaryAttrService.class,
            idField = "#dto.ids"
    )
    public Result approveBatch(@RequestBody ApproveBatchDTO dto) {
        dto.setActualApprover(getUsername());
        auxiliaryAttrService.approveBatch(dto);
        return Result.success();
    }

    /**
     * 查询特征值列表
     *
     * @param valueDTO
     * @return
     */
    @Operation(summary = "查询特征值列表", description = "查询特征值列表")
    @PostMapping("/value/list")
    public Result<List<AuxiliaryAttrValueEntity>> getValueList(@RequestBody @Valid AuxiliaryAttrValueSelectDTO valueDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        List<AuxiliaryAttrValueEntity> list = auxiliaryAttrValueService.getList(valueDTO);
        return Result.success(list);
    }

    /**
     * 获取特征参数状态枚举
     *
     * @param
     * @return
     */
    @Operation(summary = "获取特征参数状态枚举", description = "获取特征参数状态枚举")
    @GetMapping("/state")
    public Result<List<CommonState>> getState() {
        List<CommonState> list = new ArrayList<>();
        AuxiliaryAttrStateEnum[] values = AuxiliaryAttrStateEnum.values();
        for (AuxiliaryAttrStateEnum value : values) {
            CommonState type = new CommonState();
            type.setCode(value.getCode());
            type.setName(value.getName());
            list.add(type);
        }
        return Result.success(list);
    }

    /**
     * 获取特征值状态枚举
     *
     * @param
     * @return
     */
    @Operation(summary = "获取特征值状态枚举", description = "获取特征值状态枚举")
    @GetMapping("/value/state")
    public Result<List<CommonState>> getValueState() {
        List<CommonState> list = new ArrayList<>();
        AuxiliartAttrValueStateEnum[] values = AuxiliartAttrValueStateEnum.values();
        for (AuxiliartAttrValueStateEnum value : values) {
            CommonState type = new CommonState();
            type.setCode(value.getCode());
            type.setName(value.getName());
            list.add(type);
        }
        return Result.success(list);
    }

    /**
     * 新增特征值
     *
     * @param list
     * @return
     */
    @Operation(summary = "新增特征值", description = "新增特征值")
    @PostMapping("/value/add")
    public Result addValue(@RequestBody @Valid List<AuxiliaryAttrValueInsertDTO> list, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        if (CollectionUtils.isEmpty(list)) {
            return Result.success();
        }
        List<AuxiliaryAttrValueEntity> attrValueEntities = JacksonUtil.convertArray(list, AuxiliaryAttrValueEntity.class);
        Date date = new Date();
        for (AuxiliaryAttrValueEntity entity : attrValueEntities) {
            Long count = auxiliaryAttrValueService.lambdaQuery()
                    .eq(AuxiliaryAttrValueEntity::getAuxiliaryAttrCode, entity.getAuxiliaryAttrCode())
                    .eq(AuxiliaryAttrValueEntity::getValueName, entity.getValueName())
                    .count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.AUXILIARY_ATTR_VALUE_IS_REPEAT.fmtDes(entity.getAuxiliaryAttrCode(), entity.getValueName()));
            }
            if (StringUtils.isBlank(entity.getValueCode())) {
                entity.setValueCode(UUID.randomUUID().toString());
            }
            entity.setCreateTime(date);
            entity.setUpdateTime(date);
        }
        auxiliaryAttrValueService.saveBatch(attrValueEntities);
        return Result.success();
    }

}
