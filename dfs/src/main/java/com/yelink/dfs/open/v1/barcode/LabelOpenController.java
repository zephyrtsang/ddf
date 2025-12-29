package com.yelink.dfs.open.v1.barcode;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.code.dto.BarCodeSelectDTO;
import com.yelink.dfs.entity.order.dto.WorkOrderSelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialsSelectDTO;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelDetailDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelInfoDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelInfoPlaceholderDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeByAppDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeDTO;
import com.yelink.dfs.open.v1.barcode.dto.ProductFlowCodePrintDTO;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.barcode.LabelInfoConfigService;
import com.yelink.dfs.service.barcode.LabelModuleConfigService;
import com.yelink.dfs.service.barcode.LabelService;
import com.yelink.dfs.service.barcode.LabelTypeConfigService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.dto.dfs.RuleInfoDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoAddDTO;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeInfoRelateConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @author zhuangwq
 * @description 标签规则对外接口
 * @Date 2022/12/2
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/bar/code/rules")
@Tag(name = "配置中心/V1/标签规则接口")
public class LabelOpenController extends BaseController {

    private LabelService labelService;
    private BarCodeService barCodeService;
    private ProductFlowCodeService productFlowCodeService;
    private WorkOrderService workOrderService;
    private MaterialService materialService;
    private LabelTypeConfigService labelTypeConfigService;
    private LabelInfoConfigService labelInfoConfigService;
    private LabelModuleConfigService labelModuleConfigService;

    /**
     * 新增标签打印类型
     *
     * @param
     * @return
     */
    @Operation(summary = "新增标签打印类型", description = "返回状态码说明：\n" +
            "10604：标签类型或者名称重复")
    @PostMapping("/add/label/type")
    public Result addLabelType(@RequestBody LabelTypeConfigEntity entity) {
        labelService.addLabelType(entity);
        return Result.success();
    }

    /**
     * 更新标签打印类型
     *
     * @param
     * @return
     */
    @Operation(summary = "更新标签打印类型", description = "返回状态码说明：\n" +
            "10604：标签类型或者名称重复")
    @PutMapping("/update/label/type")
    public Result updateLabelType(@RequestBody LabelTypeConfigEntity entity) {
        labelService.updateLabelType(entity);
        return Result.success();
    }

    /**
     * 删除标签打印类型
     *
     * @param
     * @return
     */
    @Operation(summary = "删除标签打印类型")
    @DeleteMapping("/remove/label/type")
    public Result removeLabelType(@RequestBody LabelTypeDTO labelTypeDTO) {
        labelService.removeLabelType(labelTypeDTO.getTypeCode());
        return Result.success();
    }

    /**
     * 查询标签打印类型列表
     *
     * @param
     * @return
     */
    @Operation(summary = "查询标签打印类型列表")
    @GetMapping("/label/type/list")
    public Result<List<LabelTypeConfigEntity>> getLabelTypeList() {
        return Result.success(labelTypeConfigService.list());
    }

    /**
     * 新增标签打印的组成信息
     *
     * @param
     * @return
     */
    @Operation(summary = "新增标签打印的组成信息", description = "替换符只能为${}, 例如生产工单号的替换符为${workOrderNumber}\n" +
            "返回状态码说明：\n" +
            "10605：标签组成信息、名称或者替换符重复")
    @PostMapping("/add/label/info")
    public Result addLabelInfo(@RequestBody LabelInfoConfigEntity entity) {
        labelService.addLabelInfo(entity);
        return Result.success();
    }

    /**
     * 更新标签打印的组成信息
     *
     * @param
     * @return
     */
    @Operation(summary = "更新标签打印的组成信息", description = "替换符只能为${}, 例如生产工单号的替换符为${workOrderNumber}\n" +
            "返回状态码说明：\n" +
            "10605：标签组成信息、名称或者替换符重复")
    @PutMapping("/update/label/info")
    public Result updateLabelInfo(@RequestBody LabelInfoConfigEntity entity) {
        labelService.updateLabelInfo(entity);
        return Result.success();
    }

    /**
     * 删除标签打印的组成信息
     *
     * @param
     * @return
     */
    @Operation(summary = "删除标签打印的组成信息")
    @DeleteMapping("/remove/label/info")
    public Result removeLabelInfo(@RequestBody LabelInfoDTO labelInfoDTO) {
        labelService.removeLabelInfo(labelInfoDTO.getInfoCode());
        return Result.success();
    }

    /**
     * 查询全量的标签组成信息
     *
     * @param
     * @return
     */
    @Operation(summary = "查询全量的标签组成信息")
    @GetMapping("/label/info/all/list")
    public Result<List<LabelInfoConfigEntity>> getLabelInfoList() {
        return Result.success(labelInfoConfigService.list());
    }

    /**
     * 根据替代符查询标签组成信息
     *
     * @param
     * @return
     */
    @Operation(summary = "根据替代符查询标签组成信息")
    @PostMapping("/label/info/by/placeholder")
    public Result<LabelInfoConfigEntity> getLabelInfoByPlaceholder(@RequestBody LabelInfoPlaceholderDTO dto) {
        LabelInfoConfigEntity labelInfoConfigEntity = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getPlaceholder, dto.getPlaceholder()).one();
        return Result.success(labelInfoConfigEntity);
    }

    /**
     * 绑定标签类型和组成信息的关系
     *
     * @param
     * @return
     */
    @Operation(summary = "绑定标签类型和组成信息的关系", description = "返回状态码说明：\n" +
            "10605：标签组成信息、名称或者替换符重复\n" +
            "10608：不能删除系统组成信息")
    @PostMapping("/bind/label/type/info")
    public Result bindLabelTypeInfo(@RequestBody List<LabelTypeInfoRelateConfigEntity> list) {
        labelService.bindLabelTypeInfo(list);
        return Result.success();
    }

    /**
     * 新增标签组成信息并绑定标签类型和组成信息的关系
     *
     * @param
     * @return
     */
    @Operation(summary = "新增标签组成信息并绑定标签类型和组成信息的关系", description = "返回状态码说明：\n" +
            "10605：标签组成信息、名称或者替换符重复\n" +
            "10608：不能删除系统组成信息")
    @PostMapping("/and_bind/label/info")
    public Result addAndBindLabelInfo(@RequestBody LabelInfoAddDTO dto) {
        labelService.addAndBindLabelInfo(dto);
        return Result.success();
    }

    /**
     * 获取该标签类型下的组成信息
     *
     * @param
     * @return
     */
    @Operation(summary = "获取该标签类型下的组成信息")
    @GetMapping("/get/label/info/list")
    public Result getLabelInfoList(@RequestBody LabelTypeDTO labelTypeDTO) {
        return Result.success(labelService.getLabelCodeInfoList(labelTypeDTO.getTypeCode()));
    }

    /**
     * 获取物料拓展字段组成信息
     *
     * @return
     */
    @Operation(summary = "获取物料拓展字段组成信息")
    @GetMapping("/material/extend")
    public Result<List<RuleInfoDTO>> getMaterialConfigField() {
        return Result.success(labelService.getMaterialConfigField());
    }


    /**
     * 根据id查询标签规则详情
     *
     * @param ruleId
     * @return
     */
    @Operation(summary = "根据id查询标签规则详情")
    @Parameter(name = "ruleId", description = "标签规则ID", required = true)
    @GetMapping("/detail/{ruleId}")
    public Result<LabelEntity> getDetail(@PathVariable Integer ruleId) {
        return Result.success(labelService.getById(ruleId));
    }

    /**
     * 根据标签规则编号查询标签规则详情
     *
     * @param dto
     * @return
     */
    @Operation(summary = "根据标签规则编号查询标签规则详情")
    @PostMapping("/detail/code")
    public Result<LabelEntity> getDetailByCode(@RequestBody LabelDetailDTO dto) {
        LabelEntity labelEntity = labelService.lambdaQuery().eq(LabelEntity::getRuleCode, dto.getRuleCode()).one();
        if (Objects.isNull(labelEntity)) {
            return Result.success(LabelEntity.builder().build());
        }
        return Result.success(labelService.getById(labelEntity.getRuleId()));
    }

    /**
     * 根据标签类型查询标签规则列表实例
     *
     * @param codeType 标签类型
     * @return
     */
    @Operation(summary = "根据标签类型查询标签规则列表实例",
            description = "类型如下：\n" +
                    "生产批次号: finished\n" +
                    "生产流水码: productFlowCode\n" +
                    "生产成品码: finishedProductCode\n" +
                    "采购批次号: purchase\n" +
                    "采购单品码: purchaseSingleProductCode\n" +
                    "委外收货批次号: subcontractingReceiptBatch\n" +
                    "采购单品码: purchaseSingleProductCode\n" +
                    "委外收货批次号: subcontractingReceiptBatch\n" +
                    "生产工单号: workOrderNumber\n" +
                    "生产订单号: productOrderNumber\n" +
                    "物料标签: material")
    @Parameter(name = "codeType", description = "标签类型", required = true)
    @GetMapping("/detail/type/{codeType}")
    public Result<List<LabelEntity>> getDetail(@PathVariable String codeType) {
        List<LabelEntity> barCodeRuleEntities = labelService.lambdaQuery().eq(LabelEntity::getCodeType, codeType).list();
        return Result.success(barCodeRuleEntities);
    }

    /**
     * 批次打印
     *
     * @param barCodeSelectDTO 查询条件
     * @return
     */
    @Operation(summary = "批次打印", description = "当前仅支持：生产批次、订单批次、采购收料批次、委外收料批次。\n" +
            "返回状态码说明：\n" +
            "10601：没有找到对应的标签规则\n" +
            "10603: 打印数据丢失，请确保数据存在")
    @PostMapping("/batch/print_info")
    public Result<PrintDTO> getBatchPrintInfo(@RequestBody BarCodeSelectDTO barCodeSelectDTO) {
        log.info("{}调用了打印接口：{}", getUsername(), JacksonUtil.toJSONString(barCodeSelectDTO));
        return Result.success(barCodeService.print(barCodeSelectDTO));
    }

    /**
     * 获取生产流水码/生产成品码/采购单品码/订单流水码 的打印信息
     *
     * @param productFlowCodeDTO 查询条件
     * @return
     */
    @Operation(summary = "获取生产流水码/生产成品码/采购单品码/订单流水码 的打印信息", description = "返回状态码说明：\n" +
            "10601：没有找到对应的标签规则\n" +
            "10603: 打印数据丢失，请确保数据存在")
    @PostMapping("/flow/print_info")
    public Result<PrintDTO> getFlowCodePrintInfo(@RequestBody ProductFlowCodePrintDTO productFlowCodeDTO) {
        log.info("{}调用了打印接口：{}", getUsername(), JacksonUtil.toJSONString(productFlowCodeDTO));
        ProductFlowCodeSelectDTO productFlowCodeSelectDTO = JSON.parseObject(JSON.toJSONString(productFlowCodeDTO), ProductFlowCodeSelectDTO.class);
        return Result.success(productFlowCodeService.print(productFlowCodeSelectDTO));
    }

    /**
     * 获取生产工单打印信息
     *
     * @param selectDTO 查询条件
     * @return
     */
    @Operation(summary = "获取生产工单打印信息", description = "返回状态码说明：\n" +
            "10601：没有找到对应的标签规则\n" +
            "10603: 打印数据丢失，请确保数据存在")
    @PostMapping("/work_order/print_info")
    public Result<PrintDTO> getWorkOrderPrintInfo(@RequestBody WorkOrderSelectDTO selectDTO) {
        log.info("{}调用了打印接口：{}", getUsername(), JacksonUtil.toJSONString(selectDTO));
        return Result.success(workOrderService.print(selectDTO));
    }

    /**
     * 获取物料打印信息
     *
     * @param selectDTO 查询条件
     * @return
     */
    @Operation(summary = "获取物料打印信息", description = "返回状态码说明：\n" +
            "10601：没有找到对应的标签规则\n" +
            "10603: 打印数据丢失，请确保数据存在")
    @PostMapping("/material/print_info")
    public Result<PrintDTO> getWorkOrderPrintInfo(@RequestBody MaterialsSelectDTO selectDTO) {
        log.info("{}调用了打印接口：{}", getUsername(), JacksonUtil.toJSONString(selectDTO));
        return Result.success(materialService.print(selectDTO));
    }

    /**
     * 通过调用第三方api获取标签打印内容
     *
     * @param printDTO 系统转义后的打印内容
     * @return 调用第三方接口后的打印内容
     */
    @Operation(summary = "通过调用第三方api获取标签打印内容", description = "返回状态码说明：\n" +
            "10601：没有找到对应的标签规则\n" +
            "10603: 打印数据丢失，请确保数据存在")
    @PostMapping("/print/info")
    public Result<PrintDTO> getPrintDtoByOpenApi(@RequestBody PrintDTO printDTO) {
        return Result.success(labelService.getPrintDtoByOpenApi(printDTO));
    }

    /**
     * 新增标签打印APP的标签类型
     *
     * @param appDTO
     * @return
     */
    @Operation(summary = "新增标签打印APP的标签类型", description = "所属父类型编码可以为以下类型\n" +
            "单品打印\n" +
            "批次打印\n" +
            "单据标签打印\n" +
            "其他类型")
    @PostMapping("/add/app/type")
    public Result addAppLabelType(@RequestBody LabelTypeByAppDTO appDTO) {
        labelService.addAppLabelType(appDTO);
        return Result.success();
    }

    /**
     * 查询标签打印小程序的标签类型列表
     *
     * @param
     * @return
     */
    @GetMapping("/print_app/type")
    public Result<List<DictEntity>> getPrintAppType() {
        return Result.success(labelTypeConfigService.getPrintAppType());
    }

    /**
     * 查询标签类型配置详情
     *
     * @param typeCode
     * @return
     */
    @Parameters({
            @Parameter(name = "typeCode", description = "标签类型编号")
    })
    @Operation(summary = "查询标签类型配置详情")
    @GetMapping("/label/type/config/detail")
    public Result<LabelTypeConfigEntity> getLabelTypeConfigDetail(@RequestParam(value = "typeCode") String typeCode) {
        return Result.success(labelTypeConfigService.detail(typeCode));
    }

    /**
     * 新增或更新标签打印模块
     *
     * @param
     * @return
     */
    @Operation(summary = "新增或更新标签打印模块", description = "新增或更新标签打印模块")
    @PostMapping("/upsert/label/module")
    public Result upsertLabelModule(@RequestBody List<LabelModuleConfigEntity> list) {
        labelModuleConfigService.upsertLabelModule(list);
        return Result.success();
    }

    /**
     * 查询标签类型对应的打印字段
     *
     * @return
     */
    @Parameter(name = "codeType", description = "标签类型编号", required = true)
    @Operation(summary = "查询标签类型对应的打印字段", description = "查询标签类型对应的打印字段")
    @GetMapping("/info/tree")
    public ResponseData getLabelCodeInfoTree(@RequestParam String codeType) {
        return success(labelService.getLabelCodeInfoTree(codeType));
    }

}
