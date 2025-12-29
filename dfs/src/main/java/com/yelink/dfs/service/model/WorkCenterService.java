package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.dto.WorkCenterDeviceDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterEditDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterLineDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterRelevanceDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterRelevanceLineDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterSelectDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterTeamDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v2.model.dto.WorkCenterBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.WorkCenterQueryDTO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterDetailVO;
import com.yelink.dfs.open.v2.model.vo.WorkCenterSyncResultVO;
import com.yelink.dfscommon.dto.dfs.ProcedureDeviceVO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhengfu
 * @Date 2020-12-03 11:14
 */
public interface WorkCenterService extends IService<WorkCenterEntity> {

    /**
     * 获取工作中心列表
     *
     * @return
     */
    Page<WorkCenterEntity> list(WorkCenterSelectDTO dto);

    /**
     * 根据ids获取工作中心列表
     *
     * @return
     */
    List<WorkCenterEntity> listByIds(String ids);

    /**
     * 新增工作中心
     *
     * @param workCenterEntity
     */
    void add(WorkCenterEntity workCenterEntity);


    /**
     * 修改工作中心
     *
     * @param workCenterEditDTO
     */
    void edit(WorkCenterEditDTO workCenterEditDTO);


    /**
     * 删除工作中心
     *
     * @param id
     */
    void delete(Integer id);

    /**
     * 获取工作中心详情
     *
     * @param id
     * @return
     */
    WorkCenterEntity detail(Integer id);

    /**
     * 获取工作中心可选产线列表
     *
     * @param workCenterId
     * @return
     */
    List<WorkCenterLineDTO> listProductLine(Integer workCenterId);

    /**
     * 工作中心缓存
     *
     * @param id
     * @return
     */
    WorkCenterEntity detailByRedis(Integer id);

    /**
     * 获取工作中心可选关联设备列表
     *
     * @return
     */
    List<WorkCenterDeviceDTO> listDevice(Integer workCenterId);


    /**
     * 获取工作中心可选关联产线列表
     *
     * @return
     */
    List<WorkCenterRelevanceLineDTO> listRelevanceLine();

    List<SysTeamEntity> getRelevanceTeams(Integer id);

    List<ProductionLineEntity> getRelevanceLines(Integer id);

    /**
     * 根据id获取工作中心名称
     *
     * @param id
     * @return
     */
    String getNameById(Integer id);


    /**
     * 拿到工作中心绑定的制造单元列表
     *
     * @param id
     * @param isIsolation
     * @param username
     */
    List<ProductionLineEntity> listLineByCenterId(Integer id, Boolean isIsolation, String username, String craftProcedureIds);


    /**
     * 拿到工作中心绑定的班组列表
     *
     * @param id
     * @param isIsolation
     * @param username
     */
    List<SysTeamEntity> listTeamByCenterId(Integer id, Boolean isIsolation, String username);

    /**
     * 拿到工作中心绑定的设备列表
     *
     * @param id
     * @param isIsolation
     * @param username
     */
    List<DeviceEntity> listDeviceByCenterId(Integer id, Boolean isIsolation, String username, String craftProcedureIds);

    List<DeviceEntity> getRelevanceDevice(Integer id);

    /**
     * 获取工单可选关联设备资源
     *
     * @param id
     * @return
     */
    List<DeviceEntity> getRelevanceDeviceForWorkOrder(Integer id, String craftProcedureIds);


    /**
     * 获取工单可选关联制造单元资源
     *
     * @param id
     * @return
     */
    List<ProductionLineEntity> getRelevanceLineForWorkOrder(Integer id, String craftProcedureIds);

    /**
     * 获取工单可选关联班组资源
     *
     * @param id
     * @return
     */
    List<SysTeamEntity> getRelevanceTeamForWorkOrder(Integer id);

    /**
     * 根据编码获取工作中心
     *
     * @param code
     * @return
     */
    WorkCenterEntity getCenterByCode(String code);

    /**
     * 根据名称获取工作中心
     *
     * @param name
     * @return
     */
    WorkCenterEntity getCenterByName(String name);

    /**
     * 判断产线是否开启作业工单
     *
     * @param lineId
     * @return
     */
    Boolean isOperationByLineId(Integer lineId);

    /**
     * 判断工作中心为设备的模式下是否开启作业工单
     *
     * @param deviceId
     * @return
     */
    Boolean isOperationByDeviceId(Integer deviceId);

    /**
     * 判断工单是否开启作业工单
     *
     * @param workOrderId
     * @return
     */
    Boolean isOperationWorkOrder(Integer workOrderId);

    /**
     * 判断工单是否开启作业工单
     *
     * @param workCenterId
     * @return
     */
    Boolean isOperationWorkCenter(Integer workCenterId);

    /**
     * 根据工单id获取 工作中心关联班组人员
     *
     * @param workOrderId
     * @return
     */
    List<SysUserEntity> getUserListByWorkCenter(Integer workOrderId, String nickname, Integer teamId);

    /**
     * 根据工作中心id 获取生产基本单元列表
     *
     * @param workCenterId 工作中心id
     * @return 生产基本单元列表
     */
    WorkCenterEntity getWithBasicUnits(Integer workCenterId, String craftProcedureIds);

    /**
     * 查询工作中心类型及对应的实例类型树
     *
     * @param
     * @return
     */
    List<CommonType> getWorkCenterTree();

    /**
     * 导入
     *
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importData(MultipartFile file);

    /**
     * 根据工作中心查询关联的设备类型
     * 1、如果类型为班组，则查询关联资源为设备类型的数据
     * 2、如果类型为设备，则直接查询关联的设备类型
     *
     * @param
     * @return
     */
    List<ProcedureDeviceVO> getDeviceModelListByWorkCenter(String workCenterIds);

    /**
     * 获取工作中心可选的班组
     *
     * @return
     */
    List<WorkCenterTeamDTO> listTeam(Integer workCenterId);

    List<WorkCenterRelevanceDTO> listRelevanceResource(String relevanceType);

    /**
     * 查询工作中心详情
     *
     * @return
     */
    WorkCenterDetailVO detail(WorkCenterDetailQueryDTO dto);

    WorkCenterEntity getByIdCache(Serializable id);

    Page<WorkCenterDetailVO> getList2(WorkCenterQueryDTO dto);

    Map<Integer, AreaEntity> areaWorkCenterIdMap(Collection<Integer> workCenterIds);
    Map<Integer, WorkCenterEntity> deviceIdWorkCenterMap(Collection<Integer> deviceIds);

    /**
     * 批量新增工作中心
     * 注意：已存在的工作中心编码会返回失败信息
     *
     * @param dto 包含工作中心列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    WorkCenterBatchInsertResultVO batchInsertWorkCenters(WorkCenterBatchInsertDTO dto);

    /**
     * 批量更新工作中心
     * 注意：只更新已存在的工作中心编码，不存在的工作中心编码会返回失败信息
     *
     * @param dto 包含工作中心列表的更新DTO
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    WorkCenterBatchUpdateResultVO batchUpdateWorkCenters(WorkCenterBatchUpdateDTO dto);

    /**
     * 批量删除工作中心
     * 注意：删除前会进行完整的业务校验，删除失败会返回失败信息
     *
     * @param dto 包含工作中心编码列表的删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    WorkCenterBatchDeleteResultVO batchDeleteWorkCenters(WorkCenterDeleteDTO dto);

    /**
     * 同步工作中心
     *
     * @param dtos 需要同步的工作中心列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    WorkCenterSyncResultVO syncWorkCenters(List<WorkCenterInsertOrUpdateDTO> dtos);

    /**
     * 新增或更新工作中心
     *
     * @param entity 工作中心实体
     */
    void upsertWorkCenter(WorkCenterEntity entity);

    /**
     * 工作中心详情V2
     *
     * @param dto 详情查询DTO
     * @return 工作中心详情
     */
    WorkCenterDetailVO detailV2(WorkCenterDetailQueryDTO dto);
}
