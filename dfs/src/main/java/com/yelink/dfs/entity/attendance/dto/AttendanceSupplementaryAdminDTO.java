package com.yelink.dfs.entity.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Date;

/**
 * 主管打卡补录
 * @author shiqidi
 */
@Data
public class AttendanceSupplementaryAdminDTO {

    /**
     * 工单号
     */
    @NotNull
    private String workOrderNumber;

    /**
     * 开始时间
     */
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startRecordTime;

    /**
     * 结束时间
     */
    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;

    /**
     * 用户id
     * 临时工填 不填
     */
    private Integer userId;

    /**
     * 临时工名称
     */
    private String tempUserName;
}
