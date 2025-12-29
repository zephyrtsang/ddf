package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 编码规则界面交互实体类
 * @Author: sq
 * @Date: 2021/10/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RuleDetailDTO {
    /**
     * 配置code
     */
    @Schema(description = """
            配置编码：
            "1"--人工输入
            "2"--当前日期
            "4"--自动生成序号
            "5"--固定信息
            "3"--生产工单
            "6"--物料编码
            "9"--制造单元类型编号
            "10"--制造单元编号
            "12"--供应商编码
            "13"--采购订单号
            "14"--采购批次号
            "15"--采购收货号
            "16"--下单日期
            "17"--交货日期
            "18"--按校验次数自增序号
            "19"--委外订单号""", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    /**
     * 配置名称
     */
    @Schema(description = "配置名称(参考code对应的中文名)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    /**
     * 配置规则
     */
    @Schema(description = "配置规则(如果code为自动生成序号，该字段传数字即代表几位数)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String rule;

    /**
     * 配置值
     */
    @Schema(description = "配置值")
    private String value;
    /**
     * 配置例子
     */
    @Schema(description = "配置例子")
    private String example;

    /**
     * 自增序号配置
     */
    @Schema(description = """
            自增序号配置：
            day--跨天归1
            month--跨月归1
            year--跨年归1
            workOrder--按生产工单归1
            lineModel--按制造单元类型归1
            line--按制造单元归1
            productBatch--按生产批次归1
            supplier--按供应商编码归1
            purchase--按采购订单归1
            purchaseReceipt--按采购收货归1
            purchaseBatch--按采购批次归1""")
    private String autoIncrementConfigureType;

    /**
     * 自动生成序号所需id，用于找到对应的自增序号
     */
    @Schema(description = "自动生成序号所需id，用于找到对应的自增序号")
    private String uuid;

    /**
     * 归一起始值
     */
    @Schema(description = "归一起始值(默认值为1)")
    private Integer initValue = 1;

}
