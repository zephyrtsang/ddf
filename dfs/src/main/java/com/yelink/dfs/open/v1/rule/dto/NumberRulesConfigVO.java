package com.yelink.dfs.open.v1.rule.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.dto.dfs.RuleDetailDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @description: 编号生成规则实体
 * @author: sq
 * @create: 2020-09-24
 **/
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NumberRulesConfigVO extends Model<NumberRulesConfigVO> {
    /**
     * 主键id
     */
    @Schema(description = "主键id (编辑的规则需要传递，新增的规则不需要传递) ")
    private Integer id;
    /**
     * 编码规则类型
     */
    @Schema(description = """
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
            电池条码: "97\"""", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    /**
     * 编码规则名称
     */
    @Schema(description = "编码规则名称")
    private String name;

    /**
     * 是否默认
     */
    @Schema(description = "是否默认")
    private Boolean isDefault;

    /**
     * 组成信息配置(JSON结构)
     * {@link RuleDetailDTO}
     */
    @Schema(description = """
            组成信息配置(JSON结构)
            JSON里包含的组成信息集合:
            code: 配置编号: (1--人工输入  2--当前日期  4--自动生成序号  5--固定信息  3--生产工单  6--物料编码  9--制造单元类型编号  10--制造单元编号  12--供应商编码  13--采购订单号  14--采购批次号  15--采购收货号  16--下单日期  17--交货日期  18--按校验次数自增序号  19--委外订单号)
            name: 配置名称: 配置编号的中文名称
            rule: 配置规则  如果编号为固定信息,则该字段数据为用户输入的固定信息, 其他为编码规则的编号
            value: 配置值
            example: 配置例子: (具体的值)
            autoIncrementConfigureType: 自增序号配置：(day--跨天归1  month--跨月归1  year--跨年归1  workOrder--按生产工单归1  lineModel--按制造单元类型归1  line--按制造单元归1  productBatch--按生产批次归1  supplier--按供应商编码归1  purchase--按采购订单归1  purchaseReceipt--按采购收货归1  purchaseBatch--按采购批次归1)
            uuid: 自动生成序号所需id，用于找到对应的自增序号
            initValue: 归一起始值""")
    private String prefixDetail;
    /**
     * 组成信息对象(数组)
     */
    @Schema(description = "组成信息对象(数组)")
    private List<RuleDetailDTO> prefixDetailList;

    /**
     * 编码规则类型名称
     */
    @Schema(description = "编码规则类型名称")
    private String typeName;

    /**
     * 组成信息对象名称
     */
    private String prefixDetailName;
}
