package com.yelink.dfs.open.v1.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.user.DepartmentEntity;
import com.yelink.dfs.entity.user.DepartmentUserEntity;
import com.yelink.dfs.open.v1.user.dto.DepartmentDeleteDTO;
import com.yelink.dfs.open.v1.user.dto.DepartmentInsertDTO;
import com.yelink.dfs.open.v1.user.dto.DepartmentSelectDTO;
import com.yelink.dfs.open.v1.user.dto.DepartmentUpdateDTO;
import com.yelink.dfs.open.v1.user.dto.DepartmentUpdateInsertDTO;
import com.yelink.dfs.service.user.DepartmentService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author zhuang
 * @description 部门表
 * @Date 2021/5/7
 */

@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "工作中心/V1/组织机构接口")
@RequestMapping("/v1/open/department")
public class DepartmentOpenController extends BaseController {

    private DepartmentService departmentService;

    /**
     * 查询部门树
     *
     * @return List<DepartmentEntity>
     */
    @Operation(summary = "查询部门树列表")
    @GetMapping("/tree")
    public Result<List<DepartmentEntity>> getDepartmentTree() {
        List<DepartmentEntity> list = departmentService.getDepartmentTree();
        return Result.success(list);
    }

    @Operation(summary = "查询某一部门树列表")
    @Parameters({
            @Parameter(name = "id", description = "部门id", required = true),
    })
    @GetMapping("/treeById")
    public Result<List<DepartmentEntity>> getDepartmentTreeById(@RequestParam Integer id) {
        List<DepartmentEntity> list = departmentService.getDepartmentTreeById(id);
        return Result.success(list);
    }


    /**
     * 新增部门
     *
     * @param departmentInsertDTO 部门
     * @return OrderEntity
     */
    @Operation(summary = "新增部门", description = "返回状态码说明: \n" +
            "3104: 同级下的部门名称重复")
    @PostMapping("/insert")
    public Result addDepartment(@RequestBody @Validated DepartmentInsertDTO departmentInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        departmentInsertDTO.setCreateTime(new Date());
        departmentInsertDTO.setUpdateTime(new Date());
        DepartmentEntity entity = departmentService.saveEntity(JacksonUtil.convertObject(departmentInsertDTO, DepartmentEntity.class));
        return Result.success(entity);
    }

    /**
     * 删除部门
     *
     * @param id 部门id
     */
    @Operation(summary = "删除部门")
    @Parameters({
            @Parameter(name = "id", description = "部门id", required = true),
            @Parameter(name = "deleteChildren", description = "是否删除子部门")
    })
    @DeleteMapping("/delete/{id}")
    public Result deleteDepartment(@PathVariable(value = "id") Integer id,
                                   @RequestParam(value = "deleteChildren", required = false) Boolean deleteChildren) {
        deleteChildren = deleteChildren != null && deleteChildren;
        DepartmentEntity departmentEntity = departmentService.getById(id);
        departmentService.removeEntityById(id, deleteChildren);
        return Result.success(departmentEntity);
    }

    /**
     * 通过编码/名称删除部门
     *
     * @param dto
     */
    @Operation(summary = "通过编码/名称删除部门")
    @DeleteMapping("/delete")
    public Result deleteDepartment(@RequestBody DepartmentDeleteDTO dto) {
        DepartmentEntity departmentEntity;
        if (StringUtils.isNotBlank(dto.getDepartmentCode())) {
            departmentEntity = departmentService.lambdaQuery().eq(DepartmentEntity::getDepartmentCode, dto.getDepartmentCode()).one();
        } else if (StringUtils.isNotBlank(dto.getDepartmentName())) {
            departmentEntity = departmentService.lambdaQuery().eq(DepartmentEntity::getDepartmentName, dto.getDepartmentName()).one();
        } else {
            return Result.fail();
        }
        if (departmentEntity == null) {
            return Result.success();
        }
        departmentService.removeEntityById(departmentEntity.getDepartmentId(), dto.getDeleteChildren() != null && dto.getDeleteChildren());
        return Result.success(departmentEntity);
    }

    /**
     * 更新部门
     *
     * @param dto 部门dto
     * @return DepartmentEntity
     */
    @Operation(summary = "更新部门", description = "返回状态码说明: \n" +
            "3208: 部门添加失败")
    @PutMapping("/update")
    public Result updateDepartment(@RequestBody @Validated DepartmentUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        DepartmentEntity entity = departmentService.updateDepartment(JacksonUtil.convertObject(dto, DepartmentEntity.class), dto.getUpdateBy());
        return Result.success(entity);
    }

    /**
     * 新增-更新部门
     *
     * @param dto 部门象
     * @return
     */
    @Operation(summary = "新增-更新部门", description = "唯一标识:部门编码，不存在新增，存在则更新")
    @PostMapping("/upsert")
    public Result upsert(@RequestBody @Validated DepartmentUpdateInsertDTO dto) {
        dto.setCreateBy(StringUtils.isBlank(dto.getCreateBy()) ? getUsername() : dto.getCreateBy());
        dto.setUpdateBy(StringUtils.isBlank(dto.getUpdateBy()) ? getUsername() : dto.getUpdateBy());
        departmentService.upsert(dto);
        return Result.success();
    }

    /**
     * 通过id查询部门详情
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过ID查询部门详情")
    @Parameter(name = "id", description = "部门id", required = true)
    @GetMapping("/detail/{id}")
    public Result<DepartmentEntity> detail(@PathVariable(value = "id") Integer id) {
        DepartmentEntity departmentEntity = departmentService.getById(id);
        return Result.success(departmentEntity);
    }

    /**
     * 通过部门名称查询部门列表
     *
     * @param name
     * @return
     */
    @Operation(summary = "通过部门名称查询部门列表")
    @Parameter(name = "name", description = "部门名称", required = true)
    @GetMapping("list/by/name")
    public Result<List<DepartmentEntity>> listByName(@RequestParam(value = "name") String name) {
        List<DepartmentEntity> departmentEntities = departmentService.lambdaQuery().eq(DepartmentEntity::getDepartmentName, name).list();
        return Result.success(departmentEntities);
    }

    /**
     * 查询属于该部门的成员
     *
     * @param departmentId 部门id
     * @return 用户列表
     */
    @Operation(summary = "通过ID查询部门成员")
    @Parameter(name = "departmentId", description = "部门id", required = true)
    @GetMapping("/members/{departmentId}")
    public Result<List<DepartmentUserEntity>> selectMemberByDepartmentId(@PathVariable(value = "departmentId") Integer departmentId) {
        List<DepartmentUserEntity> departmentUserEntities = departmentService.selectMemberByDepartmentId(departmentId);
        return Result.success(departmentUserEntities);
    }

    /**
     * 通过条件查询部门列表
     *
     * @param departmentSelectDTO
     * @return
     */
    @Operation(summary = "通过条件查询部门列表")
    @PostMapping("/list")
    public Result<PageResult<DepartmentEntity>> list(@RequestBody DepartmentSelectDTO departmentSelectDTO) {
        Page<DepartmentEntity> departmentEntity = departmentService.getList(departmentSelectDTO);
        return Result.success(departmentEntity);
    }

}
