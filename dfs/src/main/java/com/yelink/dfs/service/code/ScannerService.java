package com.yelink.dfs.service.code;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.*;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.dto.AddRecordListDTO;
import com.yelink.dfs.open.v1.code.dto.UpdateCodeRecordDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.FidNewestResultDTO;
import com.yelink.dfscommon.dto.dfs.MaintainBatchDTO;
import com.yelink.dfscommon.dto.dfs.ProductFlowCodeAddFeedRecordDTO;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeResultEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeBatchDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.GeneralSubmitDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author yangyang
 * @Description 生产流水码
 * @Date 2022/3/31 14:38
 */
public interface ScannerService {

    /**
     * 添加过站记录
     *
     * @param addFlowCodeDTO
     */
    ProductFlowCodeRecordEntity addCodeRecord(AddFlowCodeDTO addFlowCodeDTO);


    /**
     * 一般工位机-扫码
     *
     * @param addFlowCodeDTO
     */
    ProductFlowCodeResultEntity addCodeRecordGeneral(AddFlowCodeDTO addFlowCodeDTO);

    /**
     * 添加过站记录和追溯信息--只做追溯，不做控制
     */
     ProductFlowCodeResultEntity addRecordAndSubmit(GeneralSubmitDTO generalSubmitDTO);

    /**
     * 检查扫码合法
     *
     * @param addFlowCodeDTO
     */
    ProductFlowCodeResultEntity checkAddCodeRecord(AddFlowCodeDTO addFlowCodeDTO);

    ProductFlowCodeEntity addProductFlowCode(String productFlowCode, String workOrderNumber, String materialCode, String userName);

    /**
     * 新增流水码
     *
     * @param productFlowCode
     * @param workOrderNumber
     * @param type
     * @param userName
     * @return
     */
    ProductFlowCodeEntity addProductFlowCode(String productFlowCode, String workOrderNumber,String materialCode, Integer type, String userName);

    /**
     * 新增订单流水码
     * @param productFlowCode
     * @param workOrderNumber
     * @param materialCode
     * @param userName
     * @return
     */
    ProductFlowCodeEntity addOrderProductCode(String productFlowCode, String workOrderNumber, String materialCode, String userName);

    /**
     * 绑定流水码并且添加扫码记录
     */
    ProductFlowCodeResultEntity buildingAndAdd(String code, String workOrderNumber, Integer fid, Integer craftProcedureId, String userName);

    /**
     * 获取工序的上一级关键工序(递归)
     *
     * @param craftProcedureEntity
     * @return
     */
    Set<Integer> getKeyProcedures(CraftProcedureEntity craftProcedureEntity, Map<Integer, Integer> map);

    /**
     * 获取工艺工序后的所有工艺工序（包括自己）
     *
     * @param craftProcedureEntity
     * @return
     */
    Set<Integer> getLastProcedures(CraftProcedureEntity craftProcedureEntity, List<CraftProcedureEntity> list, Map<Integer, Integer> map);

    /**
     * 一般工位机-提交
     *
     * @param generalSubmitDTO
     */
    void generalSubmit(GeneralSubmitDTO generalSubmitDTO);

    /**
     * 维修工位机-扫码
     */
    Map<String, Object> scannerMaintain(String productFlowCode,Integer fid);

    /**
     * 维修工位机-提交
     *
     * @param maintainSubmitDTO
     */
    void maintainSubmit(MaintainSubmitDTO maintainSubmitDTO);

    /**
     * 获取工艺工序对应检测项
     *
     * @param craftProcedureId
     * @return
     */
    List<ProcedureInspectionConfigEntity> listProcedureInspection(Integer craftProcedureId, Integer fid);


    /**
     * 计算各个指标项的结果，符合或者不符合
     *
     * @param procedureInspectionConfigEntity
     */
    boolean checkItem(ProcedureInspectionConfigEntity procedureInspectionConfigEntity);

    /**
     * 获取老化工位机的老化列表
     *
     * @param fid
     * @return
     */
    List<ProductFlowCodeRecordEntity> getOldList(Integer fid);

    /**
     * 提交老化记录
     *
     * @param id
     */
    void submitOldRecord(Integer id, Date date);


    /**
     * 维修工位获取维修可返回工序
     *
     * @param productFlowCode
     * @return
     */
    List<CraftProcedureEntity> getMaintainBackProcedures(String productFlowCode, String workOrderNumber);

    /**
     * 添加上料记录
     *
     * @param addFeedRecordDTO
     */
    void addFeedRecord(ProductFlowCodeAddFeedRecordDTO addFeedRecordDTO);

    /**
     * 获取工单最近绑定10条流水码
     *
     * @param workOrderNumber
     * @return
     */
    List<ProductFlowCodeEntity> listProductFlowCodeByWorkOrder(String workOrderNumber);

    /**
     * 撤销单品码绑定记录
     *
     * @param productFlowCode
     * @param fid
     */
    void repealBuildingCode(String productFlowCode, Integer fid, String userName);

    /**
     * 君兰 RF检测工位机、电声检测工位机-确认并提交
     *
     * @param submits
     * @param username
     */
    void confirmAndSubmit(List<DetectionSubmitDTO> submits, String username);

    /**
     * 维修工位机添加扫码记录
     *
     * @param productFlowCode
     * @param fid
     * @param userName
     * @param maintianType
     * @param backCraftProcedureId
     * @param teamId
     * @return
     */
    ProductFlowCodeRecordEntity addCodeRecordMaintain(String productFlowCode, Integer fid, String userName, Integer maintianType, Integer backCraftProcedureId, Integer craftProcedureId, String workOrderNumberTemp,Integer teamId);

    /**
     * 批量添加条码记录
     *
     * @param addRecordListDTO
     */
    void addCodeRecordList(AddRecordListDTO addRecordListDTO);

    /**
     * 质检工位机添加扫码记录 - 无工艺工序
     *
     * @param addFlowCodeDTO
     * @return
     */
    ProductFlowCodeResultEntity addCodeRecordQuality(AddFlowCodeDTO addFlowCodeDTO);


    /**
     * 批量添加质检过站记录
     *
     * @param addFlowCodeBatchDTO
     * @return ProductFlowCodeRecordEntity
     */
     void addCodeRecordQualityBatch(AddFlowCodeBatchDTO addFlowCodeBatchDTO);

    /**
     * 关键工序检查
     *
     * @param relevanceCodes       关联条码
     * @param craftProcedureEntity 工艺工序
     */
     void checkJump(Set<String> relevanceCodes, CraftProcedureEntity craftProcedureEntity);
    /**
     * 判断维修质检,返回该工序后的所有工序
     *
     * @param relevanceCodes       关联条码
     * @param craftProcedureEntity 工艺工序
     */
     Set<Integer> checkMaintainAndQuality(Set<String> relevanceCodes, CraftProcedureEntity craftProcedureEntity);
    /**
     * 批量返修
     *
     * @param maintainBatchDTO
     * @return
     */
    Integer maintainBatch(MaintainBatchDTO maintainBatchDTO);

    /**
     * 扫码工位机-扫码
     *
     * @param productFlowCode
     * @param procedureId
     * @return
     */
    ScannerRespDTO scanner(String productFlowCode, Integer procedureId, String userName);

    /**
     * 扫码工位机-报工
     *
     * @param dto
     */
    void scannerReport(ScannerReportDTO dto);

    /**
     * 包装工位机-提交
     *
     * @param productFlowCode 流水码
     * @param finishedProductCode 成品码
     * @param fid 工位iD
     * @param craftProcedureId 工艺工序id
     * @param userName 操作人
     */
    void addProductFlowCodePackaging(String productFlowCode, String finishedProductCode, Integer fid, Integer craftProcedureId, String userName);

    /**
     * 工序控制校验
     *
     * @param codeRecordInformationDTO 基础信息
     * @param relevanceCodes           关联条码
     * @param addFlowCodeDTO
     */
     void checkProcedureController(CodeRecordInformationDTO codeRecordInformationDTO, Set<String> relevanceCodes, AddFlowCodeDTO addFlowCodeDTO);


    /**
     * 返修并报工
     * @param barCode
     * @param fid
     * @param username
     * @param maintianType
     * @param backCraftProcedureId
     * @param craftProcedureId
     * @param workOrderNumberTemp
     * @param teamId
     */
    ProductFlowCodeRecordEntity addCodeRecordMaintainAndRefreshReport(String barCode, Integer fid, String username, Integer maintianType, Integer backCraftProcedureId, Integer craftProcedureId, String workOrderNumberTemp, Integer teamId);

    /**
     * 获取老化检验工位机的老化列表
     *
     * @param productFlowCode
     * @param isAutoCommit
     * @return
     */
    Map<String,Object> listOldCheckRecord(String productFlowCode, Boolean isAutoCommit);


    /**
     * 老化检验工位机-提交
     *
     * @param generalSubmitDTO
     */
    void oldCheckSubmit(GeneralSubmitDTO generalSubmitDTO,String userName);

    /**
     * 扫码查工单号
     * @param addFlowCodeDTO
     * @return
     */
    String getWorkOrderNumber(AddFlowCodeDTO addFlowCodeDTO);

    /**
     * 获取扫码工单信息
     *
     * @param fid
     * @param workOrderNumber
     * @param craftProcedureId
     * @return
     */
    FidNewestResultDTO getWorkOrderInformation(Integer fid, String workOrderNumber, Integer craftProcedureId);

    /**
     * 修改过站记录
     *
     * @param updateCodeRecordDTO
     */
     void updateCodeRecord(UpdateCodeRecordDTO updateCodeRecordDTO);
}
