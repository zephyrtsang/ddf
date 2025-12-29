package com.yelink.dfs.service.product;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.CommonType;
import com.yelink.dfs.entity.common.PreviewTemplateEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialBatchUpdateInspectDemandDTO;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialExcelDTO;
import com.yelink.dfs.entity.product.dto.MaterialRelateDataDTO;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialsSelectDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialTypeInsert2DTO;
import com.yelink.dfs.open.v1.material.dto.MaterialTypeInsertDTO;
import com.yelink.dfs.open.v1.material.dto.UpdateInsertMaterialDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialQueryDTO;
import com.yelink.dfs.open.v2.material.vo.MaterialBatchDeleteResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialBatchInsertResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialBatchUpdateResultVO;
import com.yelink.dfs.open.v2.material.vo.MaterialFieldDetailVO;
import com.yelink.dfs.open.v2.material.vo.MaterialSyncResultVO;
import com.yelink.dfscommon.common.service.ImportDataExtendService;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.MaterialCodeAndSkuIdSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfs.open.v2.material.dto.MaterialExportReq;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
public interface MaterialService extends IService<MaterialEntity>, ImportDataExtendService {

    /**
     * 查询物料列表
     *
     * @param materialsSelectDTO
     * @return
     */
    Page<MaterialEntity> getList(MaterialsSelectDTO materialsSelectDTO);

    /**
     * 删除物料对象，如果为父物料，则同时删除关联的子物料
     *
     * @param id 物料ID
     * @return
     */
    boolean removeEntityById(Integer id);

    /**
     * 新增物料(成品、半成品、原料)，
     * 如果为成品/半成品，则同时新增成品/半成品与原料的绑定关系
     *
     * @param materialEntity
     * @return
     */
    boolean saveEntity(MaterialEntity materialEntity);

    void saveReleasedEntity(MaterialEntity entity);

    /**
     * 更新物料，同时更行成品/半成品与原料的绑定关系
     *
     * @param materialEntity
     * @return
     */
    boolean updateEntity(MaterialEntity materialEntity);

    /**
     * 查询所有bom关联的物料的详细信息
     *
     * @param code 物料code
     * @return
     */
    MaterialEntity selectByMaterialCode(String code);

    void setMaterialUnit(MaterialEntity materialEntity);

    /**
     * 查询物料附件
     * @param code
     * @return
     */
    List<AppendixEntity> getAppendixList(String code);

    MaterialEntity selectByCodeAndSkuId(String code, Integer skuId);

    /**
     * 通过code查询基础物料
     * （简化版）
     *
     * @param materialCode
     * @return
     */
    MaterialEntity getSimpleMaterialByCode(String materialCode);

    void showName(List<MaterialEntity> list);

    void setMaterialStockQuantity(List<MaterialEntity> list);

    /**
     * 通过物料Code获取物料信息
     *
     * @param codes 物料code
     * @return
     */
    List<MaterialEntity> getMaterialsByCodes(Collection<String> codes);

    /**
     * 设置物料类型名称
     *
     * @param list 物料code
     */
    void setMaterialTypeName(List<MaterialEntity> list);

    /**
     * 数据分析
     * 如果需要停用、废除某个物料,需查询所有关联该物料的数据
     * 相关模块：BOM、销售订单、采购需求单、采购清单、出入库单、供应商物料清单、生产工单、领料单
     *
     * @param code 物料编号
     */
    List<MaterialRelateDataDTO> getRelateData(String code);

    /**
     * 获取物料类型数据字典
     */
    List<DictEntity> getMaterialType();

    /**
     * 通过物料类型名称查询物料类型
     *
     * @param name
     * @return
     */
    DictEntity getMaterialTypeByName(String name);

    /**
     * 通过code获取物料信息
     *
     * @param code
     * @return
     */
    MaterialEntity getMaterialEntityByCode(String code);

    List<MaterialEntity> getMaterialEntityByCodes(Collection<String> codes);

    MaterialEntity getEntityByCodeAndSkuIdAndShowBom(String code, Integer skuId);

    /**
     * 通过code和skuId获取物料信息
     *
     * @param code
     * @return
     */
    MaterialEntity getEntityByCodeAndSkuId(String code, Integer skuId);

    /**
     * 通过物料编号和skuId获取物料信息
     *
     * @param codeAndSkuIds
     * @return
     */
    List<MaterialEntity> listSimpleMaterialByCodesAndSkuIds(List<MaterialCodeAndSkuIdSelectDTO> codeAndSkuIds);

    /**
     * 在缓存中查询最新物料信息
     *
     * @param materialMap
     * @param code
     * @return
     */
    MaterialEntity getMaterialByCodeInCache(Map<String, MaterialEntity> materialMap, String code);

    /**
     * 在缓存中查询最新物料信息
     *
     * @param materialMap
     * @param code
     * @param skuId
     * @return
     */
    MaterialEntity getMaterialBySkuInCache(Map<String, MaterialEntity> materialMap, String code, Integer skuId);


    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    Double getScaleFactorByCode(String materialCode);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 物料批量导入附件前预览(解压后)
     *
     * @param file
     * @return
     */
    PreviewTemplateEntity getFilesNameOrPath(MultipartFile file) throws Exception;

    /**
     * 保存物料附件的导入
     *
     * @param file
     * @param username
     * @throws Exception
     */
    Boolean saveMaterialImport(MultipartFile file, String username) throws Exception;

    /**
     * 查询半成品
     *
     * @param materialCode
     * @return
     */
    Set<MaterialEntity> getSemiProducts(String materialCode);

    /**
     * 通过工序查询物料列表
     *
     * @param procedureId 工序id
     * @return
     */
    List<String> selectNameByProcedure(Integer procedureId);

    /**
     * 通过工序查询物料编码列表
     *
     * @param procedureId 工序id
     * @return
     */
    List<String> selectCodeByProcedure(Integer procedureId);

    /**
     * 通过扩展字段计算产量
     *
     * @param count
     * @param workOrder
     * @return
     */
    Double calCountByExtend(Double count, WorkOrderEntity workOrder);

    /**
     * 通过工作中心询物料名称列表
     *
     * @param workCenterId 工作中心id
     * @return
     */
    List<String> selectNameByWorkCenterId(Integer workCenterId);

    List<String> selectCodeByWorkCenterId(Integer workCenterId);


    List<MaterialEntity> getList(List<String> materialCodes, String materialStandard);

    /**
     * 查询匹配该 物料字段 的物料code
     *
     * @param materialEntity
     * @return materialCodes
     */
    List<String> materialCodesByMaterialFields(MaterialEntitySelectDTO materialEntity);

    /**
     * 查询匹配该 物料字段 的物料code和skuId
     *
     * @param materialEntity
     * @return materialCodes
     */
    MaterialSkuDTO codesAndSkuIdsByMaterialFields(MaterialSkuEntitySelectDTO materialEntity);

    /**
     * 物料标签打印
     *
     * @param selectDTO 查询条件
     * @return
     */
    PrintDTO print(MaterialsSelectDTO selectDTO);

    /**
     * 批量编辑
     *
     * @param batchApprovalDTO
     * @param username
     * @return
     */
    Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username);

    /**
     * 物料标签打印前校验 标签是否已打印
     *
     * @param
     * @return
     */
    void judgeBeforePrint(MaterialsSelectDTO selectDTO);

    /**
     * 物料检验导入
     */
    void importMaterialInspectExcel(String originalFilename, InputStream inputStream, String username);

    /**
     * 获取 物料编码： 物料名称 Map
     *
     * @param materialCodes 物料编码集合
     * @return 物料编码： 物料名称 Map
     */
    Map<String, String> getMaterialCodeNameMap(Collection<String> materialCodes);

    List<MaterialExcelDTO> convertToExportDTO(List<MaterialEntity> records);

    void uploadListExportTemplate(MultipartFile file, String username) throws IOException;

    ExcelTask taskById(Long taskId);

    /**
     * 校验是否能废弃
     *
     * @param materialId 物料id
     * @return 进度条key
     */
    String deleteCheck(Integer materialId);

    /**
     * 废弃校验进度
     *
     * @param key redisKey
     * @return 进度
     */
    Object deleteCheckProgress(String key);

    /**
     * 物料批量设置检验要求
     */
    void batchUpdateInspectDemand(MaterialBatchUpdateInspectDemandDTO updateDto);


    /**
     * 根据物料编码查询指定物料字段*
     *
     * @param columns
     * @param materialCodes
     * @return
     */
    Map<String, MaterialEntity> listByCodes(Set<String> materialCodes, SFunction<MaterialEntity, ?>... columns);

    /**
     * 获取保质期单位列表
     */
    List<CommonType> getShelfLifeUnit();

    /**
     * 新增-更新物料
     *
     * @param entity
     */
    MaterialEntity upsert(UpdateInsertMaterialDTO entity);


    /**
     * 新增-更新物料时，新增物料单位
     * @param unit
     * @param isCreateUnit
     */
    void addUnitIfNotExist(String unit, Boolean isCreateUnit);

    /**
     * 新增-更新物料时，新增物料类型
     * @param entity
     * @param isCreateMaterialType
     */
    void addMaterialTypeIfNotExist(MaterialEntity entity, Boolean isCreateMaterialType);

    /**
     * 创建物料类型，自动带默认的扩展字段配置
     *
     * @param dto
     */
    void addMaterialTypeWithDefaultConfig(MaterialTypeInsertDTO dto);

    /**
     * 新增-更新物料类型
     *
     * @param dto
     */
    void upsertMaterialType(MaterialTypeInsertDTO dto);

    /**
     * 获取物料实体类
     *
     * @return key:ColumnUtil.getMaterialSku(materielCode, skuId), value:MaterialEntity
     */
    Map<String, MaterialEntity> getMaterialEntity(List<MaterialCodeAndSkuIdSelectDTO> codeSkuIds);

    void upsertMaterialType2(MaterialTypeInsert2DTO dto);
    Page<MaterialEntity> getList(MaterialQueryDTO dto);

    /**
     * 同步物料数据（新增或更新）
     *
     * @param dtos 物料数据列表
     * @return 同步结果
     */
    MaterialSyncResultVO sync(List<UpdateInsertMaterialDTO> dtos);

    MaterialFieldDetailVO detail(MaterialDetailQueryDTO dto);

    /**
     * 批量新增物料
     *
     * @param dto 批量新增物料DTO
     * @return 批量新增结果
     */
    MaterialBatchInsertResultVO batchInsert(MaterialBatchInsertDTO dto);

    /**
     * 批量更新物料
     *
     * @param dto 批量更新物料DTO
     * @return 批量更新结果
     */
    MaterialBatchUpdateResultVO batchUpdate(MaterialBatchUpdateDTO dto);

    /**
     * 批量删除物料
     *
     * @param dto 批量删除物料DTO
     * @return 批量删除结果
     */
    MaterialBatchDeleteResultVO batchDelete(MaterialBatchDeleteDTO dto);

    /**
     * 物料列表导出 V2 (基于QueryDTO)
     */
    Long exportTaskV2(MaterialExportReq materialExportReq, String username);

    /**
     * 获取物料关联的工艺模板ID（优先直接关联，其次类型关联）
     * @param materialCode 物料编码
     * @return 工艺模板ID，如果没有关联则返回null
     */
    Integer getRelatedCraftTemplateId(String materialCode);

    void updateMaterialCraftStatus(List<String> materialCodes);

    Boolean convertCraftStatusToHaveCraft(Integer craftStatus);

    void batchDeleteMaterials(MaterialBatchDeleteDTO materialBatchDeleteDTO , String code, String username);
}
