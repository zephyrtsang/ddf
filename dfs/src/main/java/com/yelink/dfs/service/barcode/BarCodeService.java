package com.yelink.dfs.service.barcode;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.barcode.dto.BarCodeQuantityVerifyDTO;
import com.yelink.dfs.entity.code.dto.BarCodeSelectDTO;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.open.v1.barcode.dto.BarCodeSimpleDTO;
import com.yelink.dfs.open.v1.barcode.dto.InsertBarCodeDTO;
import com.yelink.dfs.open.v1.barcode.dto.UpdateBarCodeDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeBatchDeleteDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeBatchUpdateDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeDetailQueryDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeInsertOrUpdateDTO;
import com.yelink.dfs.open.v2.barcode.dto.BarCodeQueryDTO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeBatchDeleteResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeBatchInsertResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeBatchUpdateResultVO;
import com.yelink.dfs.open.v2.barcode.vo.BarCodeSyncResultVO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
public interface BarCodeService extends IService<BarCodeEntity>{

    /**
     * 通过类型获取批次列表
     *
     * @param orderNumber
     * @param materialCode
     * @param current
     * @param size
     * @return
     */
    Page<BarCodeEntity> getListByOrder(String orderNumber, String materialCode, Integer current, Integer size);

    /**
     * 根据编码规则生成并新增批次
     *
     * @param entity
     */
    void generateAndAddBarCode(BarCodeEntity entity, com.yelink.oplog.context.RequestContextHelper.RequestContext context);

    /**
     * (对外接口)根据编码规则生成并新增批次
     *
     * @param entity
     * @return 生成的批次号列表
     */
    List<String> generateAndAddBarCodeByOpen(BarCodeEntity entity);

    /**
     * 同步批次
     * @param barCodeEntityList
     */
    void synBarCode(List<BarCodeEntity> barCodeEntityList);
    /**
     * 修改批次
     *
     * @param entity
     */
    BarCodeEntity updateBarCode(BarCodeEntity entity);

    void removeBarCode(Integer barCodeId);

    /**
     * 批量删除批次
     *
     * @param barCodeIds
     */
    void batchRemoveBarCode(List<Integer> barCodeIds);

    BarCodeEntity getDetail(Integer barCodeId);

    BarCodeEntity getBarCodeByCode(String barCode);

    /**
     * 导出excel
     *
     * @param barCodeIds
     * @param response
     */
    void exportExcel(String barCodeIds, HttpServletResponse response);

    /**
     * 批号列表
     *
     * @return
     */
    Page<BarCodeEntity> getList(BarCodeSelectDTO barCodeSelectDTO);

    /**
     * 批号简单列表
     *
     * @return
     */
    Page<BarCodeEntity> getSimpleList(BarCodeSelectDTO barCodeSelectDTO);

    /**
     * pad点击二维码打印
     *
     * @param barCodeSelectDTO
     * @return
     */
    PrintDTO print(BarCodeSelectDTO barCodeSelectDTO);

    /**
     * 通过编码查询物料批次数据
     *
     * @param scanCode
     * @return
     */
    BarCodeEntity getByBarCode(String scanCode);

    /**
     * 根据类型获取新增工单批次、采购批次、生产流水码、生产成品码的进度
     *
     * @param type
     * @return
     */
    String getDifferentBatchAndCodeProgress(String type, String relatedNumber);

    /**
     * 根据批次号获取简单详情
     *
     * @param
     * @return
     */
    BarCodeSimpleDTO getSimpleDetail(String barCode);

    /**
     * 批次标签打印打印前校验 标签是否已打印
     *
     * @param
     * @return
     */
    void judgeBeforePrint(BarCodeSelectDTO barCodeSelectDTO);

    /**
     * 在已知批次号的情况下新增批次
     *
     * @param barCodeInsertDTOS 批次新增对象
     * @return
     */
    void batchAddBarCode(List<InsertBarCodeDTO> barCodeInsertDTOS, String username);
    /**
     * 新增单据前进行批次数量校验
     *
     * @param quantityVerifyDTOS 数量校验实体
     * @return
     */
    CheckReportBackDTO quantityVerify(BarCodeQuantityVerifyDTO quantityVerifyDTOS);
    /**
     * 通过条件删除批次
     *
     * @param barCodeSelectDTO
     * @return
     */
    void deleteByCode(BarCodeSelectDTO barCodeSelectDTO);

    /**
     * 查询批次关联的单据号
     *
     * @param relatedType 关联单据类型
     * @return
     */
    List<String> getRelationNumberList(String relatedType, String relationNumber);

    void batchUpdateBarCode(List<UpdateBarCodeDTO> barCodeUpdateDTOS, String username);

    /**
     * 拿到批次计划总数
     */
    Map<String,BigDecimal> getBarCodeCount(String relatedType, String relationNumber);

    Page<BarCodeEntity> getList2(BarCodeQueryDTO dto);

    /**
     * 批量删除批次
     *
     * @param deleteDTO
     * @return
     */
    void batchDeleteBarCode(BarCodeBatchDeleteDTO deleteDTO);

    /**
     * 批量新增批次
     * 注意：已存在的批次号会返回失败信息
     *
     * @param dtos 包含批次列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    BarCodeBatchInsertResultVO batchInsertBarCodes(List<BarCodeInsertOrUpdateDTO> dtos);

    /**
     * 批量新增批次V2
     * 注意：已存在的批次号会返回失败信息
     *
     * @param dtos 包含批次列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    BarCodeBatchInsertResultVO batchInsertBarCodesV2(List<InsertBarCodeDTO> dtos);

    /**
     * 批量更新批次
     * 注意：只更新已存在的批次号，不存在的批次号会返回失败信息
     *
     * @param dto 包含批次列表的更新DTO
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    BarCodeBatchUpdateResultVO batchUpdateBarCodes(BarCodeBatchUpdateDTO dto);

    /**
     * 批量删除批次V2
     * 注意：删除前会进行完整的业务校验，删除失败会返回失败信息
     *
     * @param barCodes 批次号列表
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    BarCodeBatchDeleteResultVO batchDeleteBarCodesV2(List<String> barCodes);

    /**
     * 同步批次
     *
     * @param dtos 需要同步的批次列表
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    BarCodeSyncResultVO syncBarCodes(List<BarCodeInsertOrUpdateDTO> dtos);

    /**
     * 新增或更新批次
     *
     * @param entity 批次实体
     */
    void upsertBarCode(BarCodeEntity entity);

    /**
     * 批次详情
     *
     * @param dto 详情查询DTO
     * @return 批次详情
     */
    BarCodeEntity detailV2(BarCodeDetailQueryDTO dto);
}
