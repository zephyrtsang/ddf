package com.yelink.dfs.mapper.attendance;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.attendance.AttendanceRecordEntity;
import com.yelink.dfs.entity.attendance.dto.AttendanceRecordDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecentDetailVO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author idea
 */
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecordEntity> {

    /**
     * 获取最近一条没有下班打卡的记录
     * @param userId 用户id
     * @return 打卡记录
     */
    List<AttendanceRecordVO> getNoDownRecord(@Param("userId") Integer userId);

    /**
     * 获取打卡记录
     * @param dto 请求入参
     * @param page 分页
     * @return 打卡记录
     */
    Page<AttendanceRecordVO> recordList(@Param("dto") AttendanceRecordDTO dto, Page<AttendanceRecordVO> page);

    /**
     * 获取打卡记录
     * @param dto 请求入参
     * @return 打卡记录
     */
    List<AttendanceRecordVO> recordList(@Param("dto") AttendanceRecordDTO dto);

    /**
     * 获取 最近打卡时间
     * @param workOrderNumbers 工单号
     * @return 最近打卡时间
     */
    List<AttendanceRecordVO> recentCheckIn(List<String> workOrderNumbers);
}
