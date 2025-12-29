package com.yelink.dfs.service.feed;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.dto.BarCodeScanDTO;
import com.yelink.dfs.entity.code.dto.FeedRecordImportDTO;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.feed.dto.FeedRecordDto;
import com.yelink.dfs.entity.feed.dto.FeedSubmitDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.open.v1.feed.dto.FeedRecordSelectDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author yangyang
 * @Date 2022/3/29 18:03
 */
public interface FeedRecordService extends IService<FeedRecordEntity> {

    /**
     * 上料记录列表
     *
     * @param feedRecordSelectDTO
     * @return
     */
    Page<FeedRecordEntity> listRecord(FeedRecordSelectDTO feedRecordSelectDTO);

    /**
     * 导出上料记录
     *
     * @param feedRecordSelectDTO
     * @param response
     * @throws IOException
     */
    void exportExcel(FeedRecordSelectDTO feedRecordSelectDTO, HttpServletResponse response) throws IOException;

    List<FeedRecordImportDTO> convertToExportDTO(List<FeedRecordEntity> list);

    /**
     * 保存移动端上料记录提交的数据
     *
     * @param feedRecordDtoList
     */
    void saveFeedRecord(List<FeedRecordDto> feedRecordDtoList, Integer workOrderId, Integer facId, String username);


    /**
     * 工单追溯---物料追溯（上料记录信息）
     *
     * @param workOrderId
     * @param facId
     * @return
     */
    List<FeedRecordEntity> getFeedRecordInfoTrace(Integer workOrderId, Integer facId, Long startDate, Long endDate);

    /**
     * 上料记录小程序中通过批次获取批次信息
     *
     * @param barCode
     * @return
     */
    BarCodeScanDTO getBarCodeByCode(String barCode);


     void showStateAndName(FeedRecordEntity feedRecordEntity);

    /**
     * 添加上料记录并增加出库记录
     *
     * @param feedRecordEntity
     */
    void addFeedRecordAndOutDelivery(FeedRecordEntity feedRecordEntity);

    /**
     * 添加上料记录并增加出库记录
     *
     * @param feedRecordEntity
     */
    FeedRecordEntity addFeedRecord(FeedRecordEntity feedRecordEntity);

    /**
     * 批量添加上料记录
     *
     * @param feedRecordList
     */
    void addFeedRecordList(List<FeedRecordEntity> feedRecordList);

    /**
     * 删除上料记录
     * @param id
     * @return
     */
    FeedRecordEntity deleteFeedRecord(Integer id, String userName);

    /**
     * 解绑
     * @param id
     * @param newCodeRecordId
     * @param userName
     * @return
     */
    FeedRecordEntity unbind(Integer id, Integer newCodeRecordId, String userName);

    /**
     * 维修记录选择材料时拿到上料列表
     *
     * @param productFlowCode
     * @return
     */
    List<FeedRecordEntity> getFeedRecordByCode(String productFlowCode);


    Page<FeedRecordEntity> getFeedRecords(FeedRecordSelectDTO dto);

    /**
     * 拿到条码对应扫码记录
     *
     * @param productFlowCode
     * @return
     */
    List<Integer> getRecordIds(String productFlowCode);

    /**
     * 为上料记录赋予物料关联的属性
     * @param feedRecordEntity 记录
     * @param materialCode 物料编码
     */
    void buildFeedRecordMaterialProp(FeedRecordEntity feedRecordEntity, String materialCode);

    /**
     * 上料记录小程序
     * @param dto 入参
     */
    void recordSubmit(FeedSubmitDTO dto);

    /**
     * 一般工位机 - 扫码物料检查
     *
     * @param materialCheck
     * @param checkType
     * @param materialCodes
     * @param workOrderNumber
     * @param craftProcedureId
     */
    void scannerCheckMaterial(Boolean materialCheck, String checkType, String materialCodes, String workOrderNumber, Integer craftProcedureId);

    MaterialEntity feedScannerCheckMaterial(String checkType, String materialCode, String workOrderNumber, Integer craftProcedureId);
}
