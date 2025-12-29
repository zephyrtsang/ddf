package com.yelink.dfs.service.target;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.target.JingzhiVectorEnum;
import com.yelink.dfs.entity.common.TargetGroupModelBatchUpdateDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.sys.dto.DataPageDTO;
import com.yelink.dfs.entity.sys.vo.DataPageVO;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.dto.BatchUpdateTargetModelDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupDeleteDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupInsertDTO;
import com.yelink.dfs.entity.target.dto.TargetGroupUpdateDTO;
import com.yelink.dfs.entity.target.dto.TargetImportReqDTO;
import com.yelink.dfs.entity.target.dto.TargetImportResDTO;
import com.yelink.dfs.open.v1.device.dto.IotDeviceFunctionDTO;
import com.yelink.dfs.open.v1.metrics.dto.TargetGroupCreateDTO;
import com.yelink.dfs.open.v1.metrics.dto.TargetGroupViewInsertDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.vo.ScreenTargetModelVo;
import com.yelink.metrics.api.dto.MetricsUpsertDTO;
import com.yelink.metrics.api.dto.TriggerCallbackDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-06 16:13
 */
public interface TargetModelService extends IService<TargetModelEntity> {
    /**
     * 查询指标历史记录
     *
     * @param targetName
     * @param instanceId
     * @param current
     * @param size
     * @return
     */
    JSONObject getHistory(String targetName, Integer instanceId, Integer current, Integer size);

    /**
     * 修改某个指标
     *
     * @param entity
     */
    void updateEntityById(TargetModelEntity entity);

    List<String> getCountTargetByEui(String eui);

    void resetCountTargetCache();

    /**
     * 修改某个手动指标
     *
     * @param entity
     */
    void updateManualEntityById(DictEntity entity, String username);

    /**
     * 获取某个设备的自动采集指标
     *
     * @param modelId
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    Page<TargetModelEntity> getList(Integer modelId, Integer deviceId, Integer current, Integer size);

    /**
     * 获取某个指标的历史记录
     *
     * @param targetName
     * @param deviceId
     * @param current
     * @param size
     * @return
     */
    Page<IndicatorEntityDTO> getHistoryList(Integer deviceId, String targetName, Integer current, Integer size, String startDate, String endDate, String workOrderNumber, String materialName);

    /**
     * 获取某类设备的自动采集指标列表
     *
     * @param modelId
     * @return
     */
    List<TargetDictEntity> getTargetIds(Integer modelId, Integer targetType);

    /**
     * 获取指标的最新值
     *
     * @param deviceId
     * @param modelId
     * @return
     */
    List<IndicatorEntityDTO> getLatestValue(Integer deviceId, Integer modelId);

    /**
     * 获取某个指标的详情
     *
     * @param targetModelId
     * @return
     */
    TargetModelEntity getEntityById(Integer targetModelId);

    /**
     * 添加指标
     *
     * @param entity
     */
    void add(TargetModelEntity entity, String username);

    /**
     * @param response
     * @param list
     * @throws IOException
     */
    void export(HttpServletResponse response, List<IndicatorEntityDTO> list) throws IOException;


    /**
     * 获取某个手动指标的详情
     *
     * @param dictId
     * @return
     */
    DictEntity getManualEntityById(Integer dictId);

    /**
     * 删除自动指标
     *
     * @param id
     * @return
     */
    void removeEntityById(Integer id);

    /**
     * 根据模型id查询是否有开动时间（自动指标）
     *
     * @param modelId
     * @return
     */
    List<TargetModelEntity> getRunningTargetByModelId(Integer modelId);

    /**
     * 通过方法名判断是否存在
     *
     * @param methodName
     * @return
     */
    boolean existMethodName(String methodName);

    /**
     * 通过指标名获取
     *
     * @param key
     * @return
     */
    TargetModelEntity getByTargetName(String key);

    /**
     * 获取所有的指标和对应的最新值
     * @param deviceEntity
     * @return
     */
    List<ScreenTargetModelVo> getTargetModelList(DeviceEntity deviceEntity);

    /**
     * 获取所有的指标和对应的最新值
     *
     * @param deviceEntity
     * @param targetNames
     * @return
     */
    List<ScreenTargetModelVo> getTargetModelListBySelect(DeviceEntity deviceEntity, String targetNames);

    /**
     * 根据模型id查询IOT所有指标
     * @param modelId
     * @return
     */
    List<IotDeviceFunctionDTO> getIotTargets(Integer modelId);

    /**
     * 获取第三方指标组
     */
    List<TargetModelEntity> getThirdPartTargetGroup();

    TargetImportResDTO getAllImportTargets(Integer modelId);

    void importTarget(TargetImportReqDTO dto, String username);

    /**
     * 批量修改指标
     * @param dto
     * @param context
     */
    void batchUpdate(BatchUpdateTargetModelDTO dto, String username, com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * 新增指标组
     */
    void addTargetGroup(TargetGroupInsertDTO insertDTO);

    /**
     * 更新指标组
     */
    void updateTargetGroup(TargetGroupUpdateDTO updateDTO);

    /**
     * 删除指标组
     */
    void deleteTargetGroup(TargetGroupDeleteDTO deleteDTO);

    void deleteTargetGroup(Integer targetModelId);
    void deleteTargetGroup2(Integer modelId, String targetName);

    /**
     * 查询自身类型可以导入的所有指标（指标组模型）
     *
     * @param modelId 模型id
     * @return
     */
    TargetImportResDTO getTargetGroupImportTargets(Integer modelId);

    /**
     * 新增指标组视图
     */
    void addTargetGroupView(TargetGroupInsertDTO insertDTO);

    /**
     * 更新视图指标组
     */
    void updateTargetGroupView(TargetGroupUpdateDTO updateDTO);

    void addAutoTarget(TargetModelEntity entity);

    /**
     * 删除视图指标组
     */
    void deleteTargetGroupView(TargetGroupDeleteDTO deleteDTO);

    /**
     * 批量设置指标组
     */
    void batchUpdateTargetGroup(List<TargetGroupModelBatchUpdateDTO> dtos);

    /**
     * 批量新增视图指标组
     */
    void batchAddTargetGroupView(List<TargetGroupViewInsertDTO> insertDTOS);
    /**
     * 批量新增SQL指标组
     */
    void batchAddTargetGroupSql(List<TargetGroupCreateDTO> insertDTOS);

    List<TargetModelEntity>  getTargetModelEntities();

    TargetModelEntity getByTargetNameMap(String targetName);

    TargetModelEntity getByTargetModelMap(String targetName, Integer modelId);

    void refresh();

    DataPageVO dataPage(DataPageDTO dto);

    void refreshMetrics(MetricsUpsertDTO dto);

    void triggerCallback(TriggerCallbackDTO o);

    void aiVector(JingzhiVectorEnum vectorEnum);
}
