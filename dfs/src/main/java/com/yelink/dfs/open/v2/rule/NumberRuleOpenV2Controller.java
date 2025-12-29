package com.yelink.dfs.open.v2.rule;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.rule.dto.NumberRulesConfigInsertDTO;
import com.yelink.dfs.open.v1.rule.dto.NumberRulesConfigVO;
import com.yelink.dfs.open.v1.rule.dto.RuleTypeConfigInsertDTO;
import com.yelink.dfs.open.v2.rule.dto.BatchGenerateRuleDetailDTO;
import com.yelink.dfs.open.v2.rule.dto.NumberRuleSeqRefreshSeqDTO;
import com.yelink.dfs.open.v2.rule.dto.ParentRuleTypeConfigInsertDTO;
import com.yelink.dfs.open.v2.rule.dto.RefreshSequenceNumberDTO;
import com.yelink.dfs.open.v2.rule.dto.SimpleBatchGenerateCodeDTO;
import com.yelink.dfs.open.v2.rule.dto.SimpleBatchGenerateResultDTO;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.rule.RuleTypeConfigService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.constant.dfs.rule.NumberRulesConfigEntity;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.CollectionCopyUtils;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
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
@RequestMapping("/v2/open/number_rules")
@Tag(name = "配置中心/V2/编码规则接口")
public class NumberRuleOpenV2Controller extends BaseController {

    private NumberRuleService numberRuleService;
    private RuleSeqService ruleSeqService;
    private RuleTypeConfigService ruleTypeConfigService;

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
    @Operation(summary = "新增编码规则父级菜单下的类型", description = "新增编码规则类型，并新增规则类型下所需的编码规则组成信息和编码规则的归一方式信息")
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

    /**
     * 批量新增或者更新 该编码规则类型下的规则信息
     * （按xx归一：组成信息中有此字段才可按该字段归一，例如按供应商归一，需要有供应商的组成信息，否则会编号重复）
     *
     * @param numberRuleList 编码规则实例列表
     * @return
     */
    @Operation(summary = "批量新增或者更新 该编码规则类型下的规则实例信息", description = """
            返回状态码说明：
            9763：至少需要保存一条编码规则
            9764：组成信息中有此字段才可按该字段归一
            DFS.NUMBER_RULE.0003: 同个编码规则类型下有且只有一个为默认""")
    @PostMapping("/batch/save_or_update")
    public Result batchAddOrUpdate(@RequestBody List<NumberRulesConfigInsertDTO> numberRuleList) {
        List<NumberRulesConfigEntity> rulesConfigEntities = CollectionCopyUtils.copyList(numberRuleList, NumberRulesConfigEntity.class);
        numberRuleService.batchAddOrUpdate(rulesConfigEntities, null);
        return Result.success();
    }

    /**
     * 根据编码规则类型查询编码规则
     */
    @Operation(summary = "根据编码规则类型查询编码规则",
            description = """
                    编码规则类型编号 (如未找到所需的编码规则,请联系管理员，二开新注册上来的类型编码可调用/v1/open/numberRules/type/list对外接口查询)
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
    public Result<List<NumberRulesConfigVO>> getByType(@RequestParam("typeCode") String typeCode) {
        List<NumberRulesConfigEntity> list = numberRuleService.getByTypeCode(typeCode);
        return Result.success(JacksonUtil.convertArray(list, NumberRulesConfigVO.class));
    }

    /**
     * 批量生成编号
     *
     * @param
     * @return
     */
    @PostMapping("/batch/generate/code")
    @Operation(summary = "(废弃)批量生成编号", description = """
            返回状态码说明：
            DFS.NUMBER_RULE.0001：编码规则不存在
            """, hidden = true)
    public Result<List<NumberCodeDTO>> batchGenerateCode(@RequestBody @Valid BatchGenerateRuleDetailDTO dto) {
        List<NumberCodeDTO> numberCodeDTOs = numberRuleService.batchGenerateRules(dto);
        return Result.success(numberCodeDTOs);
    }

    /**
     * 简化的批量生成编号接口
     * 提供更加用户友好的调用方式，隐藏编码规则的复杂性
     *
     * @param dto 简化的批量生成参数
     * @return 生成结果
     */
    @PostMapping("/simple/batch/generate/code")
    @Operation(summary = "简化的批量生成编号接口",
            description = """
                    提供更加用户友好的调用方式，隐藏编码规则的复杂性。
                    使用示例：
                    1. 通过编码规则ID：传入ruleId和count，生成指定数量的编码
                    2. 通过编码规则类型：传入ruleType和count，自动使用该类型下的默认编码规则
                    3. 带业务参数：传入businessParams填充编码规则中的动态部分
                    4. 带归一参数：传入groupingParams实现按业务维度归一
                    返回状态码说明：
                    DFS.NUMBER_RULE.0001：编码规则不存在
                    DFS.NUMBER_RULE.0002：生成数量超出限制""")
    public Result<SimpleBatchGenerateResultDTO> simpleBatchGenerate(@RequestBody @Valid SimpleBatchGenerateCodeDTO dto) {
        SimpleBatchGenerateResultDTO result = numberRuleService.simpleBatchGenerateRules(dto);
        return Result.success(result);
    }

    /**
     * 刷新序列号到指定值
     * 提供给调用方根据业务需要手动刷新序列号
     *
     * @param dto 刷新序列号参数
     * @return 是否刷新成功
     */
    @PostMapping("/refresh/sequence")
    @Operation(summary = "刷新序列号到指定值",
            description = """
                    提供给调用方根据业务需要手动刷新序列号。支持两种模式：
                    1. 单个序列号刷新：传入targetSeqValue，会将编码规则中所有自增序号都设置为此值
                    2. 批量序列号刷新：传入targetSeqValues，可精确控制每个自增序号的值
                    使用场景：
                    1. 批量生成编码后，需要将序列号刷新到指定值
                    2. 业务回滚时，需要将序列号回退到之前的值
                    3. 数据迁移时，需要调整序列号起始值
                    4. 使用批量生成接口返回的seqMap来精确刷新序列号
                    注意事项：
                    - 只能刷新包含自增序号的编码规则
                    - 目标序列号值必须大于等于0
                    - targetSeqValue和targetSeqValues二选一，不能同时传入
                    - 刷新操作会影响后续编码的生成
                    返回状态码说明：
                    DFS.NUMBER_RULE.0001：编码规则不存在""")
    public Result<Boolean> refreshSequenceNumber(@RequestBody @Valid RefreshSequenceNumberDTO dto) {
        // 参数校验：targetSeqValue和targetSeqValues二选一
        if (dto.getTargetSeqValue() != null && dto.getTargetSeqValues() != null && !dto.getTargetSeqValues().isEmpty()) {
            throw new ResponseException("targetSeqValue和targetSeqValues不能同时传入，请选择其中一个");
        }
        if (dto.getTargetSeqValue() == null && (dto.getTargetSeqValues() == null || dto.getTargetSeqValues().isEmpty())) {
            throw new ResponseException("targetSeqValue和targetSeqValues必须传入其中一个");
        }

        Boolean result;
        if (dto.getTargetSeqValue() != null) {
            // 单个序列号刷新
            result = numberRuleService.refreshSequenceNumber(dto.getRuleId(), dto.getRuleType(),
                                                           dto.getGroupingParams(), dto.getTargetSeqValue());
        } else {
            // 批量序列号刷新
            result = numberRuleService.refreshSequenceNumbers(dto.getRuleId(), dto.getRuleType(),
                                                            dto.getGroupingParams(), dto.getTargetSeqValues());
        }
        return Result.success(result);
    }

    /**
     * 刷新编码规则自增序号
     *
     * @return
     */
    @Operation(summary = "(废弃)刷新编码规则自增序号", description = "(废弃)使用场景：不希望在调用编码规则后序号自动刷新，希望拿到编码规则并保存单据后才刷新自增序号。\n" +
            "和批量生成编号的对外接口(/api/v2/open/number_rules/batch/generate/code)结合使用", hidden = true)
    @PostMapping("/rule/seq/update")
    public Result ruleSeqSetSeq(@RequestBody NumberRuleSeqRefreshSeqDTO refreshSeqDTO) {
        // 处理新的批量设置方式
        if (!CollectionUtils.isEmpty(refreshSeqDTO.getSeqMap())) {
            ruleSeqService.refreshSeq(refreshSeqDTO.getRelatedMap(), refreshSeqDTO.getNumberRulesId(), refreshSeqDTO.getSeqMap());
        }
        return Result.success();
    }



}
