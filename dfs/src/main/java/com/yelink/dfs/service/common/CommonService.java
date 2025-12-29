package com.yelink.dfs.service.common;

import com.asyncexcel.core.exporter.ExportContext;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.target.record.RecordLineDayUnionEntity;
import com.yelink.dfs.entity.target.record.dto.LineOeeDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 公共方法
 *
 * @author zengzhengfu
 * @Date 2021-03-03 15:47
 */
public interface CommonService {


    /**
     * 更新工位每天的记录
     *
     * @param dayUnionEntity
     */
//    void updateFacDayUnion(RecordFacilityDayUnionEntity dayUnionEntity);

    /**
     * 更新产线每天的记录
     *
     * @param dayUnionEntity
     */
    void updateLineDayUnion(RecordLineDayUnionEntity dayUnionEntity);

    /**
     * 根据记录时间保存oee
     *
     * @param dayUnionEntity
     * @param recordDate
     */
    void updateLineDayUnionByRecordDate(RecordLineDayUnionEntity dayUnionEntity, Date recordDate);

    /**
     * 获取最后一个工位
     *
     * @param lineEntity
     * @return
     */
    List<FacilitiesEntity> getLastFacilities(ProductionLineEntity lineEntity);

    /**
     * 获取与该产线绑定同一个计数器的其他产线id集合
     *
     * @param lineId
     * @return
     */
    Set<Integer> getOtherLineId(Integer lineId);

    /**
     * 设备指标公共处理方法
     *
     * @param entity
     * @param key
     */
    void dealTarget(DeviceEntity entity, String key);

    /**
     * 获取计数器或者带有计数功能的采集器
     *
     * @param fid
     * @return
     */
    FacSensorEntity getCounterFacSensor(Integer fid, String type);

    /**
     * 生成记录及判断告警
     *
     * @param entity
     * @param targetModel
     * @param deviceId
     * @param map
     */
    //void genRecordAndAlarm(DeviceEntity entity, TargetModelEntity targetModel, Integer deviceId, Map<String, String> map);

    /**
     * 通过计数器获取不合格量
     *
     * @param targetModel
     * @param facSensorEntity
     * @param productionLineId
     * @param count
     * @param startDate
     * @param endDate
     * @return
     */
    /*Double getUnqualifiedByCounter(TargetModelEntity targetModel, FacSensorEntity facSensorEntity, Integer productionLineId,
                                   Double count, Date startDate, Date endDate);*/

    /**
     * 获取产线特定检测工位
     *
     * @param productionLineId
     * @return
     */
    List<FacilitiesEntity> getDetection(Integer productionLineId);

    /**
     * 通过产线获取计数器
     *
     * @param lineEntity
     * @param start
     * @param end
     * @return
     */
    Double getAutoCountByLine(ProductionLineEntity lineEntity, Date start, Date end);

    /**
     * 计算产线OEE
     *
     * @param lines
     * @return
     */
    List<LineOeeDTO> getLineOee(List<ProductionLineEntity> lines, Date date);

    /**
     * 获取工位
     *
     * @param
     * @return
     */
    Integer getFidWhichBindSensor(JsonObjectEntity jsonDataEntity, String workOrderNum);

    /**
     * 获取设备指标最新值
     *
     * @param deviceId
     * @param targetEname
     * @return
     */
    IndicatorEntityDTO getLatestTargetValue(Integer deviceId, String targetEname);

    /**
     * 通过作业工单获取指定日期产量
     *
     * @param recordDate
     * @param lineId
     * @return
     */
//    List<RecordWorkOrderLineDayCountEntity> getWorkOrderDayCountListByOperation(Date recordDate, Integer lineId);

    /**
     * 获取产能
     *
     * @param materialCode
     * @return
     */
    Double getStandardCapacity(String resourceType, Integer resourceId, String materialCode);

    /**
     * 获取指定产线记录点（计数器点）至当前时间的数量
     *
     * @param line
     * @param start
     * @param end
     * @param recordId
     * @param type
     * @return
     */
    Double getAutoCountByLineAccumulation(ProductionLineEntity line, Date start, Date end, Integer recordId, String type);

    /**
     * 累计方式计算投入数
     *
     * @param lineId
     * @param start
     * @param end
     * @param recordId
     * @param type
     * @return
     */
    Double getInputAutoCountByLineAccumulation(Integer lineId, Date start, Date end, Integer recordId, String type);

    void dealCommonTarget(DeviceEntity entity, String key);

    /**
     * 生成指标
     *
     * @param sensorValueTemplates
     * @param entity
     * @param date                 实时生成指标采用iot时间
     */
    void dealTargetData(List<SensorValueTemplate> sensorValueTemplates, DeviceEntity entity, Date date);

    /**
     * 该方法供报工时更新历史oee使用
     * 代码重复，不方便抽取，注意LineOeeImpl方法的修改
     *
     * @param lineOees
     * @param begin
     * @param end
     * @param lineMap
     */
    void updateOee(List<LineOeeDTO> lineOees, Date begin, Date end, Map<Integer, Integer> lineMap);

    /**
     * 增加工单投入数
     *
     * @param eui
     * @param currentCountId
     * @param count
     * @param workOrderNumber
     * @param inputRecordId
     */
    void dealInput(String eui, Integer currentCountId, double count, String workOrderNumber, Integer inputRecordId);

    /**
     * 获取指定时间之前的一条数据
     *
     * @param todayBeginTime
     * @param deviceId
     * @param fieldName
     * @return
     */
    Double getLastRecordBeforeToday(Date todayBeginTime, Integer deviceId, String fieldName);

    /**
     * 初始化异步excel内容
     *
     * @param cleanSheetNames 需要清空的sheet的名称,多个逗号分割（注意：是清空模板中的Sheet内容）
     * @param
     * @return
     */
    void initExcelContext(Integer templateId, String templateSheetName, String cleanSheetNames, ExportContext context, Class<?> clazz, String fullPathCode);

    void initExcelContext(Integer templateId, String templateSheetName, String cleanSheetNames, ExportContext context, List<List<String>> head, String fullPathCode);

    void initExcelContext(String templateFileUrl, String templateSheetName, String cleanSheetNames, ExportContext context, Class<?> clazz, String fullPathCode);

    void initExcelContext(String templateFileUrl, String templateSheetName, String cleanSheetNames, ExportContext context, List<List<String>> head, String fullPathCode);

    /**
     * 设置进度条异常消息
     *
     * @param
     * @return
     */
    ImportProgressDTO getImportProgressDTO(String redisKey, Exception e);


    /**
     * 更新进度
     *
     * @param progressKey
     * @param process     进度,小数
     * @param message     提示信息
     */
    void updateProgress(String progressKey, Double process, String message);

    /**
     * 获取下推进度
     *
     * @param importProgressKey
     * @return
     */
    ImportProgressDTO getProgress(String importProgressKey);

    /**
     * 记录日志
     *
     * @param logMsg 日志信息
     * @return
     */
    void recordLog(String username, String logMsg);

    /**
     * 异常结果处理
     *
     * @param importProcessKey
     * @param e
     */
    void importProgressException(String importProcessKey, Exception e);


    /**
     * 释放锁
     *
     * @param pushOrderNumbers 下推单据号
     * @param lockKeyPrefix    下推单据的lockKey前缀
     * @param username         用户名
     */
    void releaseLock(List<String> pushOrderNumbers, String lockKeyPrefix, String username);


    /**
     * 初始化进度，获取锁（给单加锁,同一个单，在没有下推完成之前，不能多次下推）
     *
     * @param progressKey   进度锁
     * @param orderNumbers  操作的单据号
     * @param lockKeyPrefix 操作单据的lockKey前缀
     * @param timeout       缓存时间
     * @param timeUnit      缓存时间
     * @param username      用户名, 对用户也要加锁
     */
    void initLockProgress(String progressKey, List<String> orderNumbers, String lockKeyPrefix, int timeout, TimeUnit timeUnit, String username);

    /**
     * 检查编码规则是否可用，如果被占用则更新进度告诉用户排队等待（非阻塞）
     *
     * @param ruleId      编码规则ID
     * @param username    用户名
     * @param progressKey 进度key
     * @return true-可以使用，false-需要排队等待
     */
    boolean checkAndAcquireNumberRule(Integer ruleId, String username, String progressKey);

    /**
     * 等待并获取编码规则锁（阻塞等待最多10分钟）
     *
     * @param ruleId      编码规则ID
     * @param progressKey 进度key
     * @return true-获取成功，false-等待超时
     */
    boolean waitAndAcquireNumberRule(Integer ruleId, String progressKey);

    /**
     * 释放编码规则锁
     *
     * @param ruleId 编码规则ID
     */
    void releaseNumberRuleLock(Integer ruleId);
}
