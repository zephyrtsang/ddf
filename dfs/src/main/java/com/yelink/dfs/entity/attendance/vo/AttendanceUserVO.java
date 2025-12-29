package com.yelink.dfs.entity.attendance.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户打卡记录
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceUserVO {


    /**
     * 用户名
     */
    private String username;
    private String nickname;

    /**
     * 产线
     */
    private Integer lineId;
    private String lineName;

    private String workOrderNumber;
    /**
     * 工位
     */
    private Integer fid;
    private String fname;

    /**
     * 上机时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startRecordTime;

    /**
     * 下机时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endRecordTime;
}
