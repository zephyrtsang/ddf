package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.entity.wms.StockMaterialDetailEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/1 11:50
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockInAndOutSelectDTO {
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 出入库单号
     */
    @Schema(description = "出入库单号")
    private String orderNumber;
    /**
     * 多个出入库单号
     */
    @Schema(description = "多个出入库单号")
    private List<String> orderNumbers;
    /**
     * 单据列表
     */
    @Schema(description = "单据列表")
    private String relateOrders;
    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String relateType;
    /**
     * 仓库编号
     */
    @Schema(description = "仓库编号")
    private String warehouseCode;
    /**
     * 多个仓库编号
     */
    @Schema(description = "多个仓库编号")
    private List<String> warehouseCodes;

    @Schema(description = "仓库ID列表")
    private List<Integer> warehouseIdList;

    /**
     * 出入库类型
     */
    @Schema(description = "出入库类型")
    private String inOrOutType;
    /**
     * 多个出入库类型
     */
    @Schema(description = "多个出入库类型")
    private List<String> inOrOutputTypeCodes;
    /**
     * 仓管员
     */
    @Schema(description = "仓管员")
    private String warehouseManagerName;
    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createByName;

    @Schema(description = "创建人")
    private String createBy;
    /**
     * 申请人
     */
    @Schema(description = "申请人")
    private String applyPersonName;
    /**
     * 库单状态
     */
    @Schema(description = "库单状态")
    private String state;
    /**
     * 库单状态，多个逗号分隔
     */
    @Schema(description = "库单状态，多个逗号分隔")
    private String states;
    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;
    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;
    /**
     * 计划入库时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划入库时间 yyyy-MM-dd HH:mm:ss")
    private String planStartTime;
    /**
     * 计划入库时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划入库时间 yyyy-MM-dd HH:mm:ss")
    private String planEndTime;
    /**
     * 实际入库时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际入库时间 yyyy-MM-dd HH:mm:ss")
    private String actualStartTime;
    /**
     * 实际入库时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际入库时间 yyyy-MM-dd HH:mm:ss")
    private String actualEndTime;

    /**
     * 按单/按物料 order/material
     */
    @Schema(description = "按单/按物料 order/material")
    private String showType;

    /**
     * 类型，0：入库；1：出库
     */
    @Schema(description = "类型，0：入库；1：出库")
    private Integer stockType;

    /**
     * 物料明细记录表
     */
    @Schema(description = "物料明细记录表")
    private StockMaterialDetailEntity stockMaterialDetailEntity;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String materialRemark;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remarks;

    /**
     *关联采购收货单单号（精准查询）
     */
    @Schema(description = "关联采购收货单单号（精准查询）")
    private List<String> receiptCodeList;

    private List<String> relateOrderList;

    /**
     * 业务单元编码
     */
    private String businessUnitCode;
}
