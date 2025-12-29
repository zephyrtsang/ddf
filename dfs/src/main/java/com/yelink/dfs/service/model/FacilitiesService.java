package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.FacSensorEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.FacCountVo;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v2.model.dto.FacilitiesBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesDeleteDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.FacilitiesQueryDTO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.FacilitiesVO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:05
 */
public interface FacilitiesService extends IService<FacilitiesEntity> {


    /**
     * 查询列表
     *
     * @param current
     * @param size
     * @param name
     * @param type
     * @param fcode
     * @param orderBy
     * @param fullModelName
     * @return
     */
    Page<FacilitiesEntity> getList(Integer current, Integer size, String name, String type, String fcode, String lineId,
                                   String orderBy, String modelName, String fullModelName);


    /**
     * 添加设施
     *
     * @param entity
     * @param type
     */
    void addFacilities(FacilitiesEntity entity, String type);

    /**
     * 更新设施
     *
     * @param entity
     */
    void updateFacilities(FacilitiesEntity entity);

    /**
     * 查询详情
     *
     * @return
     */
    FacilitiesEntity detail(Integer fid);


    /**
     * 设施绑定传感器
     *
     * @param fid
     * @param euis
     */
    void bind(Integer fid, String euis);

    /**
     * 设施绑定传感器回显
     *
     * @param fid
     */
    List<FacSensorEntity> bindDetail(Integer fid);


    /**
     * 删除设施
     *
     * @param fid
     */
    FacilitiesEntity deleteFac(Integer fid);


    /**
     * 查询工位下的传感器
     *
     * @param fid
     * @param pageSize
     * @param currentPage
     * @return
     */
    Page<SensorEntity> sensorlistByPage(int fid, int pageSize, int currentPage);

    /**
     * 工位看板--查询车间、产线下所有工位
     *
     * @param type
     * @param id
     * @return
     */
//    List<ProductionLineEntity> getFacilities(String type, String id);

    /**
     * 通过产线查询工位信息
     *
     * @param lineId
     * @return
     */
    List<FacilitiesEntity> getByLineId(Integer lineId);

    /**
     * 查询所有工位信息
     *
     * @return
     */
    List<FacilitiesEntity> getAll();

    String getNameById(Integer fid);

    /**
     * 导出excel
     *
     * @param
     * @return
     */
    void exportExcel(HttpServletResponse response);

    /**
     * 开启工单前查询工位
     * 前端回传选中工位，以该工位计数作为产线产量来源
     *
     * @param fids
     * @param lineId
     */
    void outputSource(String fids, Integer lineId);

    /**
     * 获取工位下的负责人
     *
     * @param fid
     * @return
     */
    List<String> getFacDirector(Integer fid);

    /**
     * 查询工位下某个工单的投入量、损耗量、待投量
     *
     * @param
     * @return
     */
    FacCountVo getFacCountByWorkOrder(String workOrderNum, Integer fid);

    /**
     * 获取绑定计数器的工位列表
     *
     * @param
     * @return
     */
    List<FacilitiesEntity> getBindCounterFacList();

    /**
     * 上报工位报损
     *
     * @param
     * @return
     */
    Double reportFacLoss(String workOrderNum, Integer fid, Double newAddQuantity);

    /**
     * 获取工位报损数
     *
     * @param
     * @return
     */
    Double getFacLoss(String workOrderNum, Integer fid);


    List<SysUserEntity> getFacPersonnel(Integer fid);

    /**
     * 根据eui查找所有绑定工位
     *
     * @param eui
     * @return
     */
    FacilitiesEntity getFacByEui(String eui);

    /**
     * 根据用户查询工位
     *
     * @param username
     * @return
     */
    List<FacilitiesEntity> getFacilitiesByUser(String username);

    /**
     * 显示名称
     * @param records
     */
    void showName(List<FacilitiesEntity> records);


    /**
     * 获取所有的工位
     *
     * @return
     */
    List<FacilitiesEntity> getAllFac();

    /**
     * 通过多个工位id查询所有的工位对象
     *
     * @param facIds
     * @return
     */
    List<FacilitiesEntity> getFacListByFacIds(String facIds);

    /**
     * 通过产线查选所有工位id
     *
     * @param lineId
     * @return
     */
    List<Integer> getFidsByLineId(Integer lineId);

    /**
     * 通过车间查选所有工位id
     *
     * @param gid
     * @return
     */
    List<Integer> getFidsByGid(Integer gid);

    /**
     * 通过编码获取
     *
     * @param instanceCode
     * @return
     */
    FacilitiesEntity getByCode(String instanceCode);

    /**
     * 根据产线ids查询工位列表
     *
     * @param lineIds
     * @return
     */
    List<FacilitiesEntity> getListByLindIds(List<Integer> lineIds);

    /**
     * 工位数据异步批量导入
     *
     * @param inputStream
     * @param username
     * @param compId
     */
    void importFacilitiesData(InputStream inputStream, String username, int compId);

    /**
     * 判断是否支持同时采集多个工单
     *
     * @param fid
     * @return
     */
    Boolean getIsCalConcurrently(Integer fid);

    /**
     * 查询控制校验级别
     *
     * @param id
     * @param type
     * @return
     */
    Integer getNetworkStatus(Integer id, String type);

    /**
     * 导入
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importData(MultipartFile file);

    FacilitiesEntity getFacilitiesByCache(Integer fid);

    Page<FacilitiesVO> pageV2(FacilitiesQueryDTO dto);

    FacilitiesVO detailV2(FacilitiesDetailQueryDTO dto);
    Map<Integer, FacilitiesEntity> facIdMap(Collection<Integer> ids);

    /**
     * 批量新增工位
     * 注意：已存在的工位编码会返回失败信息
     *
     * @param dto 包含工位列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    FacilitiesBatchInsertResultVO batchInsertFacilities(FacilitiesBatchInsertDTO dto);

    /**
     * 批量更新工位
     * 注意：只更新已存在的工位编码，不存在的工位编码会返回失败信息
     *
     * @param dto 包含工位列表的更新DTO
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    FacilitiesBatchUpdateResultVO batchUpdateFacilities(FacilitiesBatchUpdateDTO dto);

    /**
     * 批量删除工位
     * 注意：删除前会进行完整的业务校验，删除失败会返回失败信息
     *
     * @param dto 包含工位编码列表的删除DTO
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    FacilitiesBatchDeleteResultVO batchDeleteFacilities(FacilitiesDeleteDTO dto);

    /**
     * 同步工位
     *
     * @param dtos 需要同步的工位列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    FacilitiesSyncResultVO syncFacilities(List<FacilitiesInsertOrUpdateDTO> dtos);

    /**
     * 新增或更新工位
     *
     * @param entity 工位实体
     */
    void upsertFacilities(FacilitiesEntity entity);

}
