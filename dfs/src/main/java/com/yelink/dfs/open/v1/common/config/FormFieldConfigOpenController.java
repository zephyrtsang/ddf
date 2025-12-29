package com.yelink.dfs.open.v1.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.common.dto.BatchAddMaterialFieldDTO;
import com.yelink.dfs.open.v1.common.dto.FormFieldInsertDTO;
import com.yelink.dfs.open.v1.common.dto.FormFieldUpdateDTO;
import com.yelink.dfs.open.v1.common.dto.FromMenuInsertDTO;
import com.yelink.dfs.open.v1.common.dto.FromMenuUpdateDTO;
import com.yelink.dfs.service.common.config.FormConfigService;
import com.yelink.dfs.service.common.config.FormFieldConfigService;
import com.yelink.dfs.service.common.config.FormFieldModuleConfigService;
import com.yelink.dfs.service.common.config.FormFieldRuleConfigService;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.dto.common.config.FullRouteCodeDTO;
import com.yelink.dfscommon.entity.dfs.FormConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.FormFieldRuleConfigEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@Tag(name = "配置中心/V1/表单配置接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/form/field/config")
public class FormFieldConfigOpenController extends BaseController {

    private final FormFieldRuleConfigService formFieldRuleConfigService;
    private final FormFieldConfigService formFieldConfigService;
    private final FormConfigService formConfigService;
    private final FormFieldModuleConfigService formFieldModuleConfigService;

    /**
     * 获取单据拓展字段的中文名
     *
     * @return
     */
    @Operation(summary = "获取单据拓展字段的中文名", description = "获取单据拓展字段的中文名")
    @PostMapping("/get/extend/field/name")
    public Result<Map<String, String>> getExtendFieldNameMap(@RequestBody FullPathCodeDTO dto) {
        return Result.success(formFieldRuleConfigService.getExtendFieldNameMap(dto.getFullPathCode(), dto.getModuleCode()));
    }

    /**
     * 查询表单字段规则详情
     *
     * @return
     */
    @Operation(summary = "查询表单字段规则详情", description = "查询表单字段规则详情")
    @PostMapping("/rule/detail")
    public Result<List<FormFieldRuleConfigEntity>> detailRuleByFullPathCode(@RequestBody FullRouteCodeDTO dto) {
        dto.setUserName(getUsername());
        return Result.success(formFieldRuleConfigService.detailRuleByFullPathCode(dto));
    }

    /**
     * 新增表单配置菜单
     *
     * @param
     * @return
     */
    @Operation(summary = "新增表单配置菜单", description = """
            新增表单配置菜单, 全路径参考示例：
            销售订单       全路径：saleOrder                   父路径：
            销售订单列表    全路径：saleOrder.list               父路径：saleOrder
            按单展示       全路径：saleOrder.list.order        父路径：saleOrder.list
            按物料展示      全路径：saleOrder.list.material     父路径：saleOrder.list
            销售订单(状态)   全路径：saleOrder.edit              父路径：saleOrder
            创建态         全路径：saleOrder.editByCreate     父路径：saleOrder.edit
            ..态         全路径：saleOrder...               父路径：saleOrder.edit
            销售订单详情    全路径：saleOrder.detail         父路径：saleOrder
            """
            )
    @PostMapping("/menu/add")
    public Result<Void> addMenu(@RequestBody List<FromMenuInsertDTO> insertDTOs) {
        formConfigService.addMenu(insertDTOs);
        return Result.success();
    }

    /**
     * 修改表单配置菜单
     *
     * @param
     * @return
     */
    @Operation(summary = "修改表单配置菜单", description = """
            修改表单配置菜单, 全路径参考示例：
            销售订单       全路径：saleOrder                   父路径：
            销售订单列表    全路径：saleOrder.list               父路径：saleOrder
            按单展示       全路径：saleOrder.list.order        父路径：saleOrder.list
            按物料展示      全路径：saleOrder.list.material     父路径：saleOrder.list
            销售订单(状态)   全路径：saleOrder.edit              父路径：saleOrder
            创建态         全路径：saleOrder.editByCreate     父路径：saleOrder.edit
            ..态         全路径：saleOrder...               父路径：saleOrder.edit
            销售订单详情    全路径：saleOrder.detail         父路径：saleOrder
            """
            )
    @PostMapping("/menu/edit")
    public Result<Void> editMenu(@RequestBody List<FromMenuUpdateDTO> editDTOs) {
        formConfigService.editMenu(editDTOs);
        return Result.success();
    }

    /**
     * 查询表单菜单
     *
     * @param type 查询字段规则配置树（app-小程序  web-后台）
     * @return List<FormConfigEntity> 表单菜单树结构
     */
    @Operation(summary = "查询表单菜单", description = "查询表单菜单,参数type可传入app对应小程序,传入web对应后台")
    @GetMapping("/menu/tree")
    public Result<List<FormConfigEntity>> getMenuTree(@RequestParam(value = "type") String type) {
        List<FormConfigEntity> options = formConfigService.getTreeByFullPathCode(type, false);
        return Result.success(options);
    }

    /**
     * 新增表单配置字段
     *
     * @param
     * @return
     */
    @Operation(summary = "新增表单配置字段", description = "新增表单配置字段")
    @PostMapping("/field/add")
    public Result<Void> addField(@RequestBody List<FormFieldInsertDTO> insertDTOs) {
        formFieldConfigService.addField(insertDTOs);
        return Result.success();
    }

    /**
     * 修改表单配置字段
     *
     * @param
     * @return
     */
    @Operation(summary = "修改表单配置字段", description = "修改表单配置字段")
    @PostMapping("/field/update")
    public Result<Void> updateField(@RequestBody List<FormFieldUpdateDTO> updateDTOS) {
        formFieldConfigService.updateField(updateDTOS);
        return Result.success();
    }

    /**
     * 新增-更新表单模块配置
     *
     * @param
     * @return
     */
    @Operation(summary = "新增-更新表单模块配置", description = "新增-更新表单模块配置")
    @PostMapping("/field/module/upsert")
    public Result<Void> upsert(@RequestBody List<FormFieldModuleConfigEntity> list) {
        formFieldModuleConfigService.upsert(list);
        return Result.success();
    }

}
