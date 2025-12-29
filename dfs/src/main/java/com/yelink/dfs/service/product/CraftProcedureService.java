package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureMaterialUsedEntity;
import com.yelink.dfs.entity.product.dto.CraftFileDTO;
import com.yelink.dfs.entity.product.dto.CraftFileNewDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureWorkCenterGroupDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureWorkOrderDTO;
import com.yelink.dfs.entity.product.dto.CraftRouteDTO;
import com.yelink.dfs.entity.product.vo.CraftRouteVO;
import com.yelink.dfs.open.v1.craft.dto.CraftMaterialDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureFileUpdateDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureSelectDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureControllerConfigBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDefectSchemeBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureDeviceTypeBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaintainSchemeBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaterialBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureMaterialUsedBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedurePostBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessAssemblyBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureProcessParameterConfigBatchUpsertDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureQueryDTO;
import com.yelink.dfs.open.v2.craft.dto.CraftProcedureWorkHourBatchUpdateDTO;
import com.yelink.dfs.open.v2.craft.vo.CraftProcedureVO;
import com.yelink.dfscommon.entity.common.FileModel;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 工艺工序方法
 * @Author: zengzhengfu
 * @Date: 2022/10/13
 */
public interface CraftProcedureService extends IService<CraftProcedureEntity> {


    /**
     * 修改工艺路线的工序
     *
     * @param craftProcedureEntity
     */
    void updateEntityById(CraftProcedureEntity craftProcedureEntity);

    /**
     * 更新工艺工序的文件
     * @param craftProcedureEntity
     */
    void updateProcedureFile(CraftProcedureEntity craftProcedureEntity);

    /**
     * 通过工艺id,查询关联的工艺工序列表
     *
     * @param craftId
     * @return
     */
    List<CraftProcedureEntity> listByCraftId(Integer craftId);

    /**
     * 获取工艺路线的工序
     *
     * @param craftId
     * @return
     */
    List<CraftProcedureEntity> getProcedureList(Integer craftId);

    /**
     * 获取工序配置详细信息
     *
     * @param craftProcedureId
     * @return
     */
    CraftProcedureEntity getProcedureConfig(Integer craftProcedureId);

    void showMaterialUsedInfo(List<ProcedureMaterialUsedEntity> procedureMaterialUseds);
    /**
     * 获取工艺路线图
     *
     * @param craftId
     * @return
     */
    Collection<CraftRouteVO> getCraftRoute(Integer craftId);

    /**
     * 获取Map<工序id,工序code>
     *
     * @param procedureIds 工序ids
     * @return
     */
    Map<Integer, String> getProcedureIdCodeMap(List<Integer> procedureIds);

    /**
     * 获取Map<工艺工序id,工序code>
     * @param craftProcedureIds 工艺工序id
     * @return map
     */
    Map<Integer, CraftProcedureEntity> getCraftProcedureIdMap(List<Integer> craftProcedureIds);

    /**
     * 工艺路线导入(导入excel)
     *
     * @param craftId
     * @param file
     * @throws IOException
     */
    void importFile(Integer craftId, MultipartFile file) throws IOException;

    /**
     * 删除工艺路线的工序(同时删除关联的配置信息)
     *
     * @param id
     * @param autoFixNode 下游自动连接上游
     */
    void removeEntityById(Integer id, Boolean autoFixNode);

    /**
     * 添加工艺路线的工序
     *
     * @param craftProcedureEntity 工艺工序
     * @param oneKeyDefault 一键默认
     */
    void saveEntity(CraftProcedureEntity craftProcedureEntity, boolean oneKeyDefault);

    /**
     * 删除工艺工序的扫码过站相关缓存
     *
     * @param craftProcedureEntity
     */
    void deleteScannerRedis(CraftProcedureEntity craftProcedureEntity);

    /**
     * 通过物料编号获取工艺工序路线
     *
     * @param materialCode
     * @return
     */
    List<CraftProcedureEntity> getCraftProcedureListByMaterialCode(String materialCode);

    /**
     * 获取工艺路线树
     *
     * @param craftId
     * @return
     */
    List<CraftProcedureEntity> getCraftTree(Integer craftId);

    /**
     * 获取工艺路线树
     *
     * @param craftMaterialDTO
     * @return
     */
    List<CraftProcedureEntity> getCraftTree(CraftMaterialDTO craftMaterialDTO);

    /**
     * 通过工艺过去最后一个工序信息
     *
     * @param craftId
     * @return
     */
    CraftProcedureEntity getLastProcedure(Integer craftId);

    /**
     * 查询工艺文件
     *
     * @param fid
     * @param workOrderNumber
     * @param name
     * @return
     */
    List<CraftFileDTO> selectCraftFiles(Integer fid, String workOrderNumber, String name);

    /**
     * 工艺下的工序模板下载
     *
     * @return
     */
    byte[] download();

    /**
     * 查询所有工序文件
     *
     * @param fid
     * @param workOrderNumber
     * @param name
     * @return
     */
    List<CraftFileNewDTO> selectAllCraftFiles(Integer fid, String workOrderNumber, String name);

    /**
     * 导入工艺数据
     *
     * @param username       操作人
     * @param fileName 导入文件名称
     */
    void importExcel(InputStream inputStream, String username, String fileName);

    /**
     * 获取关联产线类型的工序列表
     *
     * @param
     * @return
     */
    List<CraftProcedureEntity> getCraftProcedureListByLineModelId(Integer modelId);


    /**
     * 工艺工序检验导入
     */
    void importInspectExcel(String fileName, InputStream inputStream, String operationUsername);

    /**
     * 工艺工序检验导入
     */
    void importControlExcel(String fileName, InputStream inputStream, String operationUsername);

    /**
     * 工艺工序物料导入
     */
    void importMaterialUsedExcel(String fileName, InputStream inputStream, String operationUsername);

    /**
     * 通过工艺id和工序名称找到唯一一条数据
     *
     * @param craftId
     * @param name
     */
    CraftProcedureEntity getEntityByCraftIdAndProcedureName(Integer craftId, String name);

    /**
     * 工艺工序附件导入
     *
     * @param fileName 上传的文件的名称
     * @param unzipFileList zip文件中的文件列表
     * @param excelFile  工序附件列表.xlsx文件
     */
    void importFileExcel(String fileName, List<FileModel> unzipFileList, FileModel excelFile, String operationUsername);


    /**
     * 获取工位下的工艺工序列表
     *
     * @param fid
     * @return
     */
    List<CraftProcedureEntity> getCraftProcedureListByFid(Integer fid, String productFlowCode, String relationNumber,Integer type);

    /**
     * 获取工位下工单可选的工艺工序列表
     *
     * @param fid
     * @return
     */
    List<CraftProcedureEntity> getCraftProcedureListByFidAndWorkOrder(Integer fid, String workOrderNumber);

    List<CraftProcedureEntity> getCraftProcedureEntitiesByMaterialFid(Integer fid, String workOrderNumber);

    /**
     * 通过工艺id和工位类型获取工序列表
     *
     * @param craftId
     * @param facTypeName
     * @return
     */
    List<CraftProcedureEntity> getEntityByCraftIdAndFacType(Integer craftId, String facTypeName);

    /**
     * 导入工艺模板
     *
     * @param file
     */
    void importTemplateExcel(MultipartFile file);

    /**
     * 导出用户上传的模板
     *
     * @return
     */
    InputStream exportCraftTemplate() throws Exception;

    /**
     * 获取导入工艺模板
     *
     * @return
     */
    File getTransferTemplateFile();

    /**
     * @param workOrderNumbers
     * @return
     */
    List<CraftProcedureWorkOrderDTO> getCraftProcedureGroupByWorkOrder(List<String> workOrderNumbers);

    CraftRouteDTO compareCraftRoute(Integer oldCraftId, Integer newCraftId);

    void sortNextProcedure(Integer craftId);

    /**
     * 复制工艺工序数据
     *
     * @param craftId
     * @param craftProcedureEntity
     * @return
     */
    CraftProcedureEntity copyCraftProcedure(Integer craftId, CraftProcedureEntity craftProcedureEntity);

    /**
     * 工艺工序导入
     * dfs_2.0.1版本需求
     */
    void importCraftProcedureExcel(String fileName, InputStream inputStream, String username, Boolean isTemplate);

    /**
     * 工艺工序如果是一条直线,保证一条直线顺序后返回
     *
     * @param craftProcedures
     * @return
     */
    List<CraftProcedureEntity> sortCraftProceduresLine(List<CraftProcedureEntity> craftProcedures);

    /**
     * 通过物料code获取该物料工艺的所有工序
     * 工艺工序如果是一条直线,保证一条线顺序正确
     *
     * @param materialCode
     * @return
     */
    List<CraftProcedureEntity> listCraftProcedureByMaterialCode(String materialCode);

    void showName(List<CraftProcedureEntity> list);

    /**
     * 获取分组的工艺工序
     *
     * @param
     * @return
     */
    List<CraftProcedureWorkCenterGroupDTO> getProceduresGroupByWorkCenter(String craftCode);

    /**
     * 过滤 出关进工序
     *
     * @param procedureIds
     * @return
     */
    List<Integer> getSupCriticalProcedures(List<Integer> procedureIds);

    /**
     * 查找工位对应的工序
     *
     * @param craftId
     * @param modelId
     * @return
     */
    List<Integer> getCraftProcedureByFacModel(Integer craftId, Integer modelId);

    /**
     * 查找关键工序
     *
     * @param craftProcedureIds
     * @return
     */
    List<Integer> getCriticalProcedures(List<Integer> craftProcedureIds);

    /**
     * 设备配方参数导入模板下载
     *
     * @return
     */
    byte[] exportDeviceParameterTemplate();


    /**
     * 工艺工序-工序设备-配方参数导入
     *
     * @param filename
     * @param inputStream
     * @param username
     */
    void importDeviceParameterExcel(String filename, InputStream inputStream, String username);

    /**
     * 工艺工序工时导入
     */
    void importWorkHourExcel(String fileName, InputStream inputStream, String operationUsername);

    /**
     * 拿到该工艺工序下的最后一道工序
     *
     * @param
     * @return
     */
    CraftProcedureEntity getLastCraftProcedureEntity(List<CraftProcedureEntity> craftProcedureEntities);

    /**
     * 删除工艺路线的工序的校验
     *
     * @param craftProcedureId 工艺工序id
     * @return true--影响  false--不影响
     */
    Boolean checkCraftProcedureBeforeDelete(Integer craftProcedureId);

    void importInspectControllerExcel(String fileName, InputStream inputStream, String operationUsername);

    void importParameterExcel(String originalFilename, InputStream inputStream, String username);

    void importMaterialExcel(String originalFilename, InputStream inputStream, String username);

    List<CraftProcedureDTO> getProcedureList(CraftProcedureSelectDTO craftProcedureSelectDTO);

    ProcedureEntity getProcedure(Integer craftProcedureId);

    Page<CraftProcedureVO> craftProcedureList(CraftProcedureQueryDTO dto);

    /**
     * 是否是最后一道非委外工序
     * @param craftProcedureId
     * @return
     */
    Boolean isLastNoSubContractProcedure(Integer craftProcedureId);

    void updateCraftProcedureFile(CraftProcedureFileUpdateDTO dto);

    boolean checkLoop(List<CraftProcedureEntity> procedureList);

    void batchUpsertMaterial(CraftProcedureMaterialBatchUpsertDTO dto);

    void batchDeleteMaterial(List<Integer> ids);

    void batchUpsertMaterialUsed(CraftProcedureMaterialUsedBatchUpsertDTO dto);

    void batchDeleteMaterialUsed(List<Integer> ids);

    void batchUpsertDeviceType(CraftProcedureDeviceTypeBatchUpsertDTO dto);

    void batchDeleteDeviceType(List<Integer> ids);

    void batchUpsertProcessParameterConfig(CraftProcedureProcessParameterConfigBatchUpsertDTO dto);

    void batchDeleteProcessParameterConfig(List<Integer> ids);

    void batchUpsertProcessAssembly(CraftProcedureProcessAssemblyBatchUpsertDTO dto);

    void batchDeleteProcessAssembly(List<Integer> ids);

    void batchUpsertPost(CraftProcedurePostBatchUpsertDTO dto);

    void batchDeletePost(List<Integer> ids);

    void batchUpsertWorkHour(CraftProcedureWorkHourBatchUpdateDTO dto);

    void batchUpsertControllerConfig(CraftProcedureControllerConfigBatchUpdateDTO dto);

    void batchUpsertDefectScheme(CraftProcedureDefectSchemeBatchUpdateDTO dto);

    void batchUpsertMaintainScheme(CraftProcedureMaintainSchemeBatchUpdateDTO dto);

    Boolean isLastNoSubContractProcedureWorkOrder(String workOrderNumber);

}
