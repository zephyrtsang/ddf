package com.yelink.dfs.service.sensor;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sensor.SensorRecordDocument;
import com.yelink.dfs.entity.sensor.SensorRecordEntity;
import com.yelink.dfs.entity.sensor.dto.SensorRecordExportEntity;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:16
 */
public interface SensorRecordService extends IService<SensorRecordEntity> {

    /**
     * 获取设备最新记录
     *
     * @param eui
     * @return
     */
    SensorRecordDocument getLatestRecord(String eui);

    /**
     * 通过eui查询设备上报记录
     * 数据量过大，仅查询近三个月数据
     *
     * @param eui
     * @param startDate
     * @param endDate
     * @param currentPage
     * @param pageSize
     * @return
     */
    Page<SensorRecordDocument> getRecordList(String eui, String startDate, String endDate, Integer currentPage, Integer pageSize);


    /**
     * 采集设备的指标导出
     *
     * @param
     * @return
     */
    void exportSensorTarget(String eui, String startDate, String endDate, HttpServletResponse response);

    /**
     * 查询采集设备的数据（对接信通院）
     *
     * @param pageSize
     * @param currentPage
     * @param eui
     * @param deviceCodes
     * @param messageCode
     * @param startTime
     * @param endTime
     * @return
     */
    Page<SensorRecordDocument> listByPage(Integer pageSize, Integer currentPage, String eui, String messageCode,
                                          String startTime, String endTime, String deviceCodes);


    /**
     * 拿到制造单元下所有采集设备数据
     *
     * @param lineId
     * @param startDate
     * @param endDate
     * @param currentPage
     * @param pageSize
     * @return
     */
    Page<SensorRecordExportEntity> getRecordListByOperationOrder(Integer lineId, String startDate, String endDate, Integer currentPage, Integer pageSize);

    /**
     * 导出制造单元下所有采集设备数据
     *
     * @param lineId
     * @param startDate
     * @param endDate
     * @param response
     * @param operationNumber
     * @param workOrderNumber
     * @param materialCode
     * @param materialName
     * @throws IOException
     */
    void exportSensorRecord(Integer lineId, String startDate, String endDate, HttpServletResponse response, String operationNumber, String workOrderNumber, String materialCode, String materialName) throws IOException;

    /**
     * 通过redis获取采集器上报的最新记录
     *
     * @param eui
     * @return
     */
    SensorRecordDocument getLatestRecordByRedis(String eui);

    /**
     * 通过设备编码查询最新一条记录
     *
     * @param deviceCode
     * @return
     */
    List<SensorRecordDocument> getLatestRecordByDeviceCode(String deviceCode);
}
