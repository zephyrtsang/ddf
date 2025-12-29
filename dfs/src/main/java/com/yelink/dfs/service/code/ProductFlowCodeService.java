package com.yelink.dfs.service.code;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.dto.CodeInformationDTO;
import com.yelink.dfs.entity.code.dto.CodeRelevanceViewDTO;
import com.yelink.dfs.entity.code.dto.CodeRelevanceViewSelectDTO;
import com.yelink.dfs.entity.code.dto.CodeSelectDTO;
import com.yelink.dfs.entity.code.dto.CodeTargetDTO;
import com.yelink.dfs.entity.code.dto.CodeTargetSubmitDTO;
import com.yelink.dfs.entity.code.dto.FlowCodeInformationDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.dto.CheckDeleteDTO;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfs.entity.product.dto.ProductFlowJudgeDTO;
import com.yelink.dfs.entity.target.record.dto.BindBatchDTO;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.open.v2.code.dto.CodeBatchDeleteDTO;
import com.yelink.dfs.open.v2.code.dto.CodeDetailSelectDTO;
import com.yelink.dfs.open.v2.code.dto.CodeRelevanceV2DTO;
import com.yelink.dfscommon.dto.BatchGenerateCodeDTO;
import com.yelink.dfscommon.dto.BatchGenerateCodeReqDTO;
import com.yelink.dfscommon.dto.BodeSelectDTO;
import com.yelink.dfscommon.entity.dfs.CheckReportDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import org.springframework.scheduling.annotation.Async;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author yangyang
 * @Description 生产流水码
 * @Date 2022/3/31 14:38
 */
public interface ProductFlowCodeService extends IService<ProductFlowCodeEntity>{
    /**
     * 查询生产流水码列表
     *
     * @param
     * @return
     */
    Page<ProductFlowCodeEntity> list(ProductFlowCodeSelectDTO productFlowCodeSelectDTO);

    /**
     * 获取条码类型
     * @param id
     * @return
     */
    ProductFlowCodeEntity getDetailById(Integer id);

    /**
     * 查询生产流水码列表(含过站记录，如无必要不调用!!!，换成list)
     */
    Page<ProductFlowCodeEntity> listAndShowRecords(ProductFlowCodeSelectDTO productFlowCodeSelectDTO);

    /**
     * 查询工单是用的订单还是生产流水码
     *
     * @param workerOrderNumber
     * @return
     */
     Map<String, String> getRelationType(String workerOrderNumber);

        /**
         * 获取订单工艺工序列表
         * @param orderNumber
         * @return
         */
      List<CraftProcedureEntity> getCraftProcedureListByOrderNumber(String orderNumber);

    /**
     * 获取工单工艺工序列表
     *
     * @param workOrderNumber
     * @return
     */
     List<CraftProcedureEntity> getCraftProcedureListByWorkOrder(String workOrderNumber);

    /**
     * 获取工单工艺工序列表(被勾选工序)
     *
     * @param workOrderNumber
     * @return
     */
     List<CraftProcedureEntity> getUsedCraftProcedureListByWorkOrder(String workOrderNumber);

    /**
     * 新增生产流水码
     *
     * @param entity
     */
    void addProductionCode(ProductFlowCodeEntity entity, String userName);

    @Async
    void batchAddProductionCode(List<ProductFlowCodeEntity> list, String userName);

    /**
     * 批量新增单品码
     *
     * @param list
     * @return
     */
    void batchAddProductionCode(List<ProductFlowCodeEntity> list, boolean isBatch, String userName);

    /**
     * 批量新增生产流水码
     *
     * @param flowCodeList
     * @param relationNumber
     */
    void batchAddProductFlowCode(List<ProductFlowCodeEntity> flowCodeList, String relationNumber);

    /**
     * 批量新增流水码
     *
     * @param flowCodeList
     */
    void batchAddCommonProductFlowCode(List<ProductFlowCodeEntity> flowCodeList);

    /**
     * 新增生产流水码
     *
     * @param entity
     */
    void addProductFlowCode(ProductFlowCodeEntity entity);


    /**
     * 删除流水码校验
     *
     * @param id
     */
    CheckDeleteDTO checkRemoveProductFlowCode(Integer id);

    /**
     * 删除生产流水码
     *
     * @param id
     */
    void removeProductFlowCode(Integer id);

    /**
     * 生产流水码导出excel
     *
     * @param productFlowCodeSelectDTO
     * @param response
     */
    void exportExcel(ProductFlowCodeSelectDTO productFlowCodeSelectDTO, HttpServletResponse response) throws IOException;

    void batchShowStateAndName(List<ProductFlowCodeEntity> list, List<String> queryAddition);

    /**
     * 根据流水号获取流水码,成品码
     *
     * @return
     */
    ProductFlowCodeEntity getByProductFlowCode(String productFlowCode);


    /**
     * 批量更新对象
     *
     * @param productFlowCodeDTO
     */
    void updateBatchEntity(ProductFlowCodeSelectDTO productFlowCodeDTO);


    /**
     * 生产流水码分页条件打印
     *
     * @return
     */
    PrintDTO print(ProductFlowCodeSelectDTO productFlowCodeDTO);


    /**
     * 自动扫码条码解析
     *
     * @param code 条码号
     * @param type 条码类型
     * @return
     */
    ProductFlowCodeEntity analysisCode(String code, Integer type, String workOrderNumber);

    /**
     * 校验生产流水码是否是该工单的
     *
     * @param productFlowCode
     * @param workOrderNumber
     * @return
     */
    Boolean checkProductFlowCode(String productFlowCode, String workOrderNumber);


    /**
     * 同步单品码
     *
     * @param productFlowCodeEntityList
     */
    void synProductFlowCode(List<ProductFlowCodeEntity> productFlowCodeEntityList,String userName);

    /**
     * 获取当前工位对应的产线上最新投产的工单流水码
     *
     * @param fid 工位id
     * @return
     */
    WorkOrderEntity getNewestFlowCode(Integer fid, String workOrderNumber);

    /**
     * 增加条码关联关系
     *
     * @param codeRelevanceEntity
     */
    void relevanceCode(CodeRelevanceEntity codeRelevanceEntity);

    /**
     * 删除条码关系
     *
     * @param codeRelevanceEntity
     */
    void removeRelevance(CodeRelevanceEntity codeRelevanceEntity);

    /**
     * 删除所有关联条码关系
     * @param codeRelevanceEntity
     */
    void removeAllRelevance(CodeRelevanceEntity codeRelevanceEntity);

    String getRelationByFlowCode(String flowCode);


    ProductFlowJudgeDTO JudgeFlowCode(String flowCode, Integer workCenterId, Integer lineId, Integer teamId, Integer deviceId) throws ParseException;

    /**
     * 刷新条码投入产出时间
     *
     * @param productFlowCodeEntity
     * @param time
     */
    void refreshReportTime(ProductFlowCodeEntity productFlowCodeEntity, Date time);


    /**
     * 根据条码已经工位号找到对应工单
     *
     * @param code
     * @param fid
     * @return
     */
    WorkOrderEntity getByProductFlowCodeAndFid(String code, Integer fid);

    /**
     * 根据流水码和生产基本单元查询工单
     * @param productFlowCode 条码号
     * @param productBasicUnitId 生产基本单元
     * @return
     */
    WorkOrderEntity getWorkOrderByCodeAndProductionBasicUnit(String productFlowCode, Integer productBasicUnitId);

    /**
     * 根据订单好以及工位号找到对应工单
     *
     * @param productOrderNumber
     * @param fid
     * @return
     */
    WorkOrderEntity getWorkOderByOrderNumberAndFid(String productOrderNumber, Integer fid);

    /**
     * 删除流水码
     *
     * @param code
     * @param workOrderNumber
     * @return
     */
    void deleteByCode(String code, String workOrderNumber);

    /**
     * 分页查询当前导出任务列表 （包括子物料）
     *
     * @param currentPage
     * @param pageSize
     * @return
     */
    IPage<ExcelTask> detailTaskPage(Integer currentPage, Integer pageSize);

    /**
     * 分页查询当前导出任务列表 （包括子物料）
     *
     * @param currentPage
     * @param pageSize
     * @return
     */
    IPage<ExcelTask> relevanceTaskPage(Integer currentPage, Integer pageSize);

    /**
     * 查询 BOM详细信息导入进度 （包括子物料）
     *
     * @return
     */
    ExcelTask detailListTaskById(Long taskId);

    ExcelTask detailRelevanceTaskById(Long taskId);

    /**
     * 根据条码找到对应工单
     *
     * @param productFlowCode 条码
     * @return
     */
    List<WorkOrderEntity> getWorkOrderByProductFlowCode(String productFlowCode);

    /**
     * 根据单号列表查询流水码生成数量
     *
     * @param dto
     * @return
     */
    List<BatchGenerateCodeDTO> generateCount(BatchGenerateCodeReqDTO dto);

    /**
     * 数量校验
     *
     * @param checkReportDTO
     * @return
     */
    CheckReportBackDTO checkNum(CheckReportDTO checkReportDTO);

    /**
     * 单品码打印前校验 标签是否已打印
     *
     * @param
     * @return
     */
    void judgeBeforePrint(ProductFlowCodeSelectDTO productFlowCodeDTO);

    /**
     * 自动生成码
     *
     * @param list
     */
    @Async
    void autoGenerate(List<BatchGenerateCodeDTO> list);

    /**
     * 流水码关联批次
     *
     * @param bindBatchDTO
     * @return
     */
    void bindBatch(BindBatchDTO bindBatchDTO);


    /**
     * 获取关联条码
     *
     * @param code
     * @return
     */
    List<CodeRelevanceEntity> listRelevance(String code);

    /**
     * 查询流水码关联的单据号
     *
     * @param relatedType 关联单据类型
     * @return
     */
    List<String> getRelationNumberList(String relatedType, String relationNumber);

    /**
     * 成品信息列表
     *
     * @param codeSelectDTO
     * @return
     */
    List<CodeInformationDTO> listCodeInforMation(BodeSelectDTO codeSelectDTO);


     Set<String> getFirstRelevanceCodes( Set<String> codes, Set<String> resultSet,Set<String> totalCode) ;

    /**
     * 查询条码关联关系树
     * @param code
     * @return
     */
     List<ProductFlowCodeEntity> getRelevanceCodesTree(String code);

    /**
     * 设置条码后续关联关系树
     * @param productFlowCodeEntityList
     */
     void setRelevanceCodesTree(List<ProductFlowCodeEntity> productFlowCodeEntityList,Set<String> totalCodes);

    /**
     * 设置条码后续关联关系树
     * @param productFlowCodeEntityList
     * @param totalCodes
     * @param selectType
     */
    void setRelevanceCodesTree(List<ProductFlowCodeEntity> productFlowCodeEntityList, Set<String> totalCodes, List<ProductFlowCodeEntity> totalList, String selectType);

    void importCodeExcel(String filename, InputStream inputStream, String username);


    /**
     * 获取导入进度
     * @return
     */
    String getExcelImportProgress();

    /**
     * 单品码导出
     * @param response
     * @param selectDTO
     */
     void export(HttpServletResponse response, ProductFlowCodeSelectDTO selectDTO) throws IOException ;



    /**
     * 导出查询列表
     *
     * @param productFlowCodeSelectDTO
     * @return
     */
     Page<ProductFlowCodeEntity> exportList(ProductFlowCodeSelectDTO productFlowCodeSelectDTO);

    /**
     * 同步条码属性(无过站记录)
     */
     void sysCodeTarget(List<CodeTargetDTO> codeTargetDTOList);

    /**
     * 获取条码信息
     *
     * @param codeSelectDTO
     * @return
     */
      FlowCodeInformationDTO getCodeInformation(CodeSelectDTO codeSelectDTO);

    /**
     * 从mongdb获取条码的关联属性
     *
     * @param productFlowCodeEntity
     * @return
     */
     Map<String,String> getCodeTargetMap(ProductFlowCodeEntity productFlowCodeEntity);

    Map<String,Map<String,String>> getCodeExtendMap(List<String> productFlowCodeList);

    /**
     * 从mongdb获取条码的关联属性
     *
     * @param productFlowCodeList
     * @return
     */
    Map<String,Map<String,String>> listCodeTargetMap(List<String> productFlowCodeList,Integer materialType);

    /**
     * 添加条码属性
     */
    void addCodeTarget(List<CodeTargetSubmitDTO> submitList);

    /**
     * 条码关联视图
     * @param dto
     * @return
     */
    List<CodeRelevanceViewDTO> codeRelevanceView(CodeRelevanceViewSelectDTO dto);

    /**
     * 批量增加条码关联关系
     * @param dtos
     */
    void relevanceCodes(List<CodeRelevanceV2DTO> dtos);

    void removeRelevances(List<CodeRelevanceV2DTO> dtos);

    /**
     * 查询条码详情
     * @param dto
     * @return
     */
    ProductFlowCodeEntity detail(CodeDetailSelectDTO dto);

    void batchDelete(CodeBatchDeleteDTO dto);

    void batchUpdate(List<ProductFlowCodeEntity> list, Boolean isUpsert);
}
