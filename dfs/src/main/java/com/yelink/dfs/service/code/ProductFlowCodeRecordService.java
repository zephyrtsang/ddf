package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeRecordImportDTO;
import com.yelink.dfs.entity.code.dto.TraceReportDTO;
import com.yelink.dfs.entity.code.dto.WorkOrderProcedureProcessDTO;
import com.yelink.dfs.entity.order.vo.WorkOrderTraceBarcodeVO;
import com.yelink.dfs.entity.screen.dto.FacilitiesDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordQueryDTO;
import com.yelink.dfs.open.v2.code.vo.ProductFlowCodeRecordVO;
import com.yelink.dfscommon.common.service.ExportDataExtendService;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import com.yelink.dfscommon.entity.dfs.UnqualifiedMaintainCountResultEntity;
import com.yelink.dfscommon.entity.dfs.barcode.RecordDTO;
import com.yelink.dfscommon.utils.PageData;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author yangyang
 * @Description 生产流水码
 * @Date 2022/3/31 14:38
 */
public interface ProductFlowCodeRecordService extends IService<ProductFlowCodeRecordEntity>, ExportDataExtendService {
    /**
     * 查询生产流水码列表
     *
     * @param codeRecordSelectDTO
     * @return
     */
    Page<ProductFlowCodeRecordEntity> list(CodeRecordSelectDTO codeRecordSelectDTO);

    /**
     * 详情
     *
     * @param id
     * @return
     */
    ProductFlowCodeRecordEntity getDetailById(Integer id);

    /**
     * 详情
     *
     * @param id
     * @return
     */
    ProductFlowCodeRecordEntity getSimpleDetailById(Integer id);

    /**
     * 按照条件进行导出
     *
     * @param workOrder       关联单号
     * @param startTime       开始时间
     * @param endTime         结束时间
     * @param productFlowCode 生产流水码
     * @param facName         工位名称
     * @param response
     * @deprecated  2.17.1版本废弃  由于导出大量数据会造成oom
     */
    @Deprecated
    void exportExcel(String workOrder, String startTime, String endTime, String productFlowCode, Integer facName, HttpServletResponse response) throws IOException;

    /**
     * 获取生产流水记录表中的工位列表
     *
     * @return
     */
    List<FacilitiesDTO> getFacList();


    /**
     * 统计工单不同工位的扫码数
     *
     * @param workOrderNumber
     * @param type
     * @return
     */
    Double getReportCount(String workOrderNumber, String type);

    /**
     * 刷新完成报工数据并报工
     *
     * @param productFlowCodeRecordEntity
     */
    void refreshCodeAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);

    /**
     * 同时刷新投入记录并报工
     * 同时刷新完成记录并报工
     *
     * @param productFlowCodeRecordEntity
     */
     void refreshCodeInputAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);

    /**
     * 添加条码报工记录-完成数
     *
     * @param productFlowCodeRecordEntity
     */
   void refreshCodeReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);
    /**
     * 刷新工单报工
     *
     * @param workOrderNumber
     */
     void reportLineMca(String workOrderNumber,Date date);


    /**
     * 刷新投入报工数据并报工
     *
     * @param productFlowCodeRecordEntity
     */
    void refreshCodeAndInput(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);
    /**
     * 刷新工单投入数
     *
     * @param workOrderNumber
     */
     void inputLine(String workOrderNumber,Date date);

    /**
     * 刷新工单不良数
     *
     * @param workOrderNumber
     */
    void unqualifiedLine(String workOrderNumber,Date date);



    /**
     * 取消报工数据并报工
     *
     * @param productFlowCodeRecordEntity
     */
   void cancelCodeUnqualifiedAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);
    /**
     * 取消条码不良记录
     *
     * @param productFlowCodeRecordEntity
     */
     void cancelCodeUnqualified(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);

    /**
     * 标记不良并报工
     * @param productFlowCodeRecordEntity
     */
    void refreshCodeUnqualifiedAndReport(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);

    /**
     * 添加条码报工记录-不良数
     *
     * @param productFlowCodeRecordEntity
     */
     void refreshCodeUnqualified(ProductFlowCodeRecordEntity productFlowCodeRecordEntity);

    /**
     * 获取追溯列表
     *
     * @param traceReportDTO
     * @return
     */
    Page<ProductFlowCodeEntity> traceReportList(TraceReportDTO traceReportDTO);

    /**
     * 获取生产过程信息列表
     *
     * @param productFlowCode
     * @return
     */
     Map<String, Object> getCourse(String productFlowCode);

    /**
     * 获取生产过程信息详情
     *
     * @param codeRecordId
     * @return
     */
    Map<String, Object> courseDetail(Integer codeRecordId);

    /**
     * 拿到条码的关联码，包括自己
     *
     * @return
     */
     Set<String> getRelevanceCodes(String code);

    /**
     * 工单追溯-生产追溯信息-工单成品码
     *
     * @param current
     * @param size
     * @param workOrderNumber
     * @param barcode
     * @return
     */
    PageData<WorkOrderTraceBarcodeVO> listWorkOrderTraceBarcode(Integer current, Integer size, String workOrderNumber, String barcode);


    /**
     * 标记过站记录为无效
     * @param disableRecordDTO
     */
    void disableRecordByFid(RecordDTO disableRecordDTO);
    /**
     * 标记过站记录为生效
     * @param build
     */
    void completeRecordByFid(RecordDTO build);

    List<ProductFlowCodeRecordImportDTO> convertToExportDTO(List<ProductFlowCodeRecordEntity> list);

    void updateEntityById(ProductFlowCodeRecordEntity entity);
    /**
     * 统计初次不良和待维修数量
     *
     * @param workOrderNumber
     * @return
     */
    UnqualifiedMaintainCountResultEntity selectFirstUnqualifiedAndMaintainCount(String workOrderNumber);


    /**
     * 分页查询数据
     * @param currentMinId
     * @param limit
     * @param codeRecordSelectDTO
     * @return
     */
    IPage<ProductFlowCodeRecordEntity> pageList(Integer currentMinId,Integer limit,  CodeRecordSelectDTO codeRecordSelectDTO );

    /**
     * 更新过站记录为状态
     *
     * @param codeRecordId
     * @param state
     */
    void updateRecordState(Integer codeRecordId, Integer state);


    /**
     * 查询过站记录
     * @param workOrderNumber
     * @param macStar
     * @param fid
     * @param complete
     * @return
     */
    ProductFlowCodeRecordEntity getBy(String workOrderNumber, String macStar, Integer fid, ProductFlowCodeRecordStateEnum complete);

    /**
     * 工序进度详情
     * @param workOrderNumber
     * @return
     */
    WorkOrderProcedureProcessDTO procedureProcess(String workOrderNumber);

    /**
     * 批次工序进度详情
     * @param productFlowCode
     * @return
     */
    List<WorkOrderProcedureProcessDTO> batchProcedureProcess(String productFlowCode);

    List<ProductFlowCodeRecordEntity> getRecordDetails(Integer minId);

    /**
     * 查询过站记录列表
     * @param dto
     * @return
     */
    Page<ProductFlowCodeRecordVO> getList(ProductFlowCodeRecordQueryDTO dto);

    /**
     * 生产订单工序过站进度详情
     * @param productOrderNumber
     * @return
     */
    List<List<ProcedureProcessVO>> productOrderProcedureProcess(String productOrderNumber);
}
