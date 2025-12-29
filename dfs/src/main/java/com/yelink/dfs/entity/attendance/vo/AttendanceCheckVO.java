package com.yelink.dfs.entity.attendance.vo;

import com.yelink.dfs.constant.attendance.AttendanceRecordEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 初始校验的信息
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceCheckVO {

    /**
     * 操作类型
     */
    private AttendanceRecordEnum attendanceRecordEnum;

    /**
     * 需补卡数
     */
    private Integer supplementaryNum;

    /**
     * 下机的时候，展示 单号+物料+时长
     */
    private AttendanceCheckDetailVO checkDetail;


}
