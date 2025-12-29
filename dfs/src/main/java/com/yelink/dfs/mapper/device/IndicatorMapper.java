package com.yelink.dfs.mapper.device;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * IndicatorMapper
 *
 * @author HuangXiaoCheng
 * @Date 2021-05-26 09:36
 */
@Mapper
@Repository
public interface IndicatorMapper extends BaseMapper<IndicatorEntityDTO> {

    /**
     * 获取所有指标记录
     *
     * @param page
     * @param tableName
     * @param fieldName
     * @param deviceId
     * @return
     */
    Page<IndicatorEntityDTO> getListData(Page page, @Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                         @Param("deviceId") Integer deviceId, @Param("startDate") String startDate,
                                         @Param("endDate") String endDate, @Param("workOrderNumber") String workOrderNumber,
                                         @Param("materialName") String materialName);

    /**
     * @param tableName
     * @param fieldName
     * @return
     */
    int addIndicator(@Param("tableName") String tableName, @Param("fieldName") String fieldName, @Param("deviceId")
            Integer deviceId, @Param("dataVal") String dataVal, @Param("time") Date time, @Param("batch") String batch);

    /**
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getTheSameTimeData(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                                @Param("deviceId") Integer deviceId, @Param("time") Date time);

    /**
     * 查询表名是否存在
     *
     * @param tableName
     * @return
     */
    List<String> selectTable(@Param("tableName") String tableName);

    /**
     * 根据时间查询平均值
     *
     * @param tableName
     * @param fieldName
     * @param startTime
     * @param endTime
     * @return
     */
    List<IndicatorEntityDTO> selectAverage(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                           @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 查询最新十分钟记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getTenRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                           @Param("fieldName") String fieldName, @Param("currentDate") Date currentDate);

    /**
     * 查询最新十分钟记录
     *
     * @param gridId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getTenRecordsByGrid(@Param("gridId") Integer gridId, @Param("tableName") String tableName,
                                                 @Param("fieldName") String fieldName, @Param("currentDate") Date currentDate);

    /**
     * 查询最近七条数据
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getSevenRecordsTrue(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                                 @Param("fieldName") String fieldName);

    /**
     * 查询最新六十分钟记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getRecordInmMinute(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                                @Param("fieldName") String fieldName, @Param("currentDate") Date currentDate);

    /**
     * 查询设备的所有批次号
     *
     * @param
     * @return
     */
    List<String> getBatchByDeviceId(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName);

    /**
     * 根据批次号查询设备的最新的一条数据
     *
     * @param
     * @return
     */
    IndicatorEntityDTO getDataByBatch(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                      @Param("fieldName") String fieldName, @Param("batch") String batch);


    /**
     * 按时间段+周期+批次号查询记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @param startDate
     * @param endDate
     * @param batchs
     * @return
     */
    List<IndicatorEntityDTO> getRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                        @Param("fieldName") String fieldName, @Param("startDate") String startDate,
                                        @Param("endDate") String endDate, @Param("batchs") String[] batchs);


    /**
     * 查询当天20分钟周期的记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getDayRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                           @Param("fieldName") String fieldName, @Param("currentDate") Date currentDate);

    /**
     * 查询当周24小时周期的记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getWeekRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                            @Param("fieldName") String fieldName);

    /**
     * 查询当月24小时周期的记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getMonthRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                             @Param("fieldName") String fieldName);

    /**
     * 获取指标的最新值
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    IndicatorEntityDTO getNewVal(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                 @Param("deviceId") Integer deviceId);

    /**
     * 获取指标的某个时间的最新值
     *
     * @param tableName
     * @param fieldName
     * @param deviceId
     * @param time
     * @return
     */
    IndicatorEntityDTO getNewValByTime(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                       @Param("deviceId") Integer deviceId, @Param("time") Date time);

    /**
     * 获取指标的在某个时间段内的最新值(不包含边界)
     *
     * @param tableName
     * @param fieldName
     * @param deviceId
     * @param timeDateStart
     * @param timeDateEnd
     * @return
     */
    IndicatorEntityDTO getLatestValByTimeRange(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                               @Param("deviceId") Integer deviceId, @Param("timeDateStart") Date timeDateStart,
                                               @Param("timeDateEnd") Date timeDateEnd);

    /**
     * 按设备和批次号找最新一条数据
     *
     * @param tableName
     * @param fieldName
     * @param deviceId
     * @param batch
     * @return
     */
    IndicatorEntityDTO getNewValByBatch(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                        @Param("deviceId") Integer deviceId, @Param("deviceId") String batch);

    /**
     * 找到指点时间之前最新的一天记录
     *
     * @param tableName
     * @param fieldName
     * @param time
     * @return
     */
    IndicatorEntityDTO getNewValBeforeTime(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                           @Param("time") Date time);

    /**
     * 获取指定单个批次的实时指标数据
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @param batchs
     * @return
     */
    List<IndicatorEntityDTO> getRealTimeRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                                @Param("fieldName") String fieldName, @Param("batchs") String[] batchs,
                                                @Param("currentDate") Date currentDate);

    /**
     * 获取批次号对应的所有指标记录
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @param batch
     * @return
     */
    List<IndicatorEntityDTO> getMoreBatchRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                                 @Param("fieldName") String fieldName, @Param("batch") String batch);

    /**
     * 更新某个设备的某段时间的批次号
     *
     * @param deviceId
     * @param fieldName
     * @param tableName
     * @param batch
     * @param startDate
     * @param endDate
     * @return
     */
    void updateRecord(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                      @Param("fieldName") String fieldName, @Param("batch") String batch,
                      @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 更新某个设备的某段时间的批次号
     *
     * @param deviceId
     * @param fieldName
     * @param tableName
     * @param batch
     * @param startDate
     * @param endDate
     * @return
     */
    void deleteBatchRecord(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                           @Param("fieldName") String fieldName, @Param("batch") String batch,
                           @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 同类设备相同时间点的OEE对比（专家系统）
     *
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    List<IndicatorEntityDTO> getComparisonRecord(@Param("deviceId") Integer deviceId,
                                                 @Param("tableName") String tableName,
                                                 @Param("fieldName") String fieldName,
                                                 @Param("currentDate") Date currentDate);

    /**
     * 根据所需获取指标记录条数
     *
     * @param
     * @return
     */
    List<IndicatorEntityDTO> getTargetRecords(@Param("deviceId") Integer deviceId, @Param("tableName") String tableName,
                                              @Param("fieldName") String fieldName, @Param("limit") Integer limit,
                                              @Param("startTime") Date startTime);

    Page<IndicatorEntityDTO> getStateDateList(Page page, @Param("deviceId") Integer deviceId);

    String getBatchByTime(String tableName, Date time, @Param("deviceId") Integer deviceId);

    /**
     * 获取某个设备最新的一条数据
     *
     * @param tableName
     * @param fieldName
     * @param deviceId
     * @return
     */
    IndicatorEntityDTO getPreviousData(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                                       @Param("deviceId") Integer deviceId);

    /**
     * 获取某个设备当天运行状态的时长
     *
     * @param deviceId
     * @return
     */
    IndicatorEntityDTO getToDayRunRecordList(@Param("deviceId") Integer deviceId,
                                             @Param("currentDate") Date currentDate);

    /**
     * 新建指标表
     *
     * @param tableName
     * @param fieldName
     * @param targetCname
     * @param timeSuffix
     * @param partitionName
     * @param toDays
     */
    void createTable(@Param("tableName") String tableName, @Param("fieldName") String fieldName,
                     @Param("targetCname") String targetCname, @Param("timeSuffix") String timeSuffix,
                     @Param("partitionName") String partitionName, @Param("toDays") String toDays
    );

    /**
     * 根据工单号和时间查询
     *
     * @param startTime
     * @param endTime
     * @param batch
     */
    List<IndicatorEntityDTO> getByBatchOrTime(@Param("startTime") Date startTime, @Param("endTime") Date endTime,
                                              @Param("batch") String batch, @Param("tableName") String tableName,
                                              @Param("fieldName") String fieldName);

    /**
     * 获取某个指标的工单号
     *
     * @param startTime
     * @param endTime
     */
    List<String> getBatch(@Param("startTime") String startTime, @Param("endTime") String endTime,
                          @Param("tableName") String tableName, @Param("deviceId") Integer deviceId);


    /**
     * 组合指标--获取时间最近的一条数据
     *
     * @param
     * @return
     */
    IndicatorEntityDTO getRecentValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst);

    /**
     * 组合指标--获取时间最远的一条数据
     *
     * @param
     * @return
     */
    IndicatorEntityDTO getFarthestValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate, Boolean isFirst);

    /**
     * 组合指标--获取数值最大的一条数据
     *
     * @param
     * @return
     */
    IndicatorEntityDTO getMaxValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate);

    /**
     * 组合指标--获取数值最小的一条数据
     *
     * @param
     * @return
     */
    IndicatorEntityDTO getMinValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate);

    /**
     * 组合指标--获取平均值
     *
     * @param
     * @return
     */
    IndicatorEntityDTO getAvgValue(Integer deviceId, String tableName, String fieldName, String startDate, String endDate);

    /**
     * 根据deviceId和时间区间拿到所有数据
     *
     * @param deviceIds
     * @param tableName
     * @param fieldName
     * @param startDate
     * @param endDate
     * @return
     */
    List<IndicatorEntityDTO> getListByDeviceAndTime(String[] deviceIds, String tableName, String fieldName, Date startDate, Date endDate);

    /**
     * 获取指定时间段内最大最小值
     *
     * @param startDate
     * @param endDate
     * @param deviceId
     * @param tableName
     * @param fieldName
     * @return
     */
    IndicatorEntityDTO getMaxMinTargetValue(@Param("startDate") Date startDate,
                                            @Param("endDate") Date endDate,
                                            @Param("deviceId") Integer deviceId,
                                            @Param("tableName") String tableName,
                                            @Param("fieldName") String fieldName);

    /**
     * 获取分区的时间点
     *
     * @param date
     * @return
     */
    String getToDays(@Param("date") Date date);

    /**
     * 创建分区
     *
     * @param tableName
     */
    void addPartition(@Param("tableName") String tableName);

    /**
     * 查询指标表
     *
     * @param
     */
//    List<String> getMetricsTables();

    /**
     * 查询表格的最大id
     *
     * @param tableName
     * @return
     */
    Long selectMaxId(@Param("tableName") String tableName, @Param("idField") String idField);

    /**
     * 根据id范围查询
     *
     * @param tableName
     * @param idField
     * @param startId
     * @param endId
     * @return
     */
    List<Map> selectByIdRange(@Param("tableName") String tableName, @Param("idField") String idField,
                              @Param("startId") long startId, @Param("endId") long endId);
}
