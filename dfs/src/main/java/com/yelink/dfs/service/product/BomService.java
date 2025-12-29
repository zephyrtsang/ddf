package com.yelink.dfs.service.product;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.ReplaceBomMaterialEntity;
import com.yelink.dfs.entity.product.dto.BomCopyDTO;
import com.yelink.dfs.entity.product.dto.BomImpactAnalysisDTO;
import com.yelink.dfs.entity.product.dto.BomReverseDTO;
import com.yelink.dfs.entity.product.dto.BomSelectByMaterialDetailDTO;
import com.yelink.dfs.entity.product.dto.BomSelectDTO;
import com.yelink.dfs.entity.product.dto.DetailBomExportDTO;
import com.yelink.dfs.entity.product.dto.ImpactAnalysisSelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialRelateDataDTO;
import com.yelink.dfs.entity.product.dto.SimpleBomExportDTO;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeVO;
import com.yelink.dfs.open.v1.material.dto.MaterialDetailDTO;
import com.yelink.dfs.open.v1.production.dto.BomMaterialSelectDTO;
import com.yelink.dfs.open.v1.production.dto.BomNumbersDTO;
import com.yelink.dfs.open.v1.production.dto.BomOpenEntityDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialDeleteDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialInsertDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.BomReplaceMaterialSelectDTO;
import com.yelink.dfs.open.v2.bom.dto.BomExportReq;
import com.yelink.dfs.open.v2.bom.dto.BomUpdateInsertDTO;
import com.yelink.dfs.open.v2.bom.dto.BomBatchDeleteDTO;
import com.yelink.dfs.open.v2.bom.dto.BomBatchInsertDTO;
import com.yelink.dfs.open.v2.bom.dto.BomBatchUpdateDTO;
import com.yelink.dfs.open.v2.bom.dto.BomDetailQueryDTO;
import com.yelink.dfs.open.v2.bom.dto.BomQueryDTO;
import com.yelink.dfs.open.v2.bom.vo.BomBatchDeleteResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomBatchInsertResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomBatchUpdateResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomDetailVO;
import com.yelink.dfs.open.v2.bom.vo.BomSyncResultVO;
import com.yelink.dfs.open.v2.bom.vo.BomVO;
import com.yelink.dfscommon.common.service.ImportDataExtendService;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.dfs.BomKeyDTO;
import com.yelink.dfscommon.dto.dfs.BomRawMaterialReturnDTO;
import com.yelink.dfscommon.dto.dfs.BomRouteDTO;
import com.yelink.dfscommon.entity.ams.dto.PushDownMaterialDTO;
import com.yelink.dfscommon.entity.common.BatchChangeStateDTO;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-06 19:38
 */
public interface BomService extends IService<BomEntity>, ImportDataExtendService {
    /**
     * 查询BOM列表
     *
     * @param selectDTO
     * @return
     */
    Page<BomEntity> list(BomSelectDTO selectDTO);

    /**
     * 删除BOM对象，如果为父BOM，则同时删除关联的子BOM
     *
     * @param id id
     * @return
     */
    boolean removeEntityById(Integer id);

    /**
     * 新增BOM(成品、半成品)，
     * 如果为成品/半成品，则同时新增成品/半成品与原料的绑定关系
     *
     * @param
     * @return
     */
    BomEntity saveEntity(BomEntity bomEntity);

    /**
     * 新增生效BOM
     *
     * @param entity
     */
    void saveReleasedEntity(BomEntity entity);

    /**
     * 更新BOM，同时更行成品/半成品与原料的绑定关系
     *
     * @param bomEntity
     * @return
     */
    void updateEntity(BomEntity bomEntity);

    /**
     * 处理历史相同物料编码的BOM
     */
    void refreshReleasedBom(List<Integer> originBomIds);

    /**
     * 查询BOM详细信息
     *
     * @param id BOM ID
     * @return
     */
    BomEntity selectById(Integer id);


    /**
     * 数据分析
     * 如果需要停用、废除某个BOM,需查询所有关联该BOM的数据
     * 相关模块：工单
     *
     * @param bomNum 物料单号
     */
    List<MaterialRelateDataDTO> getRelateData(String bomNum);

    /**
     * 通过成品编码查询最新的bom
     *
     * @param code
     * @param skuId
     * @return
     */
    BomEntity getLatestBomByCode(String code, Integer skuId);

    /**
     * 通过成品编码查询最新的bom，不查bom子物料信息
     *
     * @param code
     * @return
     */
    BomEntity getLatestSimpleBom(String code, Integer skuId);

    /**
     * 查询最新的bom关联的物料的详细信息
     *
     * @param code 物料code
     * @return
     */
    BomEntity selectNewByProductCode(String code, Integer skuId);

    /**
     * 更新审核、批准状态
     */
    boolean updateState(Integer state, Integer id, String username);

    /**
     * 在缓存中查询最新bom下的物料
     */
    List<BomRawMaterialEntity> getLatestBomInCache(Map<BomKeyDTO, BomEntity> bomMap, BomKeyDTO dto);

    /**
     * 审批
     */
    void examineOrApprove(Integer approvalStatus, String approvalSuggestion, Integer id, String username);

    void approveBatch(ApproveBatchDTO dto);

    /**
     * 导入原始数据并处理
     *
     * @param rawFile
     * @param transferFile
     * @param username
     * @param importFileName
     */
    // void importExcel(File rawFile, File transferFile, String username, String importFileName);


    /**
     * 获取多级BOM（树形结构）
     *
     * @param
     * @param skuId
     * @return
     */
    List<BomRawMaterialEntity> getMultiLevelBom(String materialCode, Integer skuId, String bomCode, String productionState);

    /**
     * 根据物料查询生效状态的Bom列表
     *
     * @param materialCode 物料编码
     * @return
     */
    List<BomEntity> getListByMaterialCode(String materialCode);

    List<BomEntity> getListByCodeAndSkuId(String materialCode, Integer skuId, String productionState);

    /**
     * 获取多级BOM（平铺结构）
     *
     */
    List<BomRawMaterialReturnDTO> getNextBomByCode(BomMaterialSelectDTO bomMaterialSelectDTO);

    /**
     * 平铺bom
     *
     * @param
     * @return
     */
    void tileBom(List<BomEntity> bomList);

    Integer copyBom(BomCopyDTO bomCopyDTO, String name);

    boolean sysnchBoms(BomOpenEntityDTO bomEntity, String name);

    /**
     * 通过物料查询最新BOM列表
     *
     * @param bomMaterialSelectDTO
     */
    BomEntity getNewBom(BomMaterialSelectDTO bomMaterialSelectDTO);

    /**
     * @param materialCode
     * @param salesQuantity
     * @return
     */
    List<PushDownMaterialDTO> getMaterialBomList(String materialCode, Integer skuId, Double salesQuantity);

    Page<BomImpactAnalysisDTO> impactAnalysis(ImpactAnalysisSelectDTO selectDTO);

    void impactAnalysisExport(ImpactAnalysisSelectDTO selectDTO, HttpServletResponse response) throws IOException;

    /**
     * 根据子物料查询Bom列表
     *
     * @param materialCode
     * @return
     */
    Page<ReplaceSchemeRelateBomVO> getBomListByMaterialCode(BomSelectByMaterialDetailDTO materialCode);

    /**
     * 通过BOMID及子物料查询替代料关联bom信息
     *
     * @param replaceBomMaterialEntities
     * @return
     */
    List<ReplaceSchemeRelateBomVO> getReplaceBomDetailId(List<ReplaceBomMaterialEntity> replaceBomMaterialEntities);


    /**
     * BOM批量编辑
     */
    Boolean batchUpdateState(BatchChangeStateDTO batchApprovalDTO, String username);

    /**
     * 通过物料编码获取对应BOM。并且获取所有子物料关联的物料信息
     *
     * @param materialCode 物料编码
     * @param skuId 特征参数ID
     * @param productionState 生产状态(testProduction-试产,massProduction-量产)
     * @return
     */
    BomRouteDTO getRelateBomMaterials(String materialCode, Integer skuId, String productionState);

    /**
     * BOM基本信息列表导出 - 下载默认模板
     * 查询最新的10条BOM基本信息数据导出数据源excel
     *
     * @throws IOException
     */
    List<SimpleBomExportDTO> convertToSimpleBomExportDTO(List<BomEntity> records);

    /**
     * 上传自定义列表导出模板
     *
     * @param file
     * @param username
     * @throws IOException
     */
    void uploadSimpleListExportTemplate(MultipartFile file, String username) throws IOException;

    /**
     * 查询 BOM基本信息导入进度
     *
     * @return
     */
    ExcelTask simpleListTaskById(Long taskId, Boolean exportMultiLevelBom);

    /**
     * BOM基本信息导出  :异步
     *
     * @param selectDTO
     * @param username
     * @return
     */
    Long simpleListExportTask(BomSelectDTO selectDTO, String username);

    /**
     * 分页查询BOM基础信息当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    IPage<ExcelTask> simpleTaskPage(Integer current, Integer size, Boolean exportMultiLevelBom);

    /**
     * BOM详细信息列表导出 （包括子物料） - 下载默认模板
     * 查询10条BOM详细信息数据导出数据源excel
     *
     * @throws IOException
     */
    List<DetailBomExportDTO> convertToDetailBomExportDTO(List<BomEntity> records, Boolean exportReplaceMaterial);

    /**
     * BOM详细信息列表导出 （包括子物料）- 自定义模板上传
     * 接收文件并清空名称为数据源sheet的内容
     *
     * @param file
     * @return
     */
    void uploadDetailListExportTemplate(MultipartFile file, String username) throws IOException;

    /**
     * BOM详细信息导出  :异步 （包括子物料）
     *
     * @param selectDTO
     * @param username
     * @return
     */
    Long detailListExportTask(BomSelectDTO selectDTO, String username);

    /**
     * 分页查询当前导出任务列表 （包括子物料）
     *
     * @param currentPage
     * @param pageSize
     * @return
     */
    IPage<ExcelTask> detailTaskPage(Integer currentPage, Integer pageSize, Boolean exportMultiLevelBom, Boolean exportReplaceMaterial);

    /**
     * 查询 BOM详细信息导入进度 （包括子物料）
     *
     * @return
     */
    ExcelTask detailListTaskById(Long taskId, Boolean exportMultiLevelBom, Boolean exportReplaceMaterial);

    /**
     * 通过bom编码查询最新的bom
     *
     * @param bomCode bom编码
     * @return
     */
    BomEntity getBomDetailByBomCode(String bomCode);

    /**
     * 校验是否能废弃
     *
     * @param bomId bomId
     * @return 进度条key
     */
    String deleteCheck(Integer bomId);

    /**
     * 废弃校验进度
     *
     * @param key redisKey
     * @return 进度
     */
    Object deleteCheckProgress(String key);

    /**
     * 反查BOM
     * 假设A的子物料为B，B的子物料为C
     * 则展示为
     * C
     * |_B
     * |_A
     *
     * @return 反查列表
     */
    Page<BomReverseDTO> reverseCheckBom(MaterialDetailDTO dto);

    /**
     * 新增-更新BOM
     *
     * @param dto
     */
    void upsert(BomUpdateInsertDTO dto);

    /**
     * 初始化版本变更记录
     *
     * @param bomEntity
     */
    void initVersionLog(BomEntity bomEntity);

    /**
     * 版本变更记录
     *
     * @param bomEntity
     */
    void changeVersionLog(BomEntity bomEntity);

    /**
     * 查询多级bom
     *
     * @param records
     * @return
     */
    List<BomEntity> getMultiLevelBom(List<BomEntity> records);

    List<BomEntity> getMultiLevelBom2(List<BomDetailVO> records);

    /**
     * 查询BOM关联的替代物料列表
     *
     * @return
     */
    Page<ReplaceSchemeVO> getReplaceMaterialsByBomCode(BomReplaceMaterialSelectDTO selectDTO);

    /**
     * 导入复制
     *
     * @param originalFilename 源文件名
     * @param inputStream      输入流
     * @param username         用户名
     */
    void copyImport(String originalFilename, InputStream inputStream, String username);

    /**
     * 批量新增BOM子物料
     *
     * @param dto
     * @return
     */
    List<Integer> batchAddMaterials(BomRawMaterialInsertDTO dto);

    /**
     * 批量更新BOM子物料
     *
     * @param dto
     * @return
     */
    List<Integer> batchUpdateMaterials(BomRawMaterialUpdateDTO dto);

    /**
     * 批量删除BOM子物料
     *
     * @param dto
     * @return
     */
    List<Integer> batchDeleteMaterials(BomRawMaterialDeleteDTO dto);

    /**
     * 批量删除BOM对象
     *
     * @param
     * @return
     */
    void batchDelete(BomNumbersDTO bomNumbersDTO, String code, String username,
                     com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    Page<BomEntity> list(BomQueryDTO dto);

    void sync(List<BomUpdateInsertDTO> dtos);

    /**
     * 批量新增BOM
     *
     * @param dto 批量新增DTO
     * @return 批量新增结果
     */
    BomBatchInsertResultVO batchInsertBoms(BomBatchInsertDTO dto);

    /**
     * 批量更新BOM
     *
     * @param dto 批量更新DTO
     * @return 批量更新结果
     */
    BomBatchUpdateResultVO batchUpdateBoms(BomBatchUpdateDTO dto);

    /**
     * 批量删除BOM
     *
     * @param dto 批量删除DTO
     * @return 批量删除结果
     */
    BomBatchDeleteResultVO batchDeleteBoms(BomBatchDeleteDTO dto);

    /**
     * 同步BOM（批量新增或更新）
     *
     * @param boms 同步DTO
     * @return 同步结果
     */
    BomSyncResultVO syncBoms(List<BomUpdateInsertDTO> boms);

    /**
     * BOM详情查询
     *
     * @param dto 详情查询DTO
     * @return BOM详情
     */
    BomVO detailV2(BomDetailQueryDTO dto);

    void showName(List<BomEntity> list);

    /**
     * BOM列表导出 V2
     *
     * @param bomExportReq 导出DTO
     * @return 导出任务ID
     */
    Long exportTaskV2(BomExportReq bomExportReq, String username);

    Long simpleExportTaskV2(BomExportReq bomExportReq, String username);

}
