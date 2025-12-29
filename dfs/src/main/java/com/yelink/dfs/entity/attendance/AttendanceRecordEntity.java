package com.yelink.dfs.entity.attendance;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_attendance_record")
public class AttendanceRecordEntity extends Model<AttendanceRecordEntity> {


    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    @Schema(description = "上机打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "start_record_time")
    private Date startRecordTime;

    @Schema(description = "下机打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_record_time")
    private Date endRecordTime;

    @Schema(description = "考勤id")
    @TableField(value = "attendance_id")
    private Integer attendanceId;

    @Schema(description = "时长：ms")
    @TableField(value = "duration")
    private Long duration;


    @Schema(description = "补录类型")
    @TableField(value = "supplementary_enum")
    private String supplementaryEnum;


    @Schema(description = "补录操作者")
    @TableField(value = "supplementary_by")
    private String supplementaryBy;

    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;


    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;


    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;


    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    @Schema(description = "工位id")
    @TableField(value = "fid")
    private Integer fid;

}
