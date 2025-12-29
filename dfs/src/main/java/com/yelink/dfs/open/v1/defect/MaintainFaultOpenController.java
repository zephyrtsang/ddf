package com.yelink.dfs.open.v1.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.defect.MaintainFaultTypeDefineEntity;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainFaultTypeDefineDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainFaultTypeDefineDetailDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainFaultTypeDefineInsertDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainFaultTypeDefineSelectDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainFaultTypeDefineUpdateDTO;
import com.yelink.dfs.service.defect.MaintainFaultTypeDefineService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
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
import java.util.Objects;


/**
 * @author shiqidi
 */
@Tag(name = "工作中心/V1/故障类型定义接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/fault")
public class MaintainFaultOpenController extends BaseController {

    private final MaintainFaultTypeDefineService maintainFaultTypeDefineService;


    @Operation(summary = "分页查询故障列表")
    @PostMapping("/define/page")
    public Result<PageResult<MaintainFaultTypeDefineDTO>> list(@RequestBody MaintainFaultTypeDefineSelectDTO dto) {
        Page<MaintainFaultTypeDefineEntity> page = maintainFaultTypeDefineService.getList(dto.getSize(), dto.getCurrent(), dto.getName());
        return Result.covertPageSuccess(page, MaintainFaultTypeDefineDTO::convertToDto);
    }


    @Operation(summary = "查询故障类型列表(维修方案新增时)")
    @GetMapping("/define/list")
    public Result<List<TypeEnumDTO>> getList(){
        return Result.success(maintainFaultTypeDefineService.listFaultTypes());
    }


    @Parameters({
            @Parameter(name = "id", description = "故障定义id"),
    })
    @Operation(summary = "查询故障定义分类明细")
    @GetMapping("/define/detail")
    public Result<MaintainFaultTypeDefineDTO> get(@RequestParam(value = "id") Integer id) {
        MaintainFaultTypeDefineEntity entity = maintainFaultTypeDefineService.getById(id);
        return Result.success(MaintainFaultTypeDefineDTO.convertToDto(entity));
    }

    @Operation(summary = "查询故障定义分类明细")
    @PostMapping("/define/detail")
    public Result<MaintainFaultTypeDefineDTO> get(@RequestBody MaintainFaultTypeDefineDetailDTO param) {
        MaintainFaultTypeDefineEntity defineEntity = maintainFaultTypeDefineService.lambdaQuery().eq(MaintainFaultTypeDefineEntity::getMaintainFaultCode, param.getMaintainFaultCode()).one();
        if (Objects.isNull(defineEntity)) {
            return Result.success();
        }
        MaintainFaultTypeDefineEntity entity = maintainFaultTypeDefineService.getById(defineEntity.getId());
        return Result.success(MaintainFaultTypeDefineDTO.convertToDto(entity));
    }


    @Operation(summary = "新增故障定义分类")
    @PostMapping("/define/add")
    public Result<?> add(@RequestBody @Validated MaintainFaultTypeDefineInsertDTO dto) {
        MaintainFaultTypeDefineEntity entity = MaintainFaultTypeDefineInsertDTO.convertToEntity(dto);
        entity.setCreateTime(new Date());
        Boolean result = maintainFaultTypeDefineService.add(entity);
        return result? Result.success() : Result.fail();
    }


    @Operation(summary = "更新故障定义分类")
    @PutMapping("/define/update")
    public Result<?> edit(@RequestBody @Validated MaintainFaultTypeDefineUpdateDTO dto) {
        MaintainFaultTypeDefineEntity entity = MaintainFaultTypeDefineUpdateDTO.convertToEntity(dto);
        entity.setUpdateTime(new Date());
        Boolean result = maintainFaultTypeDefineService.edit(entity);
        return result? Result.success() : Result.fail();
    }


    @Parameters({
            @Parameter(name = "id", description = "故障定义id")
    })
    @Operation(summary = "删除故障定义分类")
    @DeleteMapping("/define/delete/{id}")
    public Result<?> delete(@PathVariable(value = "id") Integer id) {
        maintainFaultTypeDefineService.delete(id);
        return Result.success();
    }

}
