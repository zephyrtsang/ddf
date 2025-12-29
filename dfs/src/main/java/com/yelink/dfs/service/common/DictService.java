package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.dto.MaterialTypeAddDTO;
import com.yelink.dfs.entity.screen.dto.PassStandardDTO;
import com.yelink.dfs.entity.target.dto.RecordManualCollectionDTO;
import com.yelink.dfs.open.v1.common.dto.DictDTO;
import com.yelink.dfs.open.v1.common.dto.DictInsertDTO;
import com.yelink.dfs.open.v1.common.dto.TermsSelectDTO;
import com.yelink.dfs.open.v2.common.dto.BatchDeleteDTO;
import com.yelink.dfs.open.v2.common.dto.DictInsertReturnVO;
import com.yelink.dfs.open.v2.common.dto.DictInsertV2DTO;
import com.yelink.dfs.open.v2.common.dto.DictQueryDTO;
import com.yelink.dfs.open.v2.common.dto.DictUpdateV2DTO;
import com.yelink.dfs.open.v2.common.dto.DictVO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeBatchDeleteDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeBatchInsertDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeBatchInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeBatchUpdateDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeDetailQueryDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialTypeQueryDTO;
import com.yelink.dfs.open.v2.material.vo.MaterialTypeBatchDeleteResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialTypeBatchInsertResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialTypeBatchUpdateResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialTypeSyncResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialTypeVO;
import com.yelink.dfs.open.v2.unit.dto.UnitQueryDTO;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectMethodEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectTriggerConditionEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface DictService extends IService<DictEntity> {

    /**
     * 获取所有字典记录
     *
     * @return
     */
    List<DictEntity> getList();

    /**
     * 通过类型和码值获取字典记录
     *
     * @param type
     * @param code
     * @return
     */
    DictEntity getByTypeAndCode(String type, String code);

    /**
     * 通过码值告警类别记录
     *
     * @param code
     * @return
     */
    DictEntity getAlarmTypeByCode(String code);

    /**
     * 通过码值告警级别记录
     *
     * @param code
     * @return
     */
    DictEntity getAlarmLevelByCode(String code);

    /**
     * 通过码值告警修复建议记录
     *
     * @param code
     * @return
     */
    DictEntity getAlarmAdviceByCode(String code);


    /**
     * 条款列表
     *
     * @return
     */
    Page<DictEntity> termsList(TermsSelectDTO selectDTO);

    /**
     * 新增条款
     *
     * @param entity
     * @return
     */
    void addTerms(DictEntity entity);

    /**
     * 修改条款信息
     *
     * @param entity
     * @return
     */
    void updateTerms(DictEntity entity);

    /**
     * 获取条款类型
     *
     * @return
     */
    List<CommonType> termsType();

    /**
     * 批量查询条款列表
     *
     * @param ids
     * @return
     */
    List<DictEntity> termsBatchList(String ids);

    /**
     * 删除条款
     *
     * @param id
     */
    void deleteTerms(Integer id);

    /**
     * 查询单位列表
     *
     * @param name
     * @param current
     * @param size
     * @return
     */
    Page<DictEntity> unitList(String name, String type, Integer id, Integer current, Integer size);


    /**
     * 新增单位
     *
     * @param entity
     */
    DictEntity addUnits(DictEntity entity);

    /**
     * 校验单位, 有问题会抛出异常
     *
     * @param entity 字段
     */
    void checkUnit(DictEntity entity);

    /**
     * 获取物料的 单位长度
     *
     * @param materialCode 物料编码
     * @return 长度
     */
    Integer accuracyLong(String materialCode);
    /**
     * 获取物料的 单位长度
     *
     * @param materialCodes 物料编码集合
     * @return 物料-长度 Map
     */
    Map<String, Integer> accuracyLongs(List<String> materialCodes);

    /**
     * 更新单位
     *
     * @param entity
     */
    void updateUnit(DictEntity entity);

    /**
     * 删除单位
     *
     * @param id
     */
    void deleteUnit(Integer id);

    /**
     * 查询物料类型列表
     *
     * @param dto
     * @return
     */
    Page<DictEntity> commonTypeList(DictDTO dto);

    /**
     * 新增物料类型信息
     *
     * @param entity
     */
    void addMaterialType(MaterialTypeAddDTO entity);

    /**
     * 修改物料类型信息
     *
     * @param entity
     */
    void updateMaterialType(MaterialTypeAddDTO entity);

    /**
     * 修改物料类型信息
     *
     * @param entity
     */
    void updateMaterialTypeByContext(MaterialTypeAddDTO entity,
                                     com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * 删除物料类型信息
     *
     * @param id
     */
    void removeMaterialTypeById(Integer id);

    /**
     * 新增物料类型信息
     */
    void addDeviceSort(DictEntity entity);

    /**
     * 修改物料类型信息
     *
     * @param entity
     */
    void updatDeviceSort(DictEntity entity);

    /**
     * 删除物料类型信息
     *
     * @param id
     */
    void deleteDeviceSortById(Integer id);

    /**
     * 获取某类设备的手动采集指标名
     *
     * @param modelId
     * @return
     */
    List<RecordManualCollectionDTO> getTargetName(Integer modelId);

    /**
     * @param type
     * @return
     * @author huang
     * 根据类型获取记录
     */
    List<DictEntity> listByType(String type);

    /**
     * 根据类型和des获取记录
     *
     * @param type
     * @param modelId
     * @return
     * @author huang
     */
    List<DictEntity> listByTypeDes(String type, String modelId);

    /**
     * 获取名称
     *
     * @param id
     * @return
     */
    String getNameById(Integer id);

    /**
     * 获取数据详细信息
     *
     * @param id
     * @return
     */
    DictEntity detail(Integer id);

    /**
     * 设置直通率标准
     *
     * @param dto
     */
    void setStandard(PassStandardDTO dto);

    /**
     * 获取直通率标准
     *
     * @return
     */
    PassStandardDTO getPassStandard(Integer fid);

    DictEntity getCodeByName(String name);

    String getBeginTimeOfDay();

    DictEntity getBeginTimeEntity();

    /**
     * 设置首班最早时间
     *
     * @param time
     * @param userName
     */
    DictEntity setBeginTimeOfDay(String time, String userName);

    /**
     * 获取记录时间
     *
     * @param date
     * @return
     */
    Date getRecordDate(Date date);

    /**
     * 根据配置文件获取开始计算产量时间
     *
     * @param base
     * @return
     */
    Date getDayOutputBeginTime(Date base);

    /**
     * 根据记录时间拼接开始时间
     *
     * @param reportDate
     * @return
     */
    Date getBeginTimeByReportDate(Date reportDate);

    /**
     * 通过告警类型code获取设置的告警周期
     *
     * @param code
     */
    Integer getAlarmCycleByCode(String code, String type);

    /**
     * 获取去重后的物料类型名称
     */
    List<String> getDistinctTypeNameList(String typeName);

    /**
     * 通过type获取列表
     *
     * @param typeCode
     * @return
     */
    List<DictEntity> getListByType(String typeCode, String name);

    /**
     * 分页查询单位数据（宝安信通院）
     *
     * @param name
     * @param current
     * @param size
     * @return
     */
    Page<DictEntity> unitOpenList(String name, Integer current, Integer size);

    /**
     * 通过模型id查询是否存在开动指标（手动指标）
     *
     * @param modelId
     * @return
     */
    List<DictEntity> getManualRunningTargetByModelId(Integer modelId);

    /**
     * 通过类型查询
     *
     * @param type
     * @return
     */
    DictEntity getByType(String type);

    /**
     * 根据类型和code 获取name
     *
     * @param code
     * @param type
     * @return
     */
    String getNameByCodeAndType(String code, String type);

    /**
     * 新增供应商类型
     *
     * @return
     */
    void addSupplierType(DictEntity dictEntity, String username);

    /**
     * 获取供应商类型
     *
     * @param current
     * @param size
     * @param code
     * @param name
     * @return
     */
    Page<DictEntity> getSupplierType(Integer current, Integer size, String code, String name);


    /**
     * 获取供应商类型不分页
     *
     * @return
     */
    List<DictEntity> getSupplierTypes();

    /**
     * 添加基础设置
     *
     * @param entity
     */
    DictEntity add(DictEntity entity);

    /**
     * 编辑基础设置
     *
     * @param entity
     */
    void edit(DictEntity entity);

    /**
     * 删除基础设置
     *
     * @param id
     */
    void delete(Integer id);

    /**
     * 获取额外配置的备份表
     *
     * @return
     */
    List<String> getBackupTableList();

    /**
     * 查询物料检验方式枚举
     *
     * @return
     */
    Map<String, List<MaterialInspectMethodEntity>> getMaterialInspectMethod();

    /**
     * 查询工艺工序检验方式枚举
     *
     * @return
     */
    List<CommonType> getCraftProcedureInspectMethod(String inspectTypeName);

    /**
     * 键值对数据,类似redis - set
     *
     * @param dictInsert 只有code、value
     */
    void setValue(DictInsertDTO dictInsert);

    /**
     * 查询物料检验触发条件枚举
     *
     * @return
     */
    Map<String, List<MaterialInspectTriggerConditionEntity>> getMaterialInspectTriggerCondition();

    /**
     * 查询工艺工序检验触发条件枚举
     *
     * @param inspectTypeName
     * @return
     */
    List<CommonType> getCraftProcedureInspectTriggerCondition(String inspectTypeName);

    /**
     * 新增-更新单位信息
     *
     * @param entity
     */
    void upsertUnits(DictEntity entity);

    Page<MaterialTypeVO> getMaterialTypeList(MaterialTypeQueryDTO dto);

    /**
     * 同步物料类型（V2版本，返回详细结果）
     *
     * @param dtos 物料类型数据列表
     * @return 同步结果
     */
    MaterialTypeSyncResultVO syncMaterialType(List<com.yelink.dfs.open.v1.material.dto.MaterialTypeInsert2DTO> dtos);

    /**
     * 批量新增物料类型（V2版本，返回详细结果）
     *
     * @param dto 批量新增物料类型DTO列表
     * @return 批量新增结果
     */
    MaterialTypeBatchInsertResultVO batchAddMaterialTypeV2(MaterialTypeBatchInsertDTO dto);

    /**
     * 批量更新物料类型（V2版本，返回详细结果）
     *
     * @param dto 批量更新物料类型DTO列表
     * @return 批量更新结果
     */
    MaterialTypeBatchUpdateResultVO batchUpdateMaterialTypeV2(MaterialTypeBatchUpdateDTO dto);

    /**
     * 批量删除物料类型（V2版本，返回详细结果）
     *
     * @param deleteDTO 批量删除物料类型DTO
     * @return 批量删除结果
     */
    MaterialTypeBatchDeleteResultVO batchDeleteMaterialTypeV2(MaterialTypeBatchDeleteDTO deleteDTO);

    /**
     * 查询物料类型详情
     *
     * @param dto 查询条件
     * @return 物料类型详情
     */
    MaterialTypeVO getMaterialTypeDetail(MaterialTypeDetailQueryDTO dto);

    /**
     * 批量删除条款列表
     * @param batchDeleteDTO
     */
    void batchDeleteTerms(BatchDeleteDTO batchDeleteDTO);

    /**
     * 批量新增条款列表
     * @param insertDTOS
     * @return
     */
    List<DictInsertReturnVO> batchAddTerms(List<DictInsertV2DTO> insertDTOS);

    /**
     * 查询条款列表
     * @param dictQueryDTO
     * @return
     */
    MyPage<DictVO> queryList(DictQueryDTO dictQueryDTO);

    /**
     * 批量更新条款
     * @param dictUpdateDTOS
     */
    void batchUpdateTerms(List<DictUpdateV2DTO> dictUpdateDTOS);

    /**
     * 查询单位列表
     * @param dto
     * @return
     */
    Page<DictEntity> unitOpenList2(UnitQueryDTO dto);
}
