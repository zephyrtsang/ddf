package com.yelink.dfs.service.alarm;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.target.OldTargetAlarmTypeEnum;
import com.yelink.dfs.entity.alarm.AlarmDefinitionEntity;
import com.yelink.dfs.entity.alarm.AlarmEntity;
import com.yelink.dfs.entity.alarm.dto.AlarmAddDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmAssignDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmDealDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmInsertDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmPageDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmUpdateDTO;
import com.yelink.dfs.entity.alarm.dto.AlarmVo;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerDetailVO;
import com.yelink.dfs.entity.alarm.dto.ExceptionManagerListDTO;
import com.yelink.dfs.entity.alarm.dto.PadAddAlarmDTO;
import com.yelink.dfs.entity.alarm.dto.PadUpdateAlarmDTO;
import com.yelink.dfs.entity.alarm.dto.PadUpdateAlarmExtendDTO;
import com.yelink.dfs.entity.common.TableEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.vo.TargetAlarmVO;
import com.yelink.dfs.entity.target.wrapper.VmTargetWrapper;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.alarm.dto.AlarmDTO;
import com.yelink.dfs.open.v1.alarm.dto.BatchRecoveryAlarmDTO;
import com.yelink.dfs.open.v1.alarm.dto.UpdateAlarmDTO;
import com.yelink.dfs.open.v2.alarm.dto.AlarmQueryDTO;
import com.yelink.dfscommon.entity.CommonType;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 10:59
 */
public interface AlarmService extends IService<AlarmEntity> {
    /**
     * 告警列表 applicationId
     */
    String ALARM_LIST_APPLICATION_ID = "new.yk.genieos.dfs.alarm.list";
    /**
     * 告警处理
     */
    String ALARM_HANDLE_APPLICATION_ID = "yelink-alarmHandle";

    /**
     * 获取'告警列表'服务号的 appId
     * @return '告警列表' appId
     */
    String getAlarmListAppId();

    /**
     * 获取默认小程序服务号url参数
     * @param alarm 告警
     * @return map
     */
    default Map<String, String> defaultUrlParam(AlarmEntity alarm) {
        HashMap<String, String> map = new HashMap<>(8);
        map.put("activeName", alarm.getAlarmClassifyCode());
        return map;
    }

    /**
     * 分页、模糊查询
     *
     * @param number
     * @param code
     * @param state
     * @param type
     * @param lineId
     * @param fid
     * @param modelType
     * @param current
     * @param size
     * @param deviceCode
     * @param alarmType
     * @return
     */
    Page<AlarmEntity> getList(String number, String code, String state, Integer type, Integer lineId, Integer fid,
                              String modelType, Integer current, Integer size, String deviceCode, String alarmType);

    /**
     * 告警处理
     *
     * @param entity
     */
    void deal(AlarmEntity entity);

    /**
     * 厂区指标告警
     *
     * @param vm
     */
    void dealAreaAlarm(VmTargetWrapper vm);

    /**
     * 车间指标告警
     *
     */
    void dealGridAlarm(VmTargetWrapper vm);

    /**
     * 产线指标告警
     *
     */
    void dealLineAlarm(VmTargetWrapper vm);

    /**
     * 工位指标告警
     *
     */
    void dealFacilityAlarm(VmTargetWrapper vm);

    /**
     * 设备指标告警
     *
     */
    void dealDeviceAlarm(VmTargetWrapper vm);

    /**
     * 工单指标告警
     */
    void dealWorkOrderAlarm(VmTargetWrapper vm);

    /**
     * 系统容量告警
     */
    void dealDiskCapacityAlarm(String alarmValue);

    /**
     * 处理抽象模型的告警
     */
    void dealAbstractModelAlarm(VmTargetWrapper vm);

    /**
     * 处理指定描述告警
     *
     * @param alarmDes
     */
    void dealDesAlarm(String alarmDes, OldTargetAlarmTypeEnum oldTargetAlarmTypeEnum, ModelSnapshot fobSnapshot);

    /**
     * 查询故障报警列表
     *
     * @param
     * @return
     */
    Page<AlarmEntity> getFaultAlarmList(String reportStartTime, String reportEndTime, String alarmDefinitionCode,
                                        String alarmCodeId, String alarmDes, Integer deviceId,
                                        Integer current, Integer size, Boolean isAlarmInProgress);

    /**
     * 处理设备自动上报的告警
     *
     * @param deviceEntity
     * @param alarmValue
     * @param eui
     * @param alarmDefinitionEntity
     */
    void dealDeviceAutoReportAlarm(DeviceEntity deviceEntity, String alarmValue, Date alarmReportTime, String eui, AlarmDefinitionEntity alarmDefinitionEntity);

    /**
     * 处理kafka设备对接时的告警信息
     *
     * @param
     * @return
     */
    void dealKafkaAlarm(String alarmValue, DeviceEntity deviceEntity);

    /**
     * 通过指标名+告警定义id获取未恢复的告警信息
     *
     * @param alarmDefinitionCode
     * @param targetName
     * @return
     */
    AlarmEntity getDetail(String alarmDefinitionCode, String targetName);

    /**
     * 通过告警聚合码获取未恢复的告警详情
     *
     * @param aggregateCode
     * @return
     */
    AlarmEntity getDetail(String aggregateCode);

    /**
     * 批量手动恢复告警
     *
     * @param list
     * @param username
     * @return
     */
    List<AlarmEntity> batchRecoveryAlarm(List<AlarmEntity> list, String username);

    /**
     * 获取告警的恢复类型
     *
     * @return
     */
    List<CommonType> getAlarmRecoveryTypes();


    /**
     * 分页查询的告警表
     *
     * @param dto 入参
     * @return 分页结果
     */
    Page<AlarmEntity> listByPage(AlarmPageDTO dto);


    /**
     * 获取告警ID
     *
     * @return
     */
    List<String> getAlarmId();

    /**
     * 告警列表批量导出
     *
     * @param alarmType
     * @param alarmCodeId
     * @param response
     */
    void exportAlarmList(String alarmType, String[] alarmCodeId, HttpServletResponse response) throws IOException;


    /**
     * 历史告警导出
     *
     * @param response
     * @param dto
     */
    void exportAlarmLists(HttpServletResponse response, AlarmPageDTO dto) throws IOException;


    /**
     * 修改指定处理人
     *
     * @param alarmEntity
     * @return
     */
    AlarmEntity updateByAlarmId(AlarmEntity alarmEntity);

    List<AlarmVo> getDeviceFaultAlarmList(Integer deviceId);

    void setNameAndTimeByList(List<AlarmEntity> list);


    /**
     * 告警分类的详情
     *
     * @param alarmId
     * @return
     */
    AlarmEntity getAlarmByCode(Integer alarmId);

    /**
     * 获取告警上报人(包含系统上报人)
     *
     * @return
     */
    List<SysUserEntity> getAlarmReportPersonnel();

    /**
     * 获取告警TOP8（日/周/月）
     *
     * @return
     */
    List<AlarmVo> getAlarmTopEight(Integer type, Integer deviceId);

    /**
     * 创建告警
     *
     * @param dto
     * @return
     */
    void add(AlarmAddDTO dto);

    /**
     * 兼容旧版本
     * @param alarmEntity
     */
    void add(AlarmEntity alarmEntity);

    /**
     * 查询未恢复/恢复告警
     *
     * @param workOrderNumber
     * @param alarmType
     * @return
     */
    AlarmEntity getEntityByWorkOrder(String workOrderNumber, String alarmType);

    /**
     * 通过工单获取告警
     *
     * @param orderNumbers
     * @return
     */
    List<AlarmEntity> getAlarmsByWorkOrders(List<String> orderNumbers);

    /**
     * pad新增告警
     *
     * @param entity
     */
    AlarmEntity addAlarmRecordAtPad(PadAddAlarmDTO entity);

    /**
     * pad编辑告警
     *
     * @param dto 入参
     */
    void editAlarmRecordAtPad(PadUpdateAlarmDTO dto);

    /**
     * pad编辑告警扩展字段
     * 为null则不更新
     *
     * @param dto 入参
     */
    void editEventRecordExtendAtPad(PadUpdateAlarmExtendDTO dto);

    /**
     * 根据告警Id进行查询数据
     *
     * @param alarmCodeId
     * @return
     */
    List<AlarmEntity> getAlarmByCodeId(String alarmCodeId);

    /**
     * 对告警的key进行处理（处理）
     *
     * @param expiredKey
     */
    void dealAlarmExpiredKey(String expiredKey);

    /**
     * 移动端获取所有告警
     *
     * @param dealName
     * @param current
     * @param size
     * @param alarmClassifyCode
     * @return
     */
    Page<AlarmEntity> getListForApp(String dealName, Integer current, Integer size, String alarmClassifyCode);

    /**
     * 告警设为开始处理状态
     *
     * @param alarmId
     * @param username
     * @return
     */
    AlarmEntity dealAlarm(Integer alarmId, String username);


    /**
     * 手动恢复告警
     *
     * @param alarmId
     * @param username
     * @return
     */
    AlarmEntity recoveryAlarm(Integer alarmId, String username);

    /**
     * 指定处理人
     *
     * @param alarmId
     * @param dealName
     * @param username
     * @return
     */
    AlarmEntity appointHandledBy(Integer alarmId, String dealName, String username);

    /**
     * 告警列表（对外接口）
     *
     * @param dto
     * @return
     */
    Page<AlarmEntity> alarmOpenList(AlarmDTO dto);

    /**
     * 通过设备ID查询告警
     *
     * @param deviceId
     * @return
     */
    List<AlarmEntity> getAlarmListByDeviceId(Integer deviceId);

    /**
     * 批量指定并通知处理人
     *
     * @param
     * @return
     */
    void batchAppointHandledBy(List<Integer> alarmIds, String dealName, String username);

    /**
     * 判断历史告警是否存在指定处理人(true -存在  false-不存在)
     *
     * @param
     * @return
     */
    Boolean judgeAppointHandledBy(List<Integer> alarmIds);


    /**
     * 异常管理：小程序（单报工，订单报工，扫码报工）添加告警
     * @param dto 入参
     */
    AlarmEntity addByExceptionManager(AlarmInsertDTO dto);
    /**
     * 异常管理：更新告警
     * @param dto 入参
     */
    void updateByExceptionManager(AlarmUpdateDTO dto);

    /**
     * 异常明细
     * @param id 告警id
     * @return 明细
     */
    ExceptionManagerDetailVO exceptionDetail(Integer id);

    /**
     * 异常管理：列表
     * @param dto 入参
     * @return 异常管列表
     */
    List<ExceptionManagerDetailVO> listByExceptionManager(ExceptionManagerListDTO dto);

    /**
     * 异常管理：列表
     * @param dto 入参
     * @return 异常管列表
     */
    Page<ExceptionManagerDetailVO> pageByExceptionManager(ExceptionManagerListDTO dto);


    /**
     * 异常管理：处理告警
     * @param dto 处理入参
     */
    void dealByExceptionManager(AlarmDealDTO dto);

    /**
     * 异常管理：指派告警
     * @param dto 指派入参
     */
    void assignByExceptionManager(AlarmAssignDTO dto);

    void handDeviceAlarm(DeviceEntity device, Integer state, WorkOrderEntity lastWorkOrder);

    void dealAlarm(TargetModelEntity targetModel, TargetAlarmVO targetAlarm, Map<String, Object> targetData, String aggregateCode, Map<String, TableEntity> fileCodeMap);

    void batchRecoveryAlarm2(BatchRecoveryAlarmDTO dto);

    Page<ExceptionManagerDetailVO> exceptionList(AlarmQueryDTO dto);

    List<Integer> batchAddExceptions(List<AlarmInsertDTO> list);

    void batchUpdateExceptions(List<AlarmUpdateDTO> list);

    void updateAlarm(UpdateAlarmDTO dto);
    void showStateAndName(Collection<AlarmEntity> alarms);
}
