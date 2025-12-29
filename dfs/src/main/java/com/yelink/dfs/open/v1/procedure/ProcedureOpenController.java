package com.yelink.dfs.open.v1.procedure;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.dto.ProcedureSelectDTO;
import com.yelink.dfs.open.v1.procedure.dto.ProcedureAddDTO;
import com.yelink.dfs.open.v1.procedure.dto.ProcedureDetailDTO;
import com.yelink.dfs.open.v1.procedure.dto.ProcedureEditDTO;
import com.yelink.dfs.service.product.ProcedureService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Objects;

/**
 * @author shenzm
 * @description 工序对外接口
 * @Date 2022/10/9
 */
@Tag(name = "工艺中心/V1/工序接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/procedures")
public class ProcedureOpenController extends BaseController {

    private ProcedureService procedureService;

    /**
     * 分页、模糊查询工序列表
     */
    @Operation(summary = "分页、模糊查询工序列表", description = "分页、模糊查询工序列表")
    @PostMapping("/list")
    public Result<PageResult<ProcedureEntity>> list(@RequestBody ProcedureSelectDTO selectDTO) {
        Page<ProcedureEntity> list = procedureService.list(selectDTO);
        return Result.success(list);
    }

    /**
     * 通过Id查询工序信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过Id查询工序信息", description = "通过Id查询工序信息")
    @Parameter(name = "id", description = "工序id", required = true)
    @GetMapping("/select/{id}")
    public Result<ProcedureEntity> selectById(@PathVariable Integer id) {
        ProcedureEntity entity = procedureService.getEntityById(id);
        if (Objects.isNull(entity)) {
            return Result.success();
        }
        return Result.success(entity);
    }

    /**
     * 通过编码查询工序信息
     *
     * @return
     */
    @Operation(summary = "通过编码查询工序信息", description = "通过编码查询工序信息")
    @PostMapping("/detail")
    public Result<ProcedureEntity> selectById(@RequestBody ProcedureDetailDTO detailDTO) {
        ProcedureEntity procedureEntity = procedureService.lambdaQuery().eq(ProcedureEntity::getProcedureCode, detailDTO.getProcedureCode()).one();
        if (Objects.isNull(procedureEntity)) {
            return Result.success();
        }
        return Result.success(procedureService.getEntityById(procedureEntity.getProcedureId()));
    }

    /**
     * 添加工序信息
     *
     * @param
     * @return
     */
    @Operation(summary = "添加工序信息", description = "添加工序信息")
    @PostMapping("/insert")
    // @OperLog(module = "产品定义", type = OperationType.ADD, desc = "新增了编码为#{procedureCode}的工序")
    @OpLog(module = "产品定义",
            opType = OperationType.ADD,
            objectType = "工序定义",
            detail = "新增了编码为#{procedureCode}的工序定义",
            serviceClass = ProcedureService.class
    )
    public Result add(@RequestBody @Valid ProcedureAddDTO procedureAddDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ProcedureEntity procedure = JacksonUtil.convertObject(procedureAddDTO, ProcedureEntity.class);
        procedure.setCreateTime(new Date());
        procedureService.saveEntity(procedure);
        return Result.success(procedure.getProcedureId());
    }

    /**
     * 添加生效工序信息
     *
     * @param
     * @return
     */
    @Operation(summary = "添加生效工序信息", description = "添加生效工序信息")
    @PostMapping("/insert/released")
    // @OperLog(module = "产品定义", type = OperationType.ADD, desc = "新增了编码为#{procedureCode}的工序")
    @OpLog(module = "产品定义",
            opType = OperationType.ADD,
            objectType = "工序定义",
            detail = "新增了编码为#{procedureCode}的工序定义",
            serviceClass = ProcedureService.class
    )
    public Result addReleasedEntity(@RequestBody @Valid ProcedureAddDTO procedureAddDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ProcedureEntity procedure = JacksonUtil.convertObject(procedureAddDTO, ProcedureEntity.class);
        procedure.setCreateTime(new Date());
        procedure.setUpdateTime(new Date());
        procedureService.saveReleasedEntity(procedure);
        return Result.success(procedure.getProcedureId());
    }

    /**
     * 修改工序信息
     *
     * @param procedureEditDTO
     * @return
     */
    @Operation(summary = "修改工序信息", description = "修改工序信息")
    @PutMapping("/update")
    // @OperLog(module = "产品定义", type = OperationType.UPDATE, desc = "修改了编码为#{procedureCode}的工序")
    @OpLog(module = "产品定义",
            opType = OperationType.UPDATE,
            objectType = "工序定义",
            detail = "修改了编码为#{procedureCode}的工序定义",
            serviceClass = ProcedureService.class,
            idField = "#procedureEditDTO.procedureId"
    )
    public Result update(@RequestBody @Valid ProcedureEditDTO procedureEditDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ProcedureEntity procedure = JacksonUtil.convertObject(procedureEditDTO, ProcedureEntity.class);
        procedure.setUpdateTime(new Date());
        boolean update = procedureService.updateEntityById(procedure);
        if (update) {
            return Result.success();
        }
        return Result.fail(RespCodeEnum.PROCEDURE_FAIL2UP);
    }

    /**
     * 通过Id删除工序信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过Id删除工序信息", description = "通过Id删除工序信息")
    @Parameter(name = "id", description = "工序id", required = true)
    @DeleteMapping("/delete/{id}")
//    @OperLog(module = "产品定义", type = OperationType.DELETE, desc = "删除了id为#{id}的工序")
    @OpLog(module = "产品定义",
            opType = OperationType.DELETE,
            objectType = "工序定义",
            detail = "删除了编码为#{procedureCode}的工序定义",
            serviceClass = ProcedureService.class,
            idField = "#id"
    )
    public Result delete(@PathVariable Integer id) {
        procedureService.removeEntityById(id);
        return Result.success();
    }
}
