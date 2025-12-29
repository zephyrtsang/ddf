package com.yelink.dfs.open.v1.common;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.common.dto.DictDTO;
import com.yelink.dfs.open.v1.common.dto.DictInsertDTO;
import com.yelink.dfs.open.v1.common.dto.DictUpdateDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;


/**
 * @Description: 基础配置对外接口
 * @Author: zengzhengfu
 * @Date: 2021/4/8
 */
@Tag(name = "配置中心/V1/基础配置接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/dicts")
public class DictOpenController extends BaseController {

    private DictService dictService;

    /**
     * 查询基础配置详情
     */
    @Parameters({
            @Parameter(name = "id", description = "配置ID", required = true)
    })
    @Operation(summary = "查询基础配置详情信息", description = "查询基础配置详情信息")
    @GetMapping("/common/detail")
    public Result<DictEntity> termsDetailById(@RequestParam String id) {
        DictEntity dictEntity = dictService.getById(id);
        return Result.success(dictEntity);
    }

    /**
     * 新增基础配置
     *
     * @param dto
     * @return
     */
    @Operation(summary = "新增基础配置", description = "新增基础配置")
    @PostMapping("/common/insert")
    public Result<DictEntity> addUnits(@RequestBody DictInsertDTO dto) {
        DictEntity entity = JacksonUtil.convertObject(dto, DictEntity.class);
        return Result.success(dictService.add(entity));
    }

    /**
     * 修改基础配置
     *
     * @param dto
     * @param bindingResult
     * @return
     */
    @Operation(summary = "修改基础配置", description = "修改基础配置")
    @PutMapping("/common/update")
    public Result<DictEntity> updateUnit(@RequestBody DictUpdateDTO dto, BindingResult bindingResult) {
        DictEntity entity = JacksonUtil.convertObject(dto, DictEntity.class);

        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        entity.setUpdateTime(new Date());
        dictService.edit(entity);
        return Result.success(entity);
    }

    /**
     * 删除基础配置
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "配置ID", required = true)
    })
    @Operation(summary = "删除基础配置", description = "删除基础配置")
    @DeleteMapping("/common/delete/{id}")
    public Result<DictEntity> deleteUnit(@PathVariable Integer id) {
        DictEntity byId = dictService.getById(id);
        dictService.delete(id);
        return Result.success(byId);
    }

    /**
     * 查询基础配置列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询基础配置列表", description = "查询基础配置列表")
    @PostMapping("/common/type/list")
    public Result<PageResult<DictEntity>> commonTypeList(@RequestBody DictDTO dto) {
        Page<DictEntity> list = dictService.commonTypeList(dto);
        return Result.success(list);
    }


    /**
     * 设置首班最早开始时间
     *
     * @param time
     * @param username
     * @return
     * @Deprecated 这个方法在2.26版本开始不再使用
     */
    @Deprecated
    @Parameters({
            @Parameter(name = "time", description = "首班最早开始时间", required = true),
            @Parameter(name = "username", description = "创建人", required = true)
    })
    @Operation(summary = "设置首班开始时间", description = "设置首班开始时间", hidden = true)
    @PutMapping("/set/begin/time")
    public Result<DictEntity> setBeginTimeOfDay(@RequestParam(value = "time") String time,
                                                @RequestParam(value = "username") String username) {
        DictEntity dictEntity = dictService.setBeginTimeOfDay(time, username);
        return Result.success(dictEntity);
    }

    /**
     * 查询首班最早开始时间
     *
     * @return
     * @Deprecated 这个方法在2.26版本开始不再使用
     */
    @Deprecated
    @Operation(summary = "查询首班开始时间", description = "查询首班开始时间", hidden = true)
    @GetMapping("/get/begin/time")
    public Result<DictEntity> getBeginTimeOfDay() {
        DictEntity entity = dictService.getBeginTimeEntity();
        return Result.success(entity);
    }

    /**
     * 根据类型查询配置
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "type", description = "类型", required = true)
    })
    @Operation(summary = "根据类型查询配置", description = "根据类型查询配置")
    @GetMapping("/list/by/type")
    public Result<List<DictEntity>> listByType(@RequestParam String type) {
        return Result.success(dictService.listByType(type));
    }

}

