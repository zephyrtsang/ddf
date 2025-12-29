package com.yelink.dfs.open.v2.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.user.SysUserColumnRecordEntity;
import com.yelink.dfs.open.v1.common.dto.BatchAddMaterialFieldDTO;
import com.yelink.dfs.open.v2.common.config.dto.ColumnConfDTO;
import com.yelink.dfs.open.v2.common.config.dto.ColumnConfSelectDTO;
import com.yelink.dfs.open.v2.common.config.dto.ExtendFieldRelationUpsertDTO;
import com.yelink.dfs.open.v2.common.config.dto.FormQueryDTO;
import com.yelink.dfs.open.v2.common.config.vo.FormFieldRuleConfigVO;
import com.yelink.dfs.service.common.config.FormConfigService;
import com.yelink.dfs.service.common.config.FormFieldConfigService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfs.service.user.SysUserColumnRecordService;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/fields")
@Tag(name = "配置中心/V2/字段配置接口")
public class FieldConfigOpenV2Controller extends BaseController {

    private FormFieldRuleConfigService formFieldRuleConfigService;
    private SysUserColumnRecordService sysUserColumnRecordService;
    private FormFieldConfigService formFieldConfigService;

    /**
     * 查询字段规则配置列表
     *
     * @return
     */
    @Operation(summary = "查询字段规则配置列表")
    @PostMapping("/rule/list")
    public Result<PageResult<FormFieldRuleConfigVO>> getMaterialExtendList(@RequestBody FormQueryDTO dto) {
        return Result.success(formFieldRuleConfigService.getList(dto));
    }

    /**
     * 查询字段配置规则详情
     *
     * @return
     */
    @Operation(summary = "查询字段配置规则详情", description = "查询字段配置规则详情")
    @PostMapping("/rule/detail")
    public Result<List<FormFieldRuleConfigVO>> detailRuleByFullPathCode(@RequestBody FullRouteCodeDTO dto) {
        dto.setUserName(getUsername());
        List<FormFieldRuleConfigEntity> ruleConfigEntities = formFieldRuleConfigService.detailRuleByFullPathCode(dto);
        return Result.success(ruleConfigEntities, FormFieldRuleConfigVO.class);
    }

    /**
     * 注册扩展字段关联配置
     *
     * <p>该接口用于upsert扩展字段关联配置，包括：</p>
     * <ul>
     *   <li>全局表单允许配置字段 - 定义哪些字段可以在全局表单中配置</li>
     *   <li>表单上下游关系配置 - 定义表单之间的上下游关联关系</li>
     * </ul>
     * <p>upsert逻辑：数据相同则不更新，数据不同则更新，不存在则新增</p>
     *
     * @param dto 扩展字段关联配置数据
     * @return 操作结果
     */
    @Operation(summary = """
            注册扩展字段关联配置
            用于upsert扩展字段关联配置，包括全局表单允许配置字段和表单上下游关系配置。
            upsert逻辑：数据相同则不更新，数据不同则更新，不存在则新增。""")
    @PostMapping("/extend/relation/conf")
    public Result<Void> upsertExtendRelationConf(@Valid @RequestBody ExtendFieldRelationUpsertDTO dto) {
        formFieldRuleConfigService.upsertExtendRelationConf(dto);
        return Result.success();
    }

    /**
     * 批量添加物料基础字段和物料扩展字段
     *
     * @param dto 批量添加物料基础字段和物料扩展字段DTO
     * @return Result<Void>
     */
    @Operation(summary = "批量添加物料基础字段和物料扩展字段", description = """
            一键式注册物料的基础信息字段和物料扩展字段。

            该接口会根据传入的route参数，自动查询该路由下所有的子节点，
            并为每个路径批量添加物料基础字段和物料扩展字段：
            
            可重复执行，执行会将物料基础字段和物料扩展字段重置

            """)
    @PostMapping("/field/batch_add_material")
    public Result<Void> batchAddMaterialBaseField(@RequestBody BatchAddMaterialFieldDTO dto) {
        formFieldConfigService.batchAddMaterialBaseField(dto.getRoute());
        return Result.success();
    }

    /**
     * 获取列配置
     *
     * @param
     * @return
     */
    @Operation(summary = "获取列配置", description = "获取列配置")
    @PostMapping("/column/conf")
    public Result<SysUserColumnRecordEntity> getColumnConf(@RequestBody ColumnConfSelectDTO selectDTO) {
        return Result.success(sysUserColumnRecordService.getColumnConf(selectDTO));
    }

    /**
     * 保存列配置
     *
     * @param
     * @return
     */
    @Operation(summary = "保存列配置", description = "保存列配置")
    @PostMapping("/upsert/column/conf")
    public Result<Void> saveOrUpdateColumnConf(@RequestBody ColumnConfDTO dto) {
        sysUserColumnRecordService.saveOrUpdateColumnConf(dto);
        return Result.success();
    }


}
