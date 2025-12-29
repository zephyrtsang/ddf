package com.yelink.dfs.open.v1.production;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.ReplaceSchemeEntity;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.dto.ReplaceSchemeSelectDTO;
import com.yelink.dfs.open.v1.production.dto.MainMaterialCodeParam;
import com.yelink.dfs.open.v1.production.dto.ReplaceMaterialCodeParam;
import com.yelink.dfs.open.v1.production.dto.ReplaceSchemeDeleteDTO;
import com.yelink.dfs.open.v1.production.dto.ReplaceSchemeInsertDTO;
import com.yelink.dfs.open.v1.production.dto.ReplaceSchemeMaterialReturnDTO;
import com.yelink.dfs.open.v1.production.dto.ReplaceSchemeReturnDTO;
import com.yelink.dfs.open.v1.production.dto.ReplaceSchemeUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.ReplaceSchemeUpdateInsertDTO;
import com.yelink.dfs.open.v1.production.dto.SchemeCodeDetailDTO;
import com.yelink.dfs.service.product.ReplaceSchemeExtendService;
import com.yelink.dfs.service.product.ReplaceSchemeService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.CollectionCopyUtils;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description: 物料替代方案对外 接口
 * @Author: zhuangwq
 * @Date: 2022/12/12
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/replace_schemes")
@Tag(name = "工艺中心/V1/物料替代方案接口")
public class ReplaceSchemeOpenController extends BaseController {

    private ReplaceSchemeService replaceSchemeService;
    private ReplaceSchemeExtendService replaceSchemeExtendService;

    /**
     * 查询替代方案列表
     *
     * @param
     * @return
     */
    @Operation(summary = "查询替代方案列表", description = "查询替代方案列表")
    @PostMapping("/list")
    public Result<PageResult<ReplaceSchemeEntity>> getList(@RequestBody ReplaceSchemeSelectDTO selectDTO) {
        Page<ReplaceSchemeEntity> list = replaceSchemeService.getList(selectDTO);
        return Result.success(list);
    }

    /**
     * 新增替代方案
     *
     * @param
     * @return
     */
    @Operation(summary = "新增替代方案", description = "返回状态码说明：\n" +
            "8512：替代方案重复")
    @PostMapping("/add")
    public Result<Integer> add(@RequestBody @Validated ReplaceSchemeInsertDTO insertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        ReplaceSchemeEntity entity = JacksonUtil.convertObject(insertDTO, ReplaceSchemeEntity.class);
        replaceSchemeService.add(entity, entity.getCreateBy());
        return Result.success(entity.getId());
    }

    /**
     * 新增生效的替代方案
     *
     * @param
     * @return
     */
    @Operation(summary = "新增生效的替代方案", description = "返回状态码说明：\n" +
            "8512：替代方案重复")
    @PostMapping("/add/release")
    public Result<Integer> addReleasedOrder(@RequestBody @Validated ReplaceSchemeInsertDTO insertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        ReplaceSchemeEntity entity = JacksonUtil.convertObject(insertDTO, ReplaceSchemeEntity.class);
        replaceSchemeService.addReleasedOrder(entity, getUsername());
        return Result.success(entity.getId());
    }

    /**
     * 新增-更新替代方案
     *
     * @param
     * @return
     */
    @Operation(summary = "新增-更新替代方案", description = "新增-更新替代方案，唯一标识:方案编码，不存在新增，存在则更新，返回状态码说明：\n" +
            "8512：替代方案重复")
    @PostMapping("/upsert")
    public Result<Integer> upsertReplaceSchema(@RequestBody @Validated ReplaceSchemeUpdateInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        ReplaceSchemeEntity entity = JacksonUtil.convertObject(dto, ReplaceSchemeEntity.class);
        replaceSchemeService.upsert(entity, getUsername());
        return Result.success(entity.getId());
    }

    /**
     * 更新替代方案
     *
     * @param
     * @return
     */
    @Operation(summary = "更新替代方案", description = "返回状态码说明：\n" +
            "8512：替代方案重复")
    @PutMapping("/update")
    public Result update(@RequestBody @Validated ReplaceSchemeUpdateDTO updateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        // 将对外接口的参数转换成系统中需要的参数
        ReplaceSchemeEntity entity = JacksonUtil.convertObject(updateDTO, ReplaceSchemeEntity.class);
        replaceSchemeService.update(entity, getUsername());
        return Result.success();
    }

    /**
     * 删除替代方案
     *
     * @param id
     * @return
     */
    @Parameter(name = "id", required = true, description = "替代方案id")
    @Operation(summary = "删除替代方案")
    @DeleteMapping("/delete/{id}")
    public Result remove(@PathVariable(value = "id") Integer id) {
        replaceSchemeService.remove(id);
        return Result.success();
    }

    /**
     * 通过名称/编码删除替代方案
     *
     * @param dto
     * @return
     */
    @Operation(summary = "通过名称/编码删除替代方案")
    @DeleteMapping("/delete")
    public Result remove(@RequestBody ReplaceSchemeDeleteDTO dto) {
        ReplaceSchemeEntity replaceSchemeEntity;
        if (StringUtils.isNotBlank(dto.getSchemeCode())) {
            replaceSchemeEntity = replaceSchemeService.lambdaQuery().eq(ReplaceSchemeEntity::getSchemeCode, dto.getSchemeCode()).one();
        } else if (StringUtils.isNotBlank(dto.getSchemeName())) {
            replaceSchemeEntity = replaceSchemeService.lambdaQuery().eq(ReplaceSchemeEntity::getSchemeName, dto.getSchemeName()).one();
        } else {
            return Result.fail();
        }
        if (replaceSchemeEntity == null) {
            return Result.success();
        }
        replaceSchemeService.remove(replaceSchemeEntity.getId());
        return Result.success();
    }

    /**
     * 通过ID获取详情
     *
     * @param id
     * @return
     */
    @Parameter(name = "id", required = true, description = "替代方案id")
    @Operation(summary = "通过ID获取详情")
    @GetMapping("/detail/{id}")
    public Result<ReplaceSchemeEntity> detailById(@PathVariable(value = "id") Integer id) {
        return Result.success(replaceSchemeExtendService.detail(id));
    }

    /**
     * 通过方案编号获取详情
     *
     * @param
     * @return
     */
    @Operation(summary = "通过方案编号获取详情")
    @PostMapping("/detail")
    public Result<ReplaceSchemeEntity> detailBySchemeCode(@RequestBody SchemeCodeDetailDTO param) {
        ReplaceSchemeEntity one = replaceSchemeService.lambdaQuery().eq(ReplaceSchemeEntity::getSchemeCode, param.getSchemeCode()).one();
        if (one == null) {
            return Result.success();
        }
        return Result.success(replaceSchemeExtendService.detail(one.getId()));
    }

    /**
     * 通过主物料编号查询关联的替代物
     *
     * @param param 主物料编号
     * @return
     */
    @Operation(summary = "通过主物料编号查询关联的替代物")
    @PostMapping("/replace/material")
    public Result<List<ReplaceSchemeMaterialReturnDTO>> getReplaceMaterial(@RequestBody MainMaterialCodeParam param) {
        List<ReplaceSchemeMaterialEntity> replaceMaterialEntities = replaceSchemeService.getReplaceMaterial(param.getMainMaterialCode());
        List<ReplaceSchemeMaterialReturnDTO> returnList = CollectionCopyUtils.copyList(replaceMaterialEntities, ReplaceSchemeMaterialReturnDTO.class);
        return Result.success(returnList);
    }

    /**
     * 通过替代物编号查询关联的主物料
     *
     * @param param 替代物料编号
     * @return
     */
    @Operation(summary = "通过替代物编号查询关联的主物料")
    @PostMapping("/main/material")
    public Result<List<ReplaceSchemeReturnDTO>> getMainMaterial(@RequestBody ReplaceMaterialCodeParam param) {
        List<ReplaceSchemeEntity> mainMaterialEntities = replaceSchemeService.getMainMaterial(param.getReplaceMaterialCode());
        List<ReplaceSchemeReturnDTO> returnList = CollectionCopyUtils.copyList(mainMaterialEntities, ReplaceSchemeReturnDTO.class);
        return Result.success(returnList);
    }


}
