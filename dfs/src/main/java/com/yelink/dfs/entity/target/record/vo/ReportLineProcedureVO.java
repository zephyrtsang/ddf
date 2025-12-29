package com.yelink.dfs.entity.target.record.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.config.unit.WorkOrder2MaterialFormatter;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 工单工序报工
 *
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReportLineProcedureVO {


    @Schema(description = "id")
    private Integer id;

    @Schema(description = "上报方式")
    private String type;

    public String getTypeName() {
        return Optional.ofNullable(type).map(ReportLineTypeEnum::getNameByType).orElse(null);
    }

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    @UnitColumn(formatClass = WorkOrder2MaterialFormatter.class)
    private String workOrderNumber;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;
    private String craftProcedureName;

    /**
     * 是否最后一道工序
     */
    @Schema(description = "是否最后一道工序")
    private Boolean lastProcedure;

    @Schema(description = "产线id")
    private Integer lineId;
    private String lineName;

    @Schema(description = "班组id")
    private Integer teamId;
    private String teamName;
    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private Integer deviceId;
    private String deviceCode;
    private String deviceName;

    /**
     * 班次id
     */
    @Schema(description = "班次id")
    private Integer shiftId;
    private String shiftType;

    /**
     * 质量等级(多个按逗号分隔)
     */
    @Schema(description = "质量等级(多个按逗号分隔)")
    private String qualityLevel;

    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 上报日期
     */
    @Schema(description = "上报日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordDate;

    /**
     * 完成数量
     */
    @Schema(description = "完成数量")
    @UnitFormatColumn
    private Double finishCount;

    /**
     * 不合格数量
     */
    @Schema(description = "不合格数量")
    // @LogTag(name = "不良数量")
    @OpLogField(name = "不良数量")
    @UnitFormatColumn
    private Double unqualified;

    /**
     * （工单）操作员 多个逗号隔开
     */
    @Schema(description = "操作员")
    private String operator;
    private List<String> operators;
    private List<String> operatorNames;


    /**
     * 上报人
     */
    @Schema(description = "上报人")
    private String userName;
    private String userNickname;

    /**
     * 批次
     */
    @Schema(description = "批次")
    private String batch;

    /**
     * 批次备注
     */
    @Schema(description = "批次备注")
    private String batchRemark;

    /**
     * 有效工时
     */
    @Schema(description = "有效工时")
    private Double effectiveHours;

    /**
     * 单重
     */
    private Double scaleFactor;
    /**
     * 总重
     */
    private Double totalScale;

    /**
     * 不良描述
     */
    @Schema(description = "不良描述")
    private String defectDesc;

    /**
     * 图片地址
     */
    private List<String> picUrlList;
    private String picUrls;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    /**
     * 关联资源-设备编号
     */
    @Schema(description = "关联资源-设备编号")
    private String resourceDeviceCode;

    /**
     * 关联资源-设备名称
     */
    @Schema(description = "关联资源-设备名称")
    private String resourceDeviceName;

    /**
     * 关联资源-班组code
     */
    @Schema(description = "关联资源-班组编码")
    private String resourceTeamCode;

    /**
     * 关联资源-班组名称
     */
    @Schema(description = "关联资源-班组名称")
    private String resourceTeamName;

    /**
     * 关联资源-产线Code
     */
    @Schema(description = "关联资源-制造单元编码")
    private String resourceLineCode;

    /**
     * 关联资源-产线名称
     */
    @Schema(description = "关联资源-产线名称")
    private String resourceLineName;

}
