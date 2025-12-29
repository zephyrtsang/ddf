package com.yelink.dfs.open.v2.user.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfscommon.vo.dfs.WorkOrderSimpleVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordV2VO {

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

    @Schema(description = "工单信息")
    private WorkOrderVO workOrderEntity;

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderVO extends WorkOrderSimpleVO {

        @Schema(description = "工序名称")
        private String craftProcedureName;

        @Schema(description = "生产基本单元名称")
        private String productionBasicUnitName;

        @Schema(description = "关联的物料信息")
        private MaterialFieldVO materialFields;

    }

}
