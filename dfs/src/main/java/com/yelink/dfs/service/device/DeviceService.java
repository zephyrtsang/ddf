package com.yelink.dfs.service.device;

import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.CommonState;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceExportReq;
import com.yelink.dfs.entity.device.dto.DeviceGroupTypeDTO;
import com.yelink.dfs.entity.device.dto.DeviceImportExcelDTO;
import com.yelink.dfs.entity.device.dto.DeviceScreen;
import com.yelink.dfs.entity.device.dto.DeviceSelectDTO;
import com.yelink.dfs.entity.device.dto.DeviceStateOverviewDTO;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.device.dto.RecordDeviceDayRunVO;
import com.yelink.dfs.entity.energy.manage.DeviceTimePeriodEnergyConsumptionEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.DeviceOperationOrderDTO;
import com.yelink.dfs.entity.screen.dto.DeviceStopDTO;
import com.yelink.dfs.entity.screen.vo.DeviceDataStatisticsVO;
import com.yelink.dfs.entity.screen.vo.DeviceEnergyConsumptionVO;
import com.yelink.dfs.entity.screen.vo.DeviceScreenInfoVO;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.dto.BatchAndTargetValDTO;
import com.yelink.dfs.entity.target.dto.DeviceTargetMonitorDTO;
import com.yelink.dfs.entity.target.dto.EquipmentAnalysisDTO;
import com.yelink.dfs.entity.target.dto.LinkageToYangzjDTO;
import com.yelink.dfs.entity.target.dto.ManualTargetAnalysisDTO;
import com.yelink.dfs.entity.target.dto.MaterialAndBatchDTO;
import com.yelink.dfs.entity.target.dto.TargetDiagramDTO;
import com.yelink.dfs.entity.target.metrics.MetricsDeviceOeeEntity;
import com.yelink.dfs.entity.target.record.RecordDeviceDayRunEntity;
import com.yelink.dfs.open.v1.device.dto.DeviceDTO;
import com.yelink.dfs.open.v2.model.vo.DeviceDetailVO;
import com.yelink.dfs.open.v2.model.dto.DeviceBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.DeviceQueryDTO;
import com.yelink.dfs.open.v2.model.vo.DeviceBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.DeviceVO;
import com.yelink.dfscommon.dto.DeviceReqDTO;
import com.yelink.dfscommon.dto.DeviceTimePeriodEnergyConsumptionDTO;
import com.yelink.dfscommon.dto.ElectronicRackDTO;
import com.yelink.dfscommon.dto.StateEnumDTO;
import com.yelink.dfscommon.dto.TimePeriodEnergyConsumptionDTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.PreviewTemplateEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.vo.DeviceStateCountVO;
import com.yelink.dfscommon.vo.DeviceStateTimeVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 14:52
 */
public interface DeviceService extends IService<DeviceEntity> {
    /**
     * 获取设备类型
     *
     * @return
     */
    List<CommonType> getDeviceType();

    /**
     * 获取设备列表
     *
     * @return
     */
    Page<DeviceEntity> listByPage(DeviceSelectDTO dto);

    void showName(List<DeviceEntity> list);

    /**
     * 添加设备
     *
     * @param deviceEntity
     * @throws Exception
     */
    DeviceEntity saveEntity(DeviceEntity deviceEntity);

    /**
     * 修改设备
     *
     * @param deviceEntity
     * @throws Exception
     */
    void updateEntity(DeviceEntity deviceEntity);

    /**
     * 通过设备号获取
     *
     * @param deviceCode
     * @return
     */
    DeviceEntity getByDeviceCode(String deviceCode);

    /**
     * 获取车间下设备信息
     *
     * @param gid     车间id
     * @param current 当前页
     * @param size    当前页数
     * @return
     */
    Page<DeviceEntity> deviceByGid(String gid, Integer current, Integer size);

    /**
     * 获取产线下所有设备信息
     *
     * @param productionLineId 产线id
     * @return
     */
    List<DeviceEntity> deviceByLineId(Integer productionLineId);

    /**
     * 绑定传感器
     *
     * @param euis     绑定的传感器eui
     * @param deviceId 设备ID
     */
    void bindSensor(String euis, Integer deviceId);

    List<SensorEntity> getSensorList();

    DeviceEntity getEntityById(Integer id);

    /**
     * 查询设备模型id
     *
     * @param deviceId
     * @return
     */
    Integer getModelByDeviceId(Integer deviceId);

    /**
     * 通过缓存获取设备
     *
     * @param deviceId
     * @return
     */
    DeviceEntity getDeviceByRedis(Integer deviceId);

    /**
     * 设备大屏
     *
     * @return
     */
    List<DeviceScreen> screen();

    /**
     * 设备指标曲线
     *
     * @param deviceId
     * @param start
     * @param end
     * @return
     */
    JSONObject curve(Integer deviceId, Date start, Date end);

    /**
     * 获取产线的所有设备
     *
     * @param lineId
     * @return
     */
    List<DeviceEntity> getAllDevicesInLine(Integer lineId);


    /**
     * 获取某个设备所有指标记录
     *
     * @param deviceId
     * @param targetName
     * @return
     */
    TargetDiagramDTO getTargetDiagram(Integer deviceId, String targetName, Integer modelId);

    /**
     * 获取所有周期
     *
     * @return
     */
    List<CommonState> getAllCycle();


    /**
     * 设置指标监控
     *
     * @param entity
     * @return
     */
    DeviceEntity setDisplayById(DeviceEntity entity);


    /**
     * 获取某个设备的指标名信息（生产数据&设备管理数据）
     *
     * @param deviceId
     * @param targetType
     * @return
     */
    List<TargetDictEntity> getShowTargetId(Integer deviceId, Integer targetType);

    /**
     * 通过设备编号获工单列表
     *
     * @param deviceCode
     * @return
     */
    List<WorkOrderEntity> getWorkOrdersByDeviceCode(String deviceCode);


    /**
     * 获取指标参考值、最大值、最小值、平均值、指标相对应的记录
     *
     * @param targetName
     * @return
     */
    TargetDiagramDTO getSpecifyValues(List<IndicatorEntityDTO> list, String targetName, Integer deviceId, Integer modelId);

    /**
     * 通过fids获取设备
     *
     * @param fids
     * @return
     */
    List<DeviceEntity> getDevicesByFids(List<Integer> fids);

    /**
     * 设备分析（设备详情tab）
     *
     * @param deviceId
     * @param targetName
     * @param startDate
     * @param endDate
     * @param batch
     * @param cycle
     * @return
     */
    EquipmentAnalysisDTO getMoreTargetDiagram(Integer deviceId, String targetName,
                                              String startDate, String endDate, String batch, Integer cycle, Integer modelId);

    /**
     * 获取产品对应的批次信息
     *
     * @param deviceId
     * @return
     */
    List<MaterialAndBatchDTO> getMaterialAndBatch(Integer deviceId);

    /**
     * 获取设置的监控指标
     *
     * @param deviceId
     * @return
     */
    List<TargetDictEntity> getTargetSetIds(Integer deviceId, Integer targetType);

    /**
     * 更新某个设备的所有指标记录的批次号
     *
     * @param entity
     */
    void updateTargetBatch(RecordDeviceDayRunEntity entity);

    /**
     * 删除某个设备的所有指标记录的批次号
     *
     * @param entity
     */
    void deleteTargetBatch(RecordDeviceDayRunEntity entity);

    /**
     * 获取灯检设备-指标TV1~TV9-时间近7条数据
     *
     * @param
     * @return
     */
    //Map<String, List<IndicatorEntityDTO>> getLampTvOneToTvNineDataAboutTime(Integer deviceId);

    /**
     * 获取灯检设备-指标TV1~TV9-批次近5条数据
     *
     * @param
     * @return
     */
    //Map<String, List<IndicatorEntityDTO>> getLampTvOneToTvNineDataAboutWorkOrder(Integer deviceId);

    /**
     * 通过产线和账号查询设备
     *
     * @param instanceId
     * @param username
     * @return
     */
    List<DeviceEntity> deviceByLineIdAndUsername(Integer instanceId, String username, String type);

    /**
     * 删除设备及关联关系
     *
     * @param id
     */
    void delete(Integer id);

    /**
     * 获取同一设备类型的设备列表
     *
     * @param modelId
     * @return
     */
    List<DeviceEntity> getListByModelId(Integer modelId);

    /**
     * 获取设备相关参考值
     */
    TargetDiagramDTO getTargetThreshold(List<IndicatorEntityDTO> list, String targetName, Integer instanceId);

    /**
     * 设备上报/手工上报状态，更新设备运行记录表(扬子江)
     *
     * @return
     */
    void updateRunRecordTableByReport(Integer deviceId, Integer state, String username);

    /**
     * 获取设备运行记录的开始/停止时间列表
     *
     * @param
     * @return
     */
    List<RecordDeviceDayRunVO> getRunRecordTimeByDeviceId(Integer deviceId);


    /**
     * 产线联动（同一类设备下得指标数据对比）
     *
     * @return
     */
    LinkageToYangzjDTO getLinkageList(Integer device);


    /**
     * 设备分析（手动采集指标）
     *
     * @param deviceId
     * @param targetName
     * @param startDate
     * @param endDate
     * @return
     */
    ManualTargetAnalysisDTO getManualTarget(Integer deviceId, String targetName, String startDate, String endDate);

    /**
     * 获取设备状态
     *
     * @return
     */
    List<StateEnumDTO> getDeviceStatusList();

    /**
     * 查询设备相关工单信息
     *
     * @param deviceId
     * @param startDate
     * @param endDate
     * @return
     */
    //DeviceOrdersRespDTO getWorkOrderInfo(String deviceId, String startDate, String endDate);

    /**
     * 通过产线获取设备的当天故障次数,停机时长列表
     *
     * @param productionLineId
     * @return
     */
    List<DeviceStopDTO> getDevicesStopAndTimes(Integer productionLineId);

    /**
     * 通过产线获取指定时间内设备的故障次数,停机时长列表
     *
     * @param productionLineId
     * @param start
     * @param end
     * @return
     */
    List<DeviceStopDTO> getDeviceStopDtos(Integer productionLineId, Date start, Date end);


    /**
     * 获去eui绑定设备
     *
     * @param eui
     * @return
     */
    List<DeviceEntity> getDeviceByEui(String eui);

    /**
     * 获取车间下所有设备的oee
     *
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    List<DeviceScreenInfoVO> getDeviceOeeByGid(Integer gid, String startDate, String endDate) throws ParseException;

    /**
     * 获取车间下所有设备的时间效率
     *
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    List<DeviceScreenInfoVO> getDeviceTimeEfficiencyByGid(Integer gid, String startDate, String endDate) throws ParseException;

    /**
     * 获取车间下所有设备的合格率
     *
     * @param gid
     * @param startDate
     * @param endDate
     * @return
     */
    List<DeviceScreenInfoVO> getDeviceYieldByGid(Integer gid, String startDate, String endDate) throws ParseException;

    /**
     * 获取性能效率
     *
     * @param gid       产线组即车间
     * @param startDate 时段统计,开始时间 yyyy-MM-dd
     * @param endDate   时段统计,结束时间 yyyy-MM-dd
     * @return List<DevicePerformanceEfficiencyVO>
     */
    List<DeviceScreenInfoVO> getPerformanceEfficiency(Integer gid, String startDate, String endDate) throws ParseException;

    /**
     * 设备能耗信息
     *
     * @param gid       产线组即车间
     * @param startDate 时段统计,开始时间 yyyy-MM-dd
     * @param endDate   时段统计,结束时间 yyyy-MM-dd
     * @return List<DeviceEnergyConsumptionVO>
     */
    List<DeviceEnergyConsumptionVO> getEnergyConsumptionByGid(Integer gid, String startDate, String endDate);

    /**
     * 查询设备列表（对外接口）
     *
     * @param dto
     * @return
     */
    Page<DeviceEntity> deviceOpenList(DeviceDTO dto);

    /**
     * 设备状态总览 ：设备总数、运行中、待机中、已停机、维修中  计算得到=》合格率、设备开机率、设备故障率
     *
     * @param gridId
     * @return
     */
    DeviceDataStatisticsVO todayDataAnalysis(Integer gridId);

    /**
     * 设备总数、运行中、待机中、已停机、维修中
     *
     * @param dto
     * @return
     */
    DeviceStateCountVO getDeviceStateCount(DeviceReqDTO dto);

    /**
     * 通过设备编码查询
     *
     * @param deviceCodes
     * @return
     */
    List<DeviceEntity> getByDeviceCodes(String deviceCodes);

    /**
     * 更新设备的维修状态
     *
     * @param deviceCode
     * @param maintenanceState
     * @return
     */
    Boolean updateMaintenanceState(String deviceCode, Boolean maintenanceState);

    /**
     * 设备oee列表
     *
     * @param deviceIds
     * @param targetParams
     * @return
     */
    List<MetricsDeviceOeeEntity> getDeviceOeeList(List<Integer> deviceIds, String targetParams);

    /**
     * 获取设备各状态时长
     *
     * @param deviceId
     * @return
     */
    DeviceStateTimeVO getTodayDeviceStateTime(Integer deviceId, String targetParams);

    /**
     * 获取这段时间内设备的每天按时段能耗记录
     *
     * @param deviceIds
     * @param start
     * @param end
     * @param targetParams
     * @return
     */
    List<DeviceTimePeriodEnergyConsumptionEntity> listDeviceTimePeriodEnergyConsumption(List<Integer> deviceIds, Date start, Date end, String targetParams);

    /**
     * 获取设备各状态时长列表
     *
     * @param deviceId
     * @param targetParams
     * @return
     */
    DeviceStateTimeVO getDeviceStateTimeList(Integer deviceId, String targetParams, Date startDate, Date endDate);

    /**
     * 生产作业小程序：
     * 获取生产设备对应的产线，产线对应的作业工单信息（生效、投产、挂起、今日完成，按照计划开始时间的先后顺序）
     *
     * @param deviceCode 设备编码
     * @return 作业工单信息
     */
    DeviceOperationOrderDTO getOperationOrderList(String deviceCode, String state);

    /**
     * 用气能耗列表
     *
     * @param dto
     * @return
     */
    List<DeviceTimePeriodEnergyConsumptionDTO> getGasConsumption(TimePeriodEnergyConsumptionDTO dto);

    /**
     * 获取指标详细列表
     *
     * @param deviceId
     * @param targetName
     * @param startDate
     * @param endDate
     * @param cycle
     * @return
     */
    BatchAndTargetValDTO getTargetDetailsList(Integer deviceId, String targetName, String startDate, String endDate, Integer cycle);

    /**
     * 通过工作中心查询设备列表
     *
     * @param workCenterId
     * @param deviceName
     * @return
     */
    List<DeviceEntity> getListByLineModelId(Integer workCenterId, String deviceName);

    /**
     * 根据班组查询设备列表
     *
     * @param workCenterId
     * @param deviceName
     * @return
     */
    List<DeviceEntity> getListByWorkCenter(Integer workCenterId, String deviceName);

    ResponseData getIotProductList(Integer functionType, String deviceCode, Integer modelId);

    /**
     * 通过eui获取productKey
     *
     * @param functionType
     * @param euis
     * @return
     */
    ResponseData getProductKeyByEuis(Integer functionType, String euis);

    /**
     * 电子料架点灯功能
     *
     * @param electronicRackDTO
     * @return
     */
    Boolean sendCommand(ElectronicRackDTO electronicRackDTO);

    /**
     * 绑定传感器
     *
     * @param deviceId
     * @param euis
     */
    void openBindSensor(Integer deviceId, String euis);

    /**
     * 解绑传感器
     *
     * @param deviceId
     * @param euis
     */
    void openUnBindSensor(Integer deviceId, String euis);

    /**
     * 按设备类型分组
     *
     * @return
     */
    List<DeviceGroupTypeDTO> listGroupByType();

    /**
     * 设备List 弹窗过滤
     *
     * @param size
     * @param current
     * @param deviceModelId
     * @param deviceCode
     * @param typeCode
     * @param deviceName
     * @return
     */
    Page<DeviceEntity> listForPopover(int size, int current, String deviceModelId, String deviceCode, String typeCode, String deviceName);

    /**
     * 获取设备运行状态记录和统计：运行、待机、停机、空闲
     *
     * @param deviceId
     * @return
     */
    ResponseData getDeviceWorkState(Integer deviceId);

    /**
     * 导入前校验
     *
     * @param file
     * @return
     */
    PreviewTemplateEntity analysisImport(MultipartFile file);

    /**
     * 导入
     *
     * @param importList
     * @param username
     * @return
     */
    Boolean importList(List<DeviceImportExcelDTO> importList, String username);

    /**
     * 下载导入模板
     *
     * @return
     * @throws IOException
     */
    byte[] downloadImportTemplate() throws IOException;

    /**
     * 导出任务
     *
     * @param dto
     * @param username
     * @return
     */
    Long exportTask(DeviceSelectDTO dto, String username);

    /**
     * 导出详情列表
     *
     * @param current
     * @param size
     * @return
     */
    IPage<ExcelTask> taskPage(Integer current, Integer size);

    /**
     * 导出详情
     *
     * @param taskId
     * @return
     */
    ExcelTask taskById(Long taskId);

    /**
     * 通过设备id获取设备参数列表
     *
     * @param deviceId 设备id
     * @return
     */
    DeviceTargetMonitorDTO getParameterListByDeviceId(Integer deviceId);

    /**
     * 分页获取设备运行状态
     *
     * @param dto
     * @return
     */
    Page<DeviceEntity> getRecordDeviceDayRunList(DeviceSelectDTO dto);

    /**
     * 设备运行状态总览
     *
     * @return
     */
    DeviceStateOverviewDTO getDeviceStatusOverview();

    /**
     * 设备的excel导入
     *
     * @param file 文件
     */
    void excelImport(MultipartFile file);

    /**
     * 设备标签打印
     *
     * @param selectDTO 查询条件
     * @return
     */
    PrintDTO print(DeviceSelectDTO selectDTO);

    Map<String, String> getDeviceCodeNameMap(List<String> deviceCodes);

    Map<Integer, DeviceEntity> getIdMap(List<Integer> ids);

    ExcelLogVO importData(MultipartFile file);

    void uploadListExportTemplate(MultipartFile file, String username)throws IOException;

    Page<DeviceVO> getList2(DeviceQueryDTO dto);

    /**
     * 获取设备详情VO列表
     * 根据queryAddition参数查询相应的附加信息
     *
     * @param queryAddition 附加查询参数列表
     * @param deviceEntities 设备实体列表
     * @return 设备详情VO列表
     */
    List<DeviceDetailVO> getDeviceDetailVOS(List<String> queryAddition, List<DeviceEntity> deviceEntities);

    /**
     * 批量新增设备
     * 注意：已存在的设备编码会返回失败信息
     *
     * @param dto 包含设备列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    DeviceBatchInsertResultVO batchInsertDevices(DeviceBatchInsertDTO dto);

    /**
     * 批量更新设备
     * 注意：只更新已存在的设备编码，不存在的设备编码会返回失败信息
     *
     * @param dto 包含设备列表的更新DTO
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    DeviceBatchUpdateResultVO batchUpdateDevices(DeviceBatchUpdateDTO dto);

    /**
     * 批量删除设备
     * 注意：删除前会进行完整的业务校验，删除失败会返回失败信息
     *
     * @param dto 包含设备编码列表的删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    DeviceBatchDeleteResultVO batchDeleteDevices(DeviceDeleteDTO dto);

    /**
     * 同步设备
     *
     * @param dtos 需要同步的设备列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    DeviceSyncResultVO syncDevices(List<DeviceInsertOrUpdateDTO> dtos);

    /**
     * 新增或更新设备
     *
     * @param entity 设备实体
     */
    void upsertDevice(DeviceEntity entity);

    /**
     * 设备详情
     *
     * @param dto 详情查询DTO
     * @return 设备详情
     */
    DeviceVO detailV2(DeviceDetailQueryDTO dto);

    Long exportTaskV2(DeviceExportReq deviceExportReq, String username);
}
