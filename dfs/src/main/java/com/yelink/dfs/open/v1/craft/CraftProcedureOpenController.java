package com.yelink.dfs.open.v1.craft;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.entity.product.ProcedureRelationWorkHoursEntity;
import com.yelink.dfs.entity.product.ProcessParameterConfigEntity;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureFileUpdateDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureInsertEntity;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureSelectDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureUpdateEntity;
import com.yelink.dfs.open.v1.craft.dto.ProcedureMaterialDTO;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfs.service.product.ProcedureMaterialUsedService;
import com.yelink.dfs.service.product.ProcedureRelationWorkHoursService;
import com.yelink.dfs.service.product.ProcessParameterConfigService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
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

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @Description: 工艺工序对外接口
 * @Author: shenzm
 * @Date: 2022/10/9
 */
@Tag(name = "工艺中心/V1/工艺工序接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/crafts/procedures")
public class CraftProcedureOpenController extends BaseController {

    private CraftProcedureService craftProcedureService;
    private ProcedureMaterialUsedService procedureMaterialUsedService;
    private ProcedureControllerConfigService procedureControllerConfigService;
    private ProcessParameterConfigService processParameterConfigService;
    private ProcedureRelationWorkHoursService procedureRelationWorkHoursService;
    /**
     * 查询工艺路线的工序列表
     *
     * @param
     * @return
     */
    @GetMapping("/list/{craftId}")
    @Operation(summary = "查询工艺下的工序列表", description = "查询工艺下的工序列表")
    @Parameter(name = "craftId", description = "工艺id", required = true)
    public Result<List<CraftProcedureDTO>> getProcedureList(@PathVariable(value = "craftId") Integer craftId) {
        List<CraftProcedureEntity> list = craftProcedureService.getProcedureList(craftId);

        List<Integer> procedureIds = list.stream().map(CraftProcedureEntity::getProcedureId).collect(Collectors.toList());
        Map<Integer, String> procedureIdCodeMap = craftProcedureService.getProcedureIdCodeMap(procedureIds);
        List<CraftProcedureDTO> craftProcedureDTOS = JacksonUtil.convertArray(list, CraftProcedureDTO.class);

        for (CraftProcedureDTO dto : craftProcedureDTOS) {
            dto.setProcedureCode(procedureIdCodeMap.get(dto.getProcedureId()));
        }
        return Result.success(craftProcedureDTOS);
    }

    /**
     * 查询工艺路线的工序列表
     *
     * @param
     * @return
     */
    @PostMapping("/list")
    @Operation(summary = "查询工艺下的工序列表", description = "查询工艺下的工序列表")
    public Result<List<CraftProcedureDTO>> getProcedureList(@RequestBody CraftProcedureSelectDTO craftProcedureSelectDTO) {
        List<CraftProcedureDTO> craftProcedureDTOS = craftProcedureService.getProcedureList(craftProcedureSelectDTO);
        return Result.success(craftProcedureDTOS);
    }

    /**
     * 查询工序配置详细信息
     *
     * @param
     * @return
     */
    @GetMapping("/config")
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id")
    })
    @Operation(summary = "查询工序配置详细信息", description = "查询工序配置详细信息")
    public Result<CraftProcedureDTO> getProcedureConfig(@RequestParam(value = "craftProcedureId") Integer craftProcedureId) {
        CraftProcedureEntity procedureEntity = craftProcedureService.getProcedureConfig(craftProcedureId);
        return Result.success(JacksonUtil.convertObject(procedureEntity, CraftProcedureDTO.class));
    }

    /**
     * 修改工艺工序
     *
     * @param
     * @return
     */
    @Operation(summary = "修改工艺工序", description = "修改工艺工序")
    @PutMapping("/update")
    public Result updateCraftProcedure(@RequestBody CraftProcedureUpdateEntity dto) {
        CraftProcedureEntity entity = JSONObject.parseObject(JSON.toJSONString(dto), CraftProcedureEntity.class);
        craftProcedureService.updateById(entity);
        return Result.success();
    }

    /**
     * 新增工艺工序
     *
     * @param
     * @return
     */
    @Operation(summary = "新增工艺工序", description = "新增工艺工序")
    @PostMapping("/insert")
    public Result insertCraftProcedure(@RequestBody @Validated({CraftProcedureInsertEntity.Insert.class})  CraftProcedureInsertEntity dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        CraftProcedureEntity entity = JSONObject.parseObject(JSON.toJSONString(dto), CraftProcedureEntity.class);
        String username = getUsername();
        entity.setCreateBy(username);
        entity.setUpdateBy(username);
        entity.setCreateTime(new Date());
        entity.setUpdateTime(entity.getCreateTime());
        craftProcedureService.saveEntity(entity, true);
        return Result.success();
    }

    /**
     * 查询工艺工序用料
     */
    @Operation(summary = "查询工艺工序用料", description = "查询工艺工序用料")
    @Parameters({
            @Parameter(name = "craftId", required = true, description = "工艺id"),
            @Parameter(name = "procedureId", required = true, description = "工序id"),
            @Parameter(name = "current", description = "当前页，默认1"),
            @Parameter(name = "size", description = "每页显示条数，默认100")
    })
    @GetMapping("/materials")
    public Result<PageResult<ProcedureMaterialUsedEntity>> saveCraftProcedureMaterial(@RequestParam(value = "craftId") Integer craftId,
                                                                                      @RequestParam(value = "procedureId") Integer procedureId,
                                                                                      @RequestParam(value = "current", defaultValue = "1") Integer current,
                                                                                      @RequestParam(value = "size", defaultValue = "100") Integer size) {
        Page<ProcedureMaterialUsedEntity> page = procedureMaterialUsedService.lambdaQuery()
                .eq(ProcedureMaterialUsedEntity::getCraftId, craftId)
                .eq(ProcedureMaterialUsedEntity::getProcedureId, procedureId)
                .page(new Page<>(current, size));
        return Result.success(page);
    }

    /**
     * 新增工艺工序用料
     */
    @Operation(summary = "新增工艺工序用料", description = "新增工艺工序用料")
    @PostMapping("/materials/insert")
    public Result<ProcedureMaterialUsedEntity> saveCraftProcedureMaterial(@RequestBody ProcedureMaterialDTO dto) {
        ProcedureMaterialUsedEntity entity = JSONObject.parseObject(JSON.toJSONString(dto), ProcedureMaterialUsedEntity.class);
        procedureMaterialUsedService.save(entity);
        return Result.success(entity);
    }

    /**
     * 删除工艺工序用料
     */
    @Operation(summary = "删除工艺工序用料", description = "删除工艺工序用料")
    @Parameter(name = "id", description = "工艺工序物料id", required = true)
    @DeleteMapping("/materials/delete/{id}")
    public Result deleteCraftProcedureMaterial(@PathVariable(value = "id") Integer id) {
        procedureMaterialUsedService.removeById(id);
        return Result.success();
    }

    /**
     * 修改工艺工序控制配置
     */
    @Operation(summary = "修改工艺工序控制配置", description = "修改工艺工序控制配置")
    @PutMapping("/procedure/controller/config/edit")
    public ResponseData getControllerConfig(@RequestBody ProcedureControllerConfigEntity procedureControllerConfigEntity) {
        Assert.notNull(procedureControllerConfigEntity.getCraftProcedureId(), "未指定具体工序");
        procedureControllerConfigEntity.setUpdateTime(new Date());
        procedureControllerConfigService.edit(procedureControllerConfigEntity);
        return success();
    }


    /**
     * 获取工艺参数配置列表
     *
     * @param craftProcedureId 工艺工序id
     * @param craftId          工艺id
     * @return
     */
    @Operation(summary = "获取工艺参数配置列表", description = "获取工艺参数配置列表")
    @GetMapping("/process/parameter/config/list")
    public ResponseData getParameterConfigList(@RequestParam(value = "craftProcedureId") Integer craftProcedureId,
                                      @RequestParam(value = "craftId") Integer craftId) {
        List<ProcessParameterConfigEntity> configList = processParameterConfigService.getConfigList(craftProcedureId, craftId);
        return success(configList);
    }

    /**
     * 获取工序工时配置列表
     *
     * @param craftProcedureId 工艺工序id
     * @param craftId          工艺id
     * @return
     */
    @Operation(summary = "获取工序工时配置列表", description = "获取工序工时配置列表")
    @GetMapping("/process/relation/work/hours")
    public ResponseData getRelationWorkHours(@RequestParam(value = "craftProcedureId") Integer craftProcedureId,
                                               @RequestParam(value = "craftId") Integer craftId) {
        List<ProcedureRelationWorkHoursEntity> configList = procedureRelationWorkHoursService.getRelationWorkHours(craftProcedureId, craftId);
        return success(configList);
    }

    /**
     * 获取工序信息
     *
     * @param craftProcedureId 工艺工序id
     * @return
     */
    @Parameters({
            @Parameter(name = "craftProcedureId", description = "工艺工序id")
    })
    @Operation(summary = "获取工序信息", description = "获取工序信息")
    @GetMapping("/get/procedure")
    public Result<ProcedureEntity> getProcedure(@RequestParam(value = "craftProcedureId") Integer craftProcedureId) {
        return Result.success(craftProcedureService.getProcedure(craftProcedureId));
    }

    /**
     * 更新工艺工序附件
     *
     * @param
     * @return
     */
    @Operation(summary = "更新工艺工序附件")
    @PutMapping("/file/update")
    public Result updateCraftProcedureFile(@RequestBody CraftProcedureFileUpdateDTO dto) {
        craftProcedureService.updateCraftProcedureFile(dto);
        return Result.success();
    }

}
