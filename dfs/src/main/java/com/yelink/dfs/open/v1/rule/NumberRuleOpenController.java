package com.yelink.dfs.open.v1.rule;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.rule.AutoIncrementConfigureTypeEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.rule.AutoIncrementConfigEntity;
import com.yelink.dfs.entity.rule.RulePrefixConfigEntity;
import com.yelink.dfs.entity.rule.RuleTypeConfigEntity;
import com.yelink.dfs.open.v1.rule.dto.NumberRulesConfigInsertDTO;
import com.yelink.dfs.open.v1.rule.dto.RuleTypeConfigInsertDTO;
import com.yelink.dfs.open.v2.rule.dto.BatchGenerateRuleDetailDTO;
import com.yelink.dfs.open.v2.rule.dto.ParentRuleTypeConfigInsertDTO;
import com.yelink.dfs.service.code.ScanCodeRuleService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.rule.RuleAutoIncrementConfigService;
import com.yelink.dfs.service.rule.RulePrefixConfigService;
import com.yelink.dfs.service.rule.RuleTypeConfigService;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;
import com.yelink.dfscommon.dto.RuleSeqUpdateSeqDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.dto.dfs.BatchRuleSeqDTO;
import com.yelink.dfscommon.dto.dfs.GenerateCodeDTO;
import com.yelink.dfscommon.dto.dfs.GenerateRuleDetailDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqJumpDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqUpdateDTO;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.CollectionCopyUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description: 编码规则对外接口
 * * @Author: yijx
 * * @Date: 2021/9/24
 */

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/numberRules")
@Tag(name = "配置中心/V1/编码规则接口")
public class NumberRuleOpenController extends BaseController {

    private NumberRuleService numberRuleService;
    private ScanCodeRuleService scanCodeRuleService;
    private RuleSeqService ruleSeqService;
    private RuleTypeConfigService ruleTypeConfigService;
    private RulePrefixConfigService rulePrefixConfigService;
    private RuleAutoIncrementConfigService ruleAutoIncrementConfigService;

    /**
     * 根据id查询编码规则实例详情
     */
    @Operation(summary = "根据id查询编码规则实例详情")
    @Parameter(name = "id", description = "编码规则id", required = true)
    @GetMapping("/detail")
    public Result<NumberRulesConfigEntity> getById(@RequestParam("id") Integer id) {
        NumberRulesConfigEntity numberRule = numberRuleService.get(id);
        return Result.success(numberRule);
    }

    /**
     * 获取编码规则类型列表
     */
    @Operation(summary = "获取编码规则类型列表")
    @GetMapping("/type/list")
    public Result<List<RuleTypeConfigEntity>> getRuleTypeList() {
        List<RuleTypeConfigEntity> list = ruleTypeConfigService.list();
        return Result.success(list);
    }

    /**
     * 获取编码规则组成信息列表
     */
    @Operation(summary = "获取编码规则组成信息列表")
    @GetMapping("/prefix/list")
    public Result<List<RulePrefixConfigEntity>> getRulePrefixList() {
        List<RulePrefixConfigEntity> list = rulePrefixConfigService.list();
        return Result.success(list);
    }

    /**
     * 获取编码规则归一方式列表
     */
    @Operation(summary = "获取编码规则归一方式列表")
    @GetMapping("/auto_increment/list")
    public Result<List<AutoIncrementConfigEntity>> getRuleAutoIncrementList() {
        List<AutoIncrementConfigEntity> list = ruleAutoIncrementConfigService.list();
        return Result.success(list);
    }

    /**
     * 根据编码规则类型查询编码规则
     */
    @Operation(summary = "根据编码规则类型查询编码规则",
            description = """
                    编码规则类型编号 (如未找到所需的编码规则,请联系管理员添加)
                    销售订单-单据编号: "1"
                    销售出货单-单据编号: "16"
                    销售发货-单据编号: "17"
                    生产订单-单据编号: "10"
                    生产订单-生产订单用料清单: "34"
                    生产订单-订单流水码: "57"
                    生产工单-单据编号: "2"
                    生产工单-生产批次号: "5"
                    生产工单-生产流水码: "12"
                    生产工单-生产成品码: "14"
                    生产工单-包装成品码: "61"
                    生产工单-生产工单用料清单: "77"
                    领料申请-单据编号: "18"
                    作业工单-单据编号: "9"
                    采购需求-单据编号: "19"
                    采购订单-单据编号: "20"
                    采购订单-采购批次号: "21"
                    采购订单-采购单品码: "22"
                    采购收料-单据编号: "23"
                    采购退料-单据编号: "59"
                    采购收料-采购批次号: "11"
                    采购退料-申请单号: "33"
                    来料检验-单据编号: "24"
                    来料检验-采购批次号(拆批): "25"
                    BOM编号: "4"
                    工艺编号: "26"
                    替代方案编号: "56"
                    特征参数编号: "58"
                    入库记录-单据编号: "27"
                    入库记录-采购入库: "35"
                    入库记录-生产入库: "36"
                    入库记录-生产退料: "37"
                    出库记录-单据编号: "6"
                    出库记录-采购退料出库: "38"
                    出库记录-生产领料出库: "39"
                    出库记录-生产补料出库: "40"
                    仓库调拨-单据编号: "28"
                    盘点任务单-单据编号: "29"
                    仓库-批次号: "62"
                    移位单-单据编号: "63"
                    调整单-单据编号: "64"
                    盘点计划单-单据编号: "65"
                    上架记录-单据编号: "66"
                    质检报工-质检号: "13"
                    产品检测-送检单号: "15"
                    产品检测-质检单号: "30"
                    产品检测-报告单号: "31"
                    生产任务-单据编号: "32"
                    客户档案-客户编码: "78"
                    供应商档案-供应商编码: "3"
                    炉号信息-电炉炉次号: "7"
                    炉号信息-精炼炉炉次号: "8"
                    委外订单-单据编号: "41"
                    委外订单物料清单-单据编号: "45"
                    委外订单收货单-单据编号: "44"
                    委外发料单-单据编号: "83"
                    委外退货单-单据编号: "84"
                    委外订单收货单-收货批次号: "43"
                    仓储配送-货架定义: "42"
                    其他出库申请单-单据编号: "46"
                    其他入库申请单-单据编号: "47"
                    其他入库-单据编号: "48"
                    销售出库单-单据编号: "50"
                    销售退料入库单-单据编号: "51"
                    委外订单入库单-单据编号: "52"
                    委外领料出库单-单据编号: "53"
                    委外补料出库单-单据编号: "54"
                    委外退料入库单-单据编号: "55"
                    生产领料-申请单号: "81"
                    维修工单-单据编号: "59"
                    包装方案-单据编号: "60"
                    SMT拼版-组合码: "67"
                    巡检计划编号: "70"
                    巡检任务编号: "71"
                    点检计划编号: "72"
                    点检任务编号: "73"
                    保养计划编号: "74"
                    保养任务编号: "75"
                    光猫发货单-单据编号: "76"
                    装箱发货单-单据编号: "79"
                    包装工单-单据编号: "86"
                    包装工单-包装码: "87"
                    不良定义-不良类型编号: "88"
                    质量管理-检验项目组: "89"
                    质量管理-检验项目: "90"
                    检验单-单据编号: "91"
                    质量管理-缺陷定义: "92"
                    质量管理-抽样方案: "93"
                    质量管理-检验方案: "94"
                    销售退货单: "95"
                    销售退货单批次: "96"
                    电池条码: "97"
                    """
    )
    @GetMapping("/list")
    public Result<List<NumberRulesConfigEntity>> getByType(@RequestParam("typeCode") String typeCode) {
        List<NumberRulesConfigEntity> list = numberRuleService.getByTypeCode(typeCode);
        return Result.success(list);
    }


    /**
     * 生成编号（人工输入的组成信息无法获取）
     * <p>
     * numberMap 相关枚举 {@link RulePrefixEnum}
     * relatedMap 相关枚举{@link AutoIncrementConfigureTypeEnum }
     */
    @Operation(summary = "生成编号（人工输入的组成信息无法获取）", description =
            """
                    tips:人工输入的组成信息无法获取\s
                    当前版本大多数单据的编码规则组装为{id : 编码规则实例id}，例如获取替代方案编码 {id : 56}\s
                    以下为特殊单据的传递方式（如果组成信息仅为人工输入、当前日期、自动生成序号、固定信息，则值传id即可，否则需要按以下模板传递）：
                    销售订单单据号: {"id": 编码规则实例id, "numberMap": {"7": "客户编码","24": "订单类型编码"},"relatedMap": {"customerCode": "客户编码","saleOrderTypeCode": "订单类型编码"}}
                    生产订单-订单批次号: {"id": 编码规则实例id, "numberMap": {"6": "物料编码","20": "生产订单号"},"relatedMap": {"productOrder": "生产订单号"}}
                    生产订单-订单流水码: {"id": 编码规则实例id, "numberMap": {"6": "物料编码","20": "生产订单号"},"relatedMap": {"productOrder": "生产订单号"}}
                    生产工单-生产批次号: {"id": 编码规则实例id, "numberMap": {"3": "生产工单号","6": "物料编码","9": "制造单元类型编号","10": "制造单元编号"},"relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号"}}
                    生产工单-生产流水码/生产成品码: {"id": 编码规则实例id, "numberMap": {"3": "生产工单号","6": "物料编码","9": "制造单元类型编号","10": "制造单元编号"},"relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号"}}
                    生产工单-包装成品码: {"id": 编码规则实例id, "numberMap": {"3": "生产工单号","6": "物料编码"},"relatedMap": {"workOrder": "生产工单号","workOrderPackage": "生产工单号+包装层级"}}
                    采购订单-采购批次号: {"id": 编码规则实例id, "numberMap": {"13": "采购订单号","6": "物料编码","12": "供应商编码"},"relatedMap": {"purchase": "采购订单号","supplier": "供应商编码"}}
                    采购订单-采购单品码: {"id": 编码规则实例id, "numberMap": {"13": "采购订单号","6": "物料编码","12": "供应商编码","14": "采购批次号"},"relatedMap": {"purchase": "采购订单号","supplier": "供应商编码"},"purchaseReceipt": "采购批次号"}}
                    采购收料-采购批次号: {"id": 编码规则实例id, "numberMap": {"6": "物料编码""12": "供应商编码","13": "采购订单号","15": "采购收货号","16": "下单日期","17": "交货日期"},"relatedMap": {"supplier": "供应商编码","purchase": "采购订单号","purchaseReceipt": "采购收货号"}}
                    来料检验-单据编号/采购批次号: {"id": 编码规则实例id, "numberMap": {"15": "采购收货号"}}
                    物料-单据编号: {"id": 编码规则实例id, "numberMap": {"28": "物料类型编码"},"relatedMap": {"materialTypeCode": "物料类型编码"}}
                    委外订单收货单-收货批次号: {"id": 编码规则实例id, "numberMap": {"6": "物料编码","12": "供应商编码","19": "委外订单号"}}
                    包装工单-包装码: {"id": 编码规则实例id, "numberMap": {"26": "包装工单编号","27": "包装工单层级"},"relatedMap": {"packageOrder": "按包装工单归1"},"packageOrderLevel": "按包装工单_包装层级归1"}}"""
    )
    @PostMapping("/generate")
    public Result<NumberCodeDTO> getSeqById(@RequestBody RuleSeqDTO dto) {
        NumberCodeDTO numberCodeDTO = numberRuleService.getSeqById(dto);
        return Result.success(numberCodeDTO);
    }

    /**
     * 批量生成编号（人工输入的组成信息无法获取）
     * numberMap 相关枚举 {@link RulePrefixEnum}
     * relatedMap 相关枚举{@link AutoIncrementConfigureTypeEnum }
     *
     * @param
     * @return 批量数据
     */
    @Operation(summary = "批量生成编号（人工输入的组成信息无法获取）", description =
            """
                    tips:人工输入的组成信息无法获取\s
                    当前版本大多数单据的编码规则组装为{id : 编码规则实例id}，例如获取替代方案编码 {id : 56}\s
                    以下为特殊单据的传递方式（如果组成信息仅为人工输入、当前日期、自动生成序号、固定信息，则值传id即可，否则需要按以下模板传递）：
                    销售订单单据号: {"id": 编码规则实例id, "numberMap": {"7": "客户编码","24": "订单类型编码"},"relatedMap": {"customerCode": "客户编码","saleOrderTypeCode": "订单类型编码"}}
                    生产订单-订单批次号: {"id": 编码规则实例id, "numberMap": {"6": "物料编码","20": "生产订单号"},"relatedMap": {"productOrder": "生产订单号"}}
                    生产订单-订单流水码: {"id": 编码规则实例id, "numberMap": {"6": "物料编码","20": "生产订单号"},"relatedMap": {"productOrder": "生产订单号"}}
                    生产工单-生产批次号: {"id": 编码规则实例id, "numberMap": {"3": "生产工单号","6": "物料编码","9": "制造单元类型编号","10": "制造单元编号"},"relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号"}}
                    生产工单-生产流水码/生产成品码: {"id": 编码规则实例id, "numberMap": {"3": "生产工单号","6": "物料编码","9": "制造单元类型编号","10": "制造单元编号"},"relatedMap": {"workOrder": "生产工单号","lineModel": "制造单元类型编号","line": "制造单元编号"}}
                    生产工单-包装成品码: {"id": 编码规则实例id, "numberMap": {"3": "生产工单号","6": "物料编码"},"relatedMap": {"workOrder": "生产工单号","workOrderPackage": "生产工单号+包装层级"}}
                    采购订单-采购批次号: {"id": 编码规则实例id, "numberMap": {"13": "采购订单号","6": "物料编码","12": "供应商编码"},"relatedMap": {"purchase": "采购订单号","supplier": "供应商编码"}}
                    采购订单-采购单品码: {"id": 编码规则实例id, "numberMap": {"13": "采购订单号","6": "物料编码","12": "供应商编码","14": "采购批次号"},"relatedMap": {"purchase": "采购订单号","supplier": "供应商编码"},"purchaseReceipt": "采购批次号"}}
                    采购收料-采购批次号: {"id": 编码规则实例id, "numberMap": {"6": "物料编码""12": "供应商编码","13": "采购订单号","15": "采购收货号","16": "下单日期","17": "交货日期"},"relatedMap": {"supplier": "供应商编码","purchase": "采购订单号","purchaseReceipt": "采购收货号"}}
                    来料检验-单据编号/采购批次号: {"id": 编码规则实例id, "numberMap": {"15": "采购收货号"}}
                    物料-单据编号: {"id": 编码规则实例id, "numberMap": {"28": "物料类型编码"},"relatedMap": {"materialTypeCode": "物料类型编码"}}
                    委外订单收货单-收货批次号: {"id": 编码规则实例id, "numberMap": {"6": "物料编码","12": "供应商编码","19": "委外订单号"}}
                    包装工单-包装码: {"id": 编码规则实例id, "numberMap": {"26": "包装工单编号","27": "包装工单层级"},"relatedMap": {"packageOrder": "按包装工单归1"},"packageOrderLevel": "按包装工单_包装层级归1"}}"""
    )
    @PostMapping("/batch/generate")
    public Result<List<NumberCodeDTO>> getBatchSeqById(@RequestBody BatchRuleSeqDTO dto) {
        List<NumberCodeDTO> numberCodeDTOs = numberRuleService.getBatchSeqById(dto);
        return Result.success(numberCodeDTOs);
    }

    /**
     * 生成编号 (支持人工输入)
     *
     * @param
     * @return
     */
    @PostMapping("/generate/code")
    @Operation(summary = "生成编号(允许填写人工输入的组成信息)")
    public Result<NumberCodeDTO> generateCode(@RequestBody GenerateRuleDetailDTO dto) {
        NumberCodeDTO numberCodeDTO = numberRuleService.generateRules(dto.getNumberRulesId(), dto.getRuleDetailDTOs(), dto.getRelatedMap());
        return Result.success(numberCodeDTO);
    }

    /**
     * 批量生成编号 (支持人工输入)
     *
     * @param
     * @return
     */
    @PostMapping("/batch/generate/code")
    @Operation(summary = "批量生成编号(允许填写人工输入的组成信息)")
    public Result<List<NumberCodeDTO>> batchGenerateCode(@RequestBody BatchGenerateRuleDetailDTO dto) {
        List<NumberCodeDTO> numberCodeDTOs = numberRuleService.batchGenerateRules(dto);
        return Result.success(numberCodeDTOs);
    }

    /**
     * 批量新增或者更新 该编码规则类型下的规则信息
     * （按xx归一：组成信息中有此字段才可按该字段归一，例如按供应商归一，需要有供应商的组成信息，否则会编号重复）
     *
     * @param numberRuleList 编码规则实例列表
     * @return
     */
    @Operation(summary = "批量新增或者更新 该编码规则类型下的规则信息", description = "返回状态码说明：\n" +
            "9763：至少需要保存一条编码规则\n" +
            "9764：组成信息中有此字段才可按该字段归一")
    @PostMapping("/batch/save_or_update")
    public Result batchAddOrUpdate(@RequestBody List<NumberRulesConfigInsertDTO> numberRuleList) {
        List<NumberRulesConfigEntity> rulesConfigEntities = CollectionCopyUtils.copyList(numberRuleList, NumberRulesConfigEntity.class);
        numberRuleService.batchAddOrUpdate(rulesConfigEntities, null);
        return Result.success();
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            label.addOrUpdate：新增或更新标签""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增或更新标签", description = "label.addOrUpdate")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<NumberRulesConfigEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * 获取扫码解析规则
     *
     * @return
     */
    @Operation(summary = "获取扫码解析规则", description = "获取扫码解析规则")
    @PostMapping("/scan/rule/get")
    public Result get(@RequestBody ScanCodeRuleGetDTO scanCodeRuleGetDTO) {
        return Result.success(scanCodeRuleService.getByCode(scanCodeRuleGetDTO));
    }

    /**
     * 根据uuid设置自增序列
     *
     * @return
     */
    /**
     * 根据uuid设置自增序列
     *
     * @return
     */
    @Operation(summary = "根据uuid设置自增序列", description = "根据uuid设置自增序列（推荐使用V2版本的对外接口，/v2/open/number_rules/rule/seq/update）")
    @PostMapping("/rule/seq/update")
    public Result ruleSeqSetSeq(@RequestBody RuleSeqUpdateSeqDTO ruleSeqUpdateSeqDTO) {
        ruleSeqService.ruleSeqSetSeq(ruleSeqUpdateSeqDTO.getUuid(), ruleSeqUpdateSeqDTO.getValue());
        return Result.success(true);
    }

    /**
     * 自增序列(新)
     *
     * @return
     */
    @Operation(summary = "自增序列(新)", description = "自增序列(新)")
    @PostMapping("/rule/seq/update/new")
    public Result ruleSeqSetSeq(@RequestBody RuleSeqUpdateDTO ruleSeqUpdateDTO) {
        ruleSeqService.updateSeqEntity(ruleSeqUpdateDTO.getRelatedMap(), ruleSeqUpdateDTO.getNumberRulesId(), ruleSeqUpdateDTO.getIsCheckTimesNeedAddOne());
        return Result.success();
    }

    /**
     * 批量跳跃序列号
     *
     * @return
     */
    @Operation(summary = "批量跳跃序列号", description = "批量跳跃序列号")
    @PostMapping("/rule/seq/jump")
    public Result jumpSeqEntity(@RequestBody RuleSeqJumpDTO ruleSeqJumpDTO) {
        ruleSeqService.jumpSeqEntity(ruleSeqJumpDTO.getRelatedMap(), ruleSeqJumpDTO.getNumberRulesId(), ruleSeqJumpDTO.getJumpSize());
        return Result.success();
    }


    /**
     * 生成对应的码
     * 取默认的且有'自动生成序号', 如找不到返回null
     *
     * @param dto
     */
    @PostMapping("/generateCodeByType")
    public Result generateCodeByType(@RequestBody GenerateCodeDTO dto) {
        return Result.success(numberRuleService.generateCodeByType(dto));
    }

    /**
     * 新增编码规则父级菜单
     */
    @Operation(summary = "新增编码规则父级菜单")
    @PostMapping("/parent/rule/type/config/add")
    public Result addParentRuleTypeConfig(@RequestBody @Valid List<ParentRuleTypeConfigInsertDTO> dtos) {
        ruleTypeConfigService.addParentRuleTypeConfig(dtos);
        return Result.success();
    }

    /**
     * 新增编码规则父级菜单下的类型
     * 同时更新前缀配置和自增序号配置的允许规则类型
     */
    @Operation(summary = "新增编码规则父级菜单下的类型", description = "新增编码规则类型，并更新规则类型下所需的编码规则组成信息和编码规则的归一方式信息")
    @PostMapping("/rule/type/config/add")
    public Result addRuleTypeConfig(@RequestBody @Valid RuleTypeConfigInsertDTO dto) {
        ruleTypeConfigService.addRuleTypeConfig(dto);
        return Result.success();
    }

    /**
     * 更新编码规则父级菜单下的类型
     * 同时更新前缀配置和自增序号配置的允许规则类型
     * 注意：默认的系统数据不允许修改
     */
    @Operation(summary = "更新编码规则父级菜单下的类型", description = "更新编码规则类型，并更新规则类型下所需的编码规则组成信息和编码规则的归一方式信息。注意：默认的系统数据不允许修改。")
    @PostMapping("/rule/type/config/update")
    public Result updateRuleTypeConfig(@RequestBody @Valid RuleTypeConfigInsertDTO dto) {
        ruleTypeConfigService.updateRuleTypeConfig(dto);
        return Result.success();
    }
}
