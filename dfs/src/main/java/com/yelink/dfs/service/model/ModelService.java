package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.ModelTypeDTO;
import com.yelink.dfs.entity.common.TargetGroupModelDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.ManageInstanceDTO;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.ModelSnapshot;
import com.yelink.dfs.entity.model.dto.ExcelModelDTO;
import com.yelink.dfs.entity.model.dto.ModelPageDTO;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.target.dto.TargetInstanceDTO;
import com.yelink.dfs.open.v2.model.dto.*;
import com.yelink.dfs.open.v2.model.vo.ModelBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.ModelDetailVO;
import com.yelink.dfs.open.v2.model.vo.ModelListVO;
import com.yelink.dfs.open.v2.model.vo.ModelSyncResultVO;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-02 14:17
 */
public interface ModelService extends IService<ModelEntity> {
    /**
     * 获取各厂区、车间、产线、工位详细字段
     *
     * @param entity
     * @return
     */
    ModelSnapshot getModel(ModelSnapshot entity);

    /**
     * 查询所属类型下的模型列表（车间、产线、产线分支、工位）
     *
     * @param pid 模型父id
     * @return List<ModelEntity> 模型列表
     */
    List<ModelEntity> getModelListByPid(Integer pid);

    /**
     * 工程模型excel导入
     *
     * @param file     导入的文件
     * @param username 用户名
     * @throws IOException IO流传输异常
     */
    void importExcel(MultipartFile file, String username) throws IOException;

    /**
     * 查询厂区类型模型列表
     *
     * @param area 工位枚举
     */
    List<ModelEntity> getListByType(ModelEnum area);

    /**
     * 查询某节点以下的模型树
     * 如须获取全部节点的模型树，则传0
     *
     * @param pid 某节点的父ID
     * @return List<ModelTypeDTO> 模型树结构
     */
    List<ModelTypeDTO> getTreeByPid(Integer pid);

    /**
     * 获取所属工位类型的子父级ID
     *
     * @param facilityId 工位模型id
     * @return List<Integer> 所属工位类型的子父级ID
     */
    List<Integer> getListByFacilityId(Integer facilityId);

    /**
     * 获取相邻的工位类型
     * @param facModelId
     * @param offset
     * @return
     */
    ModelEntity getNextFacModel(Integer facModelId, Integer offset);

    /**
     * 删除模型
     *
     * @param id   模型id
     * @param type 模型类型
     * @return ModelEntity 模型对象
     */
    ModelEntity removeEntity(Integer id, String type);

    /**
     * 根据用户名查询用户负责的工厂实例
     *
     * @param username
     * @return
     */
    List<ManageInstanceDTO> getManageInstance(String username);

    /**
     * 模型结果导出
     *
     * @param
     */
    void export(HttpServletResponse response) throws Exception;

    /**
     * 查询所有的设备类型列表
     *
     * @return List<ModelEntity> 设备类型列表
     */
    List<ModelEntity> getDeviceList();

    /**
     * 通过名称查询设备类型
     *
     * @return List<ModelEntity> 设备类型列表
     */
    ModelEntity getDeviceModelByName(String name);

    /**
     * 获取指标阈值信息
     *
     * @param modelType     模型类型
     * @param modelId       模型ID
     * @param targetModelId 指标ID
     * @return
     */
    List<TargetInstanceDTO> getTargetThresholdList(String modelType, Integer modelId, Integer targetModelId);

    /**
     * 获取实例列表
     *
     * @param
     * @return
     */
    List<TargetInstanceDTO> getInstanceList(String modelType, Integer modelId, Integer targetModelId, List<TargetInstanceDTO> list);

    /**
     * 查询所有的工位类型列表
     *
     * @return List<ModelEntity> 工位类型列表
     */
    List<ModelEntity> getFacList();

    /**
     * 通过Id获取名称
     *
     * @param modelId
     * @return
     */
    String getModelNameById(Integer modelId);

    /**
     * withDevice
     *
     * @param modelType
     * @return
     */
    List<InstanceDTO> getInstanceTree(String modelType);

    /**
     * 根据实例id,实例类型查找所有父级
     *
     * @param tree
     * @param instanceId
     * @param modelType
     * @return
     */
    List<InstanceDTO> traceInstanceTree(List<InstanceDTO> tree, Integer instanceId, String modelType);


    /**
     * 获取模型列表
     *
     * @param pageSize
     * @param currentPage
     * @param code
     * @param name
     * @param pid
     * @param type
     * @param preciselyCode
     * @param preciselyName
     * @return
     */
    Page<ModelEntity> listByPage(Integer currentPage, Integer pageSize, String code, String name, Integer pid, String type, String preciselyCode, String preciselyName);

    /**
     * 获取详细模块信息
     *
     * @param id
     * @return
     */
    ModelEntity getEntityById(Integer id);

    /**
     * 新增工位序号
     *
     * @param SeqId
     * @param pid
     * @return
     */
    void addSeq(Integer SeqId, Integer pid);

    /**
     * 删除模型操作
     *
     * @param id
     */
    void deleteModel(Integer id);

    /**
     * 根据类型删除模型树
     *
     * @param id   模型id
     * @param type 模型类型
     * @return ModelEntity 模型对象
     */
    ModelEntity deleteTreeByType(Integer id, String type);

    /**
     * 新增模型
     *
     * @param modelEntity
     */
    ModelEntity addDeviceModel(ModelEntity modelEntity);

    /**
     * 修改模型
     *
     * @param modelEntity
     */
    void updateModel(ModelEntity modelEntity);

    /**
     * 根据code拿到modelId
     *
     * @param code
     * @return
     */
    Integer getIdByCode(String code);

    /**
     * 根据产线模型id 获取产线
     *
     * @param modelId
     * @return
     */
    List<ProductionLineEntity> getLineByModel(Integer modelId);

    /**
     * 获取工厂模型实例
     *
     * @return
     */
    List<InstanceDTO> getFactoryModelInstance();

    /**
     * 通过ids获取模型列表
     *
     * @param ids
     * @return
     */
    List<ModelEntity> getModelListByIds(String ids);

    /**
     * 获取id: 实例的 map
     *
     * @param ids id集合
     * @return map
     */
    Map<Integer, ModelEntity> getMapByIds(List<Integer> ids);

    /**
     * 获取产线模型-工位模型的树结构
     *
     * @param
     * @return
     */
    List<ModelTypeDTO> getLineFacModelTree();

    /**
     * 根据工序ID获取绑定的产线-工位模型树
     *
     * @param procedureId 工序ID
     * @return
     */
    List<ModelTypeDTO> getLineFacModelTreeByProcedureId(Integer procedureId);

    /**
     * 通过制造单元类型名称/产线模型名称查找  查询产线类型
     *
     * @param lineModelName
     * @return
     */
    ModelEntity getByLineModelName(String lineModelName);

    /**
     * 添加工装类型
     * 20220916
     *
     * @param dictEntity
     * @return
     */
    void addProcessModel(DictEntity dictEntity);

    /**
     * 获取工装类型
     *
     * @return
     */
    List<DictEntity> getProcessAssembly();

    /**
     * 获取工装类型分页
     * 20220916
     *
     * @return
     */
    Page<DictEntity> getProcessAssemblyPage(Integer current, Integer size, String code, String name);

    void updateEntityById(DictEntity dictEntity);

    /**
     * 删除工装类型
     *
     * @param id
     */
    void deleteDict(Integer id);

    /**
     * 根据工位id查询对应的工位类型名称
     *
     * @param fid
     * @return
     */
    ModelEntity getModelEntityByFid(Integer fid);

    /**
     * 按名称排序
     *
     * @param lambda
     * @param column
     */
    void sortByName(LambdaQueryWrapper lambda, String column);

    /**
     * 导入
     *
     * @param file      文件
     * @param modelEnum 模型类型
     * @return 日志
     */
    <T extends ExcelModelDTO> ExcelLogVO importData(MultipartFile file, ModelEnum modelEnum, Class<T> clazz);

    /**
     * 获取指标组树
     */
    List<TargetGroupModelDTO> getTargetGroupTreeByPid(Integer id, Boolean isFilterView);

    void add(ModelEntity model);
    Map<String, ModelEntity> getCodeMapByCodes(List<String> codes, ModelEnum modelEnum);

    ModelEntity getModelById(Integer modelId);

    void refresh();

    Page<ModelEntity> modelPage(ModelPageDTO dto);

    Map<Integer, ModelEntity> getModelIdMap(List<Integer> ids);
    List<TargetGroupModelDTO> targetGroupTree();


    /**
     * 下面是V2接口
     * @param dtos
     */
    void batchAddModel(List<ModelBatchInsertDTO> dtos);

    void batchUpdateModel(List<ModelBatchUpdateDTO> dtos);

    Page<ModelListVO> listModels(ModelListQueryDTO dto);

    ModelDetailVO getModelDetail(ModelDetailQueryDTO dto);

    ModelBatchDeleteResultVO batchDeleteModels(ModelBatchDeleteDTO dto);

    ModelSyncResultVO syncModels(ModelSyncDTO dto);

}
