package com.yelink.dfs.entity.reporter.dto;


import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.utils.CommonUtil;
import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 报工记录-请求DTO
 *
 * @author liangyurong
 * @date 2022-08-22
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true)
public class ReporterRecordDTO extends BaseLimitCountPageDTO {

    // 工单表
    /**
     * 生产工单编号
     */
    @Schema(description = "生产工单编号")
    private String workOrderNumber;
    /**
     * 状态 多个逗号分割
     */
    @Schema(description = "状态")
    private String state;
    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String materialCode;
    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String craftName;
    /**
     * 制造单元模型名称
     */
    @Schema(description = "制造单元模型名称")
    private String lineModelName;
    /**
     * 制造单元模型名称,多选
     */
    @Schema(description = "制造单元模型名称,多选")
    private String lineModelNames;
    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;
    /**
     * 产线名称
     */
    @Schema(description = "产线名称，多个按英文逗号分隔")
    private String lineNames;

    /**
     * 班组
     */
    @Schema(description = "班组名称")
    private String teamName;

    /**
     * 班组
     */
    @Schema(description = "班组名称")
    private String teamIds;
    /**
     * 设备
     */
    @Schema(description = "设备名称")
    private String deviceName;
    /**
     * 设备
     */
    @Schema(description = "设备名称")
    private String deviceIds;

    /**
     * 开始时间-开始
     */
    @Schema(description = "开始时间-开始")
    private String startDateStart;
    /**
     * 开始时间-结束
     */
    @Schema(description = "开始时间-结束")
    private String startDateEnd;
    /**
     * 截止时间-开始
     */
    @Schema(description = "截止时间-开始")
    private String endDateStart;
    /**
     * 截止时间-结束
     */
    @Schema(description = "截止时间-结束")
    private String endDateEnd;
    /**
     * 实际开始时间-开始时间
     */
    @Schema(description = "实际开始时间-开始时间")
    private String actualStartDateStart;
    /**
     * 实际开始时间-结束时间
     */
    @Schema(description = "实际开始时间-结束时间")
    private String actualStartDateEnd;
    /**
     * 实际结束时间-开始时间
     */
    @Schema(description = "实际结束时间-开始时间")
    private String actualEndDateStart;
    /**
     * 实际结束时间-结束时间
     */
    @Schema(description = "实际结束时间-结束时间")
    private String actualEndDateEnd;
    /**
     * 生产订单号
     */
    @Schema(description = "生产订单号")
    private String orderNumber;
    /**
     * 生产订单号,精确查询
     */
    @Schema(description = "生产订单号")
    private String productOrderNumber;

    /**
     * 生产订单号：精准查询
     */
    @Schema(description = "生产订单号")
    private String fullOrderNumber;
    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    // 报工表
    /**
     * 上报方式
     */
    @Schema(description = "上报方式")
    private List<Integer> reportLineIds;
    /**
     * 上报方式
     */
    @Schema(description = "上报方式")
    private String type;
    /**
     * 批次
     */
    @Schema(description = "批次")
    private String batch;
    /**
     * 载具号
     */
    @Schema(description = "载具号")
    private String vehicleCode;
    /**
     * 班次名称
     */
    @Schema(description = "班次名称")
    private String shiftType;
    @Schema(description = "班次ids")
    private String shiftIds;
    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    private String defectDesc;
    /**
     * 报工时间-开始时间
     */
    @Schema(description = "报工时间-开始时间")
    private String reportDateStartDate;
    /**
     * 报工时间-结束时间
     */
    @Schema(description = "报工时间-结束时间")
    private String reportDateEndDate;

    @Schema(description = "报工结束时间-开始时间")
    private String reportEndTimeStart;

    @Schema(description = "报工结束时间-结束时间")
    private String reportEndTimeEnd;
    /**
     * 操作员
     */
    @Schema(description = "操作员")
    private String operator;
    /**
     * 上报人
     */
    @Schema(description = "上报人")
    private String userNickname;
    /**
     * 上报时间-开始时间
     */
    @Schema(description = "上报时间-开始时间")
    private String createTimeStartDate;
    /**
     * 上报时间-结束时间
     */
    @Schema(description = "上报时间-结束时间")
    private String createTimeEndDate;

    // 物料表
    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    // 其他
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 当前页展示数量
     */
    @Schema(description = "当前页展示数量")
    private Integer size;

    /**
     * 关联资源-产线名称
     */
    @Schema(description = "关联资源-产线名称")
    private String resourceLineName;

    /**
     * 关联资源-班组名称
     */
    @Schema(description = "关联资源-班组名称")
    private String resourceTeamName;
    /**
     * 关联资源-班组名称
     */
    @Schema(description = "关联资源-班组名称")
    private String resourceTeamNames;

    /**
     * 关联资源-设备名称
     */
    @Schema(description = "关联资源-设备名称")
    private String resourceDeviceName;

    /**
     * 关联资源-设备名称
     */
    @Schema(description = "关联资源-设备名称")
    private String resourceDeviceNames;

    /**
     * 基本生产单元类型名称
     */
    @Schema(description = "基本生产单元类型名称")
    private String workCenterTypeName;

    /**
     * 基本生产单元类型名称
     */
    @Schema(description = "基本生产单元类型名称")
    private String workCenterTypeNames;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 工作中心id(多个逗号分割)
     */
    @Schema(description = "工作中心id")
    private String workCenterId;

    /**
     * 工序id(多个逗号分割)
     */
    @Schema(description = "工序id(多个逗号分割)")
    private String procedureIds;
    @Schema(description = "工序id2, 供别名多选使用(多个逗号分割)")
    private String procedureIds2;

    /**
     * 关联资源类型名称
     */
    @Schema(description = "关联资源类型名称")
    private String resourceTypeName;
    /**
     * 关联资源类型名称
     */
    @Schema(description = "关联资源类型名称")
    private String resourceTypeNames;


    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields = new MaterialEntitySelectDTO();

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String productStandard;


    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

    /**
     * 精确查询批次
     */
    @Schema(description = "精确查询批次")
    private String fullBatch;

    @Schema(description = "工单上报类型")
    private String orderReportType;

    @Schema(description = "委外供应商编码")
    private String supplierCode;
    @Schema(description = "委外供应商名称")
    private String supplierName;

    @Schema(description = "报工扩展字段1")
    private String reportFieldOneName;

    @Schema(description = "报工扩展字段2")
    private String reportFieldTwoName;

    @Schema(description = "报工扩展字段3")
    private String reportFieldThreeName;

    @Schema(description = "报工扩展字段4")
    private String reportFieldFourName;

    @Schema(description = "报工扩展字段5")
    private String reportFieldFiveName;

    /**
     * 项目名称
     */
    @Schema(description = "项目名称")
    private String projectDefineName;

    public String getFinalProcedureIds() {
        return CommonUtil.combineIdStr(procedureIds, procedureIds2);
    }
}

