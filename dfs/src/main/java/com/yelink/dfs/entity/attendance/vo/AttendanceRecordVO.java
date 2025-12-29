package com.yelink.dfs.entity.attendance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.NullableDouble;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 打卡记录的参数
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordVO {

    @Schema(description = "主键")
    private Integer id;

    @Schema(description = "有效时长(ms)")
    private Long duration;

    @Schema(description = "有效时长(h), 保留两位小数")
    private BigDecimal durationH;
    @Schema(description = "未日历计算前的有效时长(h), 保留两位小数")
    private BigDecimal originDurationH;

    @Schema(description = "上机打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startRecordTime;

    @Schema(description = "下机打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;

    @Schema(description = "考勤id")
    private Integer attendanceId;

    @Schema(description = "工单号")
    private String workOrderNumber;

    @Schema(description = "工作中心类型")
    private String workCenterType;

    @Schema(description = "关联的生产资源id")
    private Integer relateId;

    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "打卡日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date recordDate;

    @Schema(description = "提交人")
    private String submitter;

    @Schema(description = "提交人名称")
    private String submitterName;

    @Schema(description = "提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date submitTime;

    @Schema(description = "用户id")
    private Integer userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "临时工姓名")
    private String tempUserName;

    @Schema(description = "关联的销售订单号")
    private String saleOrderNumber;

    @Schema(description = "关联的生产订单号")
    private String productOrderNumber;

    @Schema(description = "产品编码")
    private String materialCode;

    @Schema(description = "产品名称")
    private String materialName;

    @Schema(description = "工序名称")
    private String craftProcedureName;

    @Schema(description = "工作中心名称")
    private String workCenterName;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    @Schema(description = "工单")
    private WorkOrderEntity workOrderEntity;

    public void formatDurationH(Long duration) {
        this.durationH = getDurationH(duration);
    }
    public void formatOriginDurationH(Long duration) {
        this.originDurationH = getDurationH(duration);
    }
    private static BigDecimal getDurationH(Long duration) {
        BigDecimal divisor = BigDecimal.valueOf(1000 * 60 * 60);
        return (BigDecimal.valueOf(duration).divide(divisor, 2, RoundingMode.HALF_UP));
    }

    /**
     * 获取时长
     * @param lower 下限
     * @param upper 上限
     * @return 时长（unit:h）
     */
    public double buildDurationH(Date lower, Date upper) {
        if(startRecordTime == null) {
            return 0d;
        }
        Date calStartTime = DateUtil.max(startRecordTime, lower);
        Date calEndTime = DateUtil.min(buildEndTime(), upper);
        if(calStartTime.after(calEndTime)) {
            return 0d;
        }
        return NullableDouble.of(calEndTime.getTime() - calStartTime.getTime()).div(1000 * 60 * 60).scale(2).cal(0);
    }
    public Date buildEndTime() {
        return endRecordTime == null? new Date() : endRecordTime;
    }

    public String buildUserOrderCode() {
        return this.userName
                + Constant.UNDERLINE + this.workOrderNumber
                + Constant.UNDERLINE + DateUtil.dateStr(this.recordDate);
    }
}
