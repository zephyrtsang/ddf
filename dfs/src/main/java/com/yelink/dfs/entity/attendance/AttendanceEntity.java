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
@TableName("dfs_attendance")
public class AttendanceEntity extends Model<AttendanceEntity> {

    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    @Schema(description = "打卡用户id")
    @TableField(value = "user_id")
    private Integer userId;


    @Schema(description = "生产工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    @Schema(description = "工作中心类型")
    @TableField(value = "work_center_type")
    private String workCenterType;


    @Schema(description = "关联的生产资源id， [产线 / 班组 / 设备]")
    @TableField(value = "relate_id")
    private Integer relateId;


    @Schema(description = "记录日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @TableField(value = "record_date")
    private Date recordDate;


    @Schema(description = "临时工姓名")
    @TableField(value = "temp_user_name")
    private String tempUserName;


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



}
