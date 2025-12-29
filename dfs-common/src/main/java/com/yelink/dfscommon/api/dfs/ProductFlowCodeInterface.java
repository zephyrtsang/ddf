package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.dfs.MaintainBatchDTO;
import com.yelink.dfscommon.dto.dfs.MaintainSubmitDTO;
import com.yelink.dfscommon.dto.dfs.ProductFlowCodeAddFeedRecordDTO;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeEntity;
import com.yelink.dfscommon.entity.dfs.barcode.RecordDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.FlowCodeSaveDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.GeneralSubmitDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @description: 物料批次
 * @author: shuang
 * @time: 2022/4/13
 */
@FeignClient(value = "dfs", path = "/api")
public interface ProductFlowCodeInterface {
    /**
     * 获取流水码
     *
     * @param productFlowCode
     * @param relationNumber
     * @return
     */
    @GetMapping("/inner/product_flow_code/get/product/flow/code")
    ResponseData getProductFlowCodeByCode(@RequestParam String productFlowCode, @RequestParam(required = false) String relationNumber);

    /**
     * 获取流水码
     *
     * @param type
     * @param relationNumber
     * @return
     */
    @GetMapping("/inner/product_flow_code/get/product/flow/codes")
    ResponseData getProductFlowCodes(@RequestParam String relationNumber, @RequestParam Integer type);

    /**
     * 批量添加工单流水码
     *
     * @param relationNumber
     * @param flowCodeList
     * @return
     */
    @RequestMapping("/inner/product_flow_code/batch/add")
    ResponseData batchAddProductFlowCode(@RequestParam String relationNumber,
                                         @RequestBody List<ProductFlowCodeEntity> flowCodeList);

    /**
     * 批量添加流水码
     *
     * @param flowCodeList
     * @return
     */
    @RequestMapping("/inner/product_flow_code/common/batch/add")
    ResponseData batchAddCommonProductFlowCode(@RequestBody List<ProductFlowCodeEntity> flowCodeList);

    /**
     * 添加流水码
     *
     * @param entity
     * @return
     */
    @RequestMapping("/inner/product_flow_code/add")
    ResponseData addProductFlowCode(@RequestBody ProductFlowCodeEntity entity);

    /**
     * 新增条件生效的过站记录
     *
     * @param productFlowCodeEntity
     * @param fid
     * @param craftProcedureId
     * @return
     */
    @RequestMapping("/inner/machine/general/scanner")
    ResponseData addProductFlowCode(@RequestBody ProductFlowCodeEntity productFlowCodeEntity,
                                    @RequestParam Integer fid,
                                    @RequestParam Integer craftProcedureId);

    /**
     * 添加上料记录
     *
     * @param addFeedRecordDTO
     * @return
     */
    @PostMapping("/inner/add/feed/records")
    ResponseData addFeedRecords(@RequestBody ProductFlowCodeAddFeedRecordDTO addFeedRecordDTO);

    /**
     * 添加维修记录
     *
     * @param maintainSubmitDTO
     * @return
     */
    @RequestMapping("/inner/add/maintain/record")
    ResponseData addMaintainRecord(@RequestBody MaintainSubmitDTO maintainSubmitDTO);

    /**
     * 新增失效状态的过站记录
     *
     * @param productFlowCodeEntity
     * @param fid
     * @param craftProcedureId
     * @return
     */
    @RequestMapping("/inner/add/disable/product/flow/record")
    ResponseData addDisableProductFlowRecord(@RequestBody ProductFlowCodeEntity productFlowCodeEntity,
                                             @RequestParam Integer fid,
                                             @RequestParam(required = false) Integer craftProcedureId);

    /**
     * 新增条件失败的过站记录
     *
     * @param productFlowCodeEntity
     * @param fid
     * @param craftProcedureId
     * @return
     */
    @RequestMapping("/inner/add/disable/record")
    ResponseData addDisableProductFlowCode(@RequestBody ProductFlowCodeEntity productFlowCodeEntity,
                                           @RequestParam Integer fid,
                                           @RequestParam Integer craftProcedureId);

    /**
     * 标记过站记录为失效
     *
     * @param build
     * @return
     */
    @RequestMapping("/inner/record/by")
    ResponseData disableRecordByFid(@RequestBody RecordDTO build);

    /**
     * 标记过站记录为生效
     *
     * @param build
     * @return
     */
    @RequestMapping("/inner/complete/record/by")
    ResponseData completeRecordByFid(@RequestBody RecordDTO build);


    /**
     * 增加过站记录与其他码的关联关系
     *
     * @param codeRelevanceEntity ： code 过站记录流水码   relevanceCode  其他码
     * @return
     */
    @RequestMapping("inner/relevance/code")
    ResponseData relevanceCode(@RequestBody CodeRelevanceEntity codeRelevanceEntity);

    /**
     * 删除条码关系
     *
     * @param codeRelevanceEntity ： code 过站记录流水码   relevanceCode  其他码
     * @return
     */
    @RequestMapping("inner/relevance/remove")
    ResponseData removeRelevance(@RequestBody CodeRelevanceEntity codeRelevanceEntity);

    /**
     * 校验对应的产品流水码流转到当前工序过站是否合法
     * 1、前面的关键工序是否过站
     * 2、当前工序是否过站是否允许重复过站
     *
     * @param addFlowCodeDTO
     * @return
     */
    @RequestMapping("inner/check/add/code")
    ResponseData checkAddProductFlowCode(@RequestBody AddFlowCodeDTO addFlowCodeDTO);

    /**
     * 质检工位机添加扫码记录
     *
     * @param addFlowCode
     * @return
     */
    @RequestMapping("inner/add/code/record/quality")
    ResponseData addCodeRecordQuality(@RequestBody AddFlowCodeDTO addFlowCode);

    /**
     * 新增一条流水码记录
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/add/flow_code")
    ResponseData addFlowCode(@RequestBody FlowCodeSaveDTO dto);

    /**
     * 删除流水码
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/delete/flow/code")
    ResponseData deleteFlowCode(@RequestParam String productFlowCode);

    /**
     * 批量删除流水码
     *
     * @param codeList
     */
    @RequestMapping("/inner/delete/flow/code/batch")
    ResponseData deleteFlowCodeBatch(@RequestBody List<String> codeList);

    /**
     * 新增流水码
     *
     * @param productFlowCodeEntity
     * @param userName
     * @return
     */
    @RequestMapping("/inner/add/product/flow/code")
    ResponseData addProductFlowCode(@RequestBody ProductFlowCodeEntity productFlowCodeEntity, @RequestParam String userName);

    /**
     * 获取工艺工序对应检测项
     *
     * @param fid
     * @param craftProcedureId
     * @return
     */
    @RequestMapping("/inner/list/procedure/inspection")
    ResponseData listProcedureInspection(@RequestParam Integer fid, @RequestParam Integer craftProcedureId);

    /**
     * 计算各个指标项的结果，符合或者不符合
     *
     * @param list
     * @return
     */
    @RequestMapping("/inner/check/item")
    ResponseData checkItem(@RequestBody List<ProcedureInspectionConfigEntity> list);

    /**
     * 过站记录指标提交
     *
     * @param list
     * @return
     */
    @RequestMapping("/inner/general/submit")
    ResponseData generalSubmit(@RequestBody GeneralSubmitDTO list);

    /**
     * 删除流水码
     * @param code
     * @param workOrderNumber
     * @return
     */
    @RequestMapping("/inner/delete/code")
    ResponseData removeByCode(@RequestParam String code,  @RequestParam String workOrderNumber);

    /**
     * 查询扫码记录
     * @param id
     * @return
     */
    @RequestMapping("/inner/get/record")
    ResponseData getRecord(@RequestParam Integer id);

    /**
     * 更新过站记录为状态
     *
     * @param codeRecordId
     * @return
     */
    @RequestMapping("/inner/record/update/state")
    ResponseData updateRecordState(@RequestParam Integer codeRecordId, @RequestParam Integer state);


    /**
     * 批量返工
     * @param maintainBatchDTO
     * @return
     */
    @RequestMapping("/inner/rework/batch")
    ResponseData maintainBatch(@RequestBody MaintainBatchDTO maintainBatchDTO);

    /**
     * 查询过站记录
     * @param productFlowCode
     * @param fid
     * @param state
     * @return
     */
    @GetMapping("/inner/record/list")
    ResponseData getRecords(@RequestParam String productFlowCode, @RequestParam Integer fid, @RequestParam Integer state);

    /**
     * 查询过站记录
     * @param minId
     * @return
     */
    @GetMapping("/inner/record/detail/list")
    ResponseData getRecordDetails(@RequestParam Integer minId);

    /**
     * 获取单个条码属性
     * @param productFlowCode
     * @return
     */
     @RequestMapping("/inner/get/code/target/map")
     ResponseData getCodeTargetMap(@RequestParam String productFlowCode);

    @RequestMapping("/inner/list/code/target/map")
     ResponseData listCodeTargetMap(@RequestBody List<String> productFlowCodeList);
}
