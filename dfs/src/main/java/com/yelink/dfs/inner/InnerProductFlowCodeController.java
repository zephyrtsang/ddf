package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.code.ScannerService;
import com.yelink.dfscommon.api.dfs.ProductFlowCodeInterface;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.dto.dfs.MaintainBatchDTO;
import com.yelink.dfscommon.dto.dfs.MaintainSubmitDTO;
import com.yelink.dfscommon.dto.dfs.ProductFlowCodeAddFeedRecordDTO;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeEntity;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeResultEntity;
import com.yelink.dfscommon.entity.dfs.barcode.RecordDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.FlowCodeSaveDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.GeneralSubmitDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

import static com.yelink.dfscommon.pojo.ResponseData.success;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
@Slf4j
public class InnerProductFlowCodeController implements ProductFlowCodeInterface {

    private final ProductFlowCodeService productFlowCodeService;
    private final ScannerService scannerService;
    private final ProductFlowCodeRecordService productFlowCodeRecordService;
    private final RedisTemplate redisTemplate;

    @Override
    public ResponseData getProductFlowCodeByCode(String productFlowCode, String relationNumber) {
        com.yelink.dfs.entity.code.ProductFlowCodeEntity one = productFlowCodeService.lambdaQuery()
                .eq(com.yelink.dfs.entity.code.ProductFlowCodeEntity::getProductFlowCode, productFlowCode)
                .eq(StringUtils.isNotBlank(relationNumber), com.yelink.dfs.entity.code.ProductFlowCodeEntity::getRelationNumber, relationNumber)
                .one();
        return ResponseData.success(one);
    }

    @Override
    public ResponseData getProductFlowCodes(String relationNumber, Integer type) {
        List<com.yelink.dfs.entity.code.ProductFlowCodeEntity> list = productFlowCodeService.lambdaQuery().eq(com.yelink.dfs.entity.code.ProductFlowCodeEntity::getRelationNumber, relationNumber)
                .eq(com.yelink.dfs.entity.code.ProductFlowCodeEntity::getType, type)
                .orderByAsc(com.yelink.dfs.entity.code.ProductFlowCodeEntity::getId)
                .list();
        return ResponseData.success(list);
    }

    @Override
    public ResponseData batchAddProductFlowCode(String relationNumber, List<ProductFlowCodeEntity> flowCodeList) {
        List<com.yelink.dfs.entity.code.ProductFlowCodeEntity> productFlowCodes = JacksonUtil.convertArray(flowCodeList, com.yelink.dfs.entity.code.ProductFlowCodeEntity.class);
        productFlowCodeService.batchAddProductFlowCode(productFlowCodes, relationNumber);
        return success();
    }

    @Override
    public ResponseData batchAddCommonProductFlowCode(List<ProductFlowCodeEntity> flowCodeList) {
        List<com.yelink.dfs.entity.code.ProductFlowCodeEntity> productFlowCodes = JacksonUtil.convertArray(flowCodeList, com.yelink.dfs.entity.code.ProductFlowCodeEntity.class);
        productFlowCodeService.batchAddCommonProductFlowCode(productFlowCodes);
        return success();
    }

    @Override
    public ResponseData addProductFlowCode(ProductFlowCodeEntity entity) {
        com.yelink.dfs.entity.code.ProductFlowCodeEntity productFlowCodeEntity = JacksonUtil.convertObject(entity, com.yelink.dfs.entity.code.ProductFlowCodeEntity.class);
        productFlowCodeService.addProductFlowCode(productFlowCodeEntity);
        return success();
    }

    /**
     * @param productFlowCodeEntity
     * @param fid
     * @param craftProcedureId
     * @return
     */
    @Override
    public ResponseData addProductFlowCode(ProductFlowCodeEntity productFlowCodeEntity, Integer fid, Integer craftProcedureId) {
        AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder()
                .productFlowCode(productFlowCodeEntity.getProductFlowCode())
                .fid(fid)
                .state(ProductFlowCodeRecordStateEnum.COMPLETE.getCode())
                .craftProcedureId(craftProcedureId).isEndTime(true)
                .workOrderNumber(productFlowCodeEntity.getRelationNumber())
                .userName(productFlowCodeEntity.getCreateBy())
                .remark(productFlowCodeEntity.getRemark())
                .isCheck(productFlowCodeEntity.getIsCheck())
                .deviceId(productFlowCodeEntity.getDeviceId())
                .build();
        try {
            ProductFlowCodeResultEntity stringObjectMap = scannerService.addCodeRecordGeneral(addFlowCodeDTO);
            return success(stringObjectMap);
        } catch (Exception e) {
            log.error("", e);
            return ResponseData.fail(e.getMessage());
        }

    }

    @Override
    public ResponseData addFeedRecords(ProductFlowCodeAddFeedRecordDTO addFeedRecordDTO) {
        try {
            scannerService.addFeedRecord(addFeedRecordDTO);
            return success();
        } catch (Exception e) {
            log.error("", e);
            return ResponseData.fail(e.getMessage());
        }
    }

    /**
     * 添加维修记录
     *
     * @param maintainSubmitDTO
     * @return
     */
    @Override
    public ResponseData addMaintainRecord(MaintainSubmitDTO maintainSubmitDTO) {
        try {
            com.yelink.dfs.entity.code.dto.MaintainSubmitDTO maintainSubmitDTO1 = new com.yelink.dfs.entity.code.dto.MaintainSubmitDTO();
            BeanUtils.copyProperties(maintainSubmitDTO, maintainSubmitDTO1);
            scannerService.maintainSubmit(maintainSubmitDTO1);
            return success();
        } catch (Exception e) {
            log.error("", e);
            return ResponseData.fail(e.getMessage());
        }

    }

    @Override
    public ResponseData disableRecordByFid(RecordDTO build) {
        try {
            productFlowCodeRecordService.disableRecordByFid(build);
        } catch (ResponseException e) {
            return ResponseData.fail(e.getMessage());
        }
        return ResponseData.success();
    }

    /**
     * 增加条码关联关系
     *
     * @param codeRelevanceEntity
     */
    @Override
    public ResponseData relevanceCode(CodeRelevanceEntity codeRelevanceEntity) {
        productFlowCodeService.relevanceCode(codeRelevanceEntity);
        return ResponseData.success();
    }

    /**
     * 删除条码关联关系
     *
     * @param codeRelevanceEntity
     */
    @Override
    public ResponseData removeRelevance(CodeRelevanceEntity codeRelevanceEntity) {
        productFlowCodeService.removeRelevance(codeRelevanceEntity);
        return ResponseData.success();
    }


    /**
     * 检查新增过站记录
     *
     * @param addFlowCodeDTO
     */
    @Override
    public ResponseData checkAddProductFlowCode(AddFlowCodeDTO addFlowCodeDTO) {
        scannerService.checkAddCodeRecord(addFlowCodeDTO);
        return ResponseData.success();
    }

    @Override
    public ResponseData addCodeRecordQuality(AddFlowCodeDTO addFlowCode) {
        addFlowCode.setIsUnqualified(false);
        ProductFlowCodeResultEntity productFlowCodeResult = scannerService.addCodeRecordQuality(addFlowCode);
        return ResponseData.success(productFlowCodeResult);
    }

    @Override
    public ResponseData addFlowCode(FlowCodeSaveDTO dto) {
        com.yelink.dfs.entity.code.ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(dto.getProductFlowCode());
        if (Objects.isNull(productFlowCodeEntity)) {
            scannerService.addProductFlowCode(dto.getProductFlowCode(), dto.getWorkOrderNumber(),null, dto.getType(), dto.getUsername());
        }
        return ResponseData.success();
    }

    @Override
    public ResponseData completeRecordByFid(RecordDTO build) {
        try {
            productFlowCodeRecordService.completeRecordByFid(build);
        } catch (ResponseException e) {
            return ResponseData.fail(e.getMessage());
        }
        return ResponseData.success();
    }

    @Override
    public ResponseData addDisableProductFlowRecord(ProductFlowCodeEntity productFlowCodeEntity, Integer fid, Integer craftProcedureId) {
        AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder()
                .productFlowCode(productFlowCodeEntity.getProductFlowCode())
                .fid(fid)
                .state(ProductFlowCodeRecordStateEnum.DISABLE.getCode())
                .craftProcedureId(craftProcedureId).isEndTime(true)
                .workOrderNumber(productFlowCodeEntity.getRelationNumber())
                .userName(productFlowCodeEntity.getCreateBy())
                .isCheck(productFlowCodeEntity.getIsCheck())
                .build();
        try {
            ProductFlowCodeResultEntity stringObjectMap = scannerService.addCodeRecordGeneral(addFlowCodeDTO);
            return success(stringObjectMap);
        } catch (Exception e) {
            log.error("", e);
            return ResponseData.fail(e.getMessage());
        }
    }

    @Override
    public ResponseData addDisableProductFlowCode(ProductFlowCodeEntity productFlowCodeEntity, Integer fid, Integer craftProcedureId) {
        AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder()
                .productFlowCode(productFlowCodeEntity.getProductFlowCode())
                .fid(fid)
                .state(ProductFlowCodeRecordStateEnum.FAIL.getCode())
                .craftProcedureId(craftProcedureId).isEndTime(true)
                .workOrderNumber(productFlowCodeEntity.getRelationNumber())
                .userName(productFlowCodeEntity.getCreateBy())
                .isCheck(productFlowCodeEntity.getIsCheck())
                .build();
        try {
            ProductFlowCodeResultEntity stringObjectMap = scannerService.addCodeRecordGeneral(addFlowCodeDTO);
            return success(stringObjectMap);
        } catch (Exception e) {
            log.error("", e);
            return ResponseData.fail(e.getMessage());
        }

    }

    @Override
    public ResponseData listProcedureInspection(Integer fid, Integer craftProcedureId) {
        return ResponseData.success(scannerService.listProcedureInspection(craftProcedureId, fid));
    }

    @Override
    public ResponseData checkItem(List<ProcedureInspectionConfigEntity> list) {
        for (ProcedureInspectionConfigEntity procedureInspectionConfigEntity : list) {
            procedureInspectionConfigEntity.setResult(scannerService.checkItem(procedureInspectionConfigEntity));
        }
        return ResponseData.success(list);
    }


    @Override
    public ResponseData generalSubmit(GeneralSubmitDTO generalSubmitDTO) {
        scannerService.generalSubmit(generalSubmitDTO);
        return ResponseData.success();
    }

    @Override
    public ResponseData removeByCode(String code, String workOrderNumber) {
        productFlowCodeService.deleteByCode(code, workOrderNumber);
        return ResponseData.success();
    }

    @Override
    public ResponseData getRecord(Integer id) {
        return ResponseData.success(productFlowCodeRecordService.getById(id));
    }
    /**
     * 删除流水码
     *
     * @param productFlowCode
     */
    @Override
    public ResponseData deleteFlowCode(String productFlowCode) {
        if (StringUtils.isBlank(productFlowCode)) {
            return success();
        }
        productFlowCodeService.lambdaUpdate()
                .eq(com.yelink.dfs.entity.code.ProductFlowCodeEntity::getProductFlowCode, productFlowCode)
                .remove();
        redisTemplate.delete((RedisKeyPrefix.SCANNER_PRODUCT_FLOW_CODE + productFlowCode));

        return ResponseData.success();
    }

    /**
     * 批量删除流水码
     *
     * @param codeList
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseData deleteFlowCodeBatch(List<String> codeList) {
        if (CollectionUtils.isEmpty(codeList)) {
            return success();
        }
        List<List<String>> subs = ListUtils.partition(codeList , 500);
        for(List<String> temp:subs){
            productFlowCodeService.lambdaUpdate().in(com.yelink.dfs.entity.code.ProductFlowCodeEntity::getProductFlowCode,temp).remove();
            temp.forEach(o -> redisTemplate.delete((RedisKeyPrefix.SCANNER_PRODUCT_FLOW_CODE + o)));
        }
        return ResponseData.success();
    }

    @Override
    public ResponseData addProductFlowCode(ProductFlowCodeEntity flowCodeEntity, String userName) {
        com.yelink.dfs.entity.code.ProductFlowCodeEntity flowCodeEntity1 = JSON.parseObject(JSON.toJSONString(flowCodeEntity),
                com.yelink.dfs.entity.code.ProductFlowCodeEntity.class);
        productFlowCodeService.addProductionCode(flowCodeEntity1, userName);
        return success();
    }

    @Override
    public ResponseData updateRecordState(Integer codeRecordId, Integer state) {
        productFlowCodeRecordService.updateRecordState(codeRecordId, state);
        return success();
    }

    @Override
    public ResponseData maintainBatch(MaintainBatchDTO maintainBatchDTO) {
        return success(scannerService.maintainBatch(maintainBatchDTO));
    }

    @Override
    public ResponseData getRecords(String productFlowCode, Integer fid, Integer state) {
        List<ProductFlowCodeRecordEntity> list = productFlowCodeRecordService.lambdaQuery()
                .eq(ProductFlowCodeRecordEntity::getProductFlowCode, productFlowCode)
                .eq(ProductFlowCodeRecordEntity::getFacId, fid)
                .eq(ProductFlowCodeRecordEntity::getState, state)
                .orderByDesc(ProductFlowCodeRecordEntity::getId).list();
        return success(list);
    }

    @Override
    public ResponseData getRecordDetails(Integer minId) {
        return success(productFlowCodeRecordService.getRecordDetails(minId));
    }

    @Override
    public ResponseData getCodeTargetMap(String productFlowCode) {
        com.yelink.dfs.entity.code.ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(productFlowCode);
        return success(productFlowCodeService.getCodeTargetMap(productFlowCodeEntity));
    }

    @Override
    public ResponseData listCodeTargetMap(List<String> productFlowCodeList) {
        if(CollectionUtils.isEmpty(productFlowCodeList)){
            return success();
        }
        //拿第一个条码的物料类型
        com.yelink.dfs.entity.code.ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(productFlowCodeList.get(0));
        return success(productFlowCodeService.listCodeTargetMap(productFlowCodeList,productFlowCodeEntity.getMaterialType()));
    }
}
