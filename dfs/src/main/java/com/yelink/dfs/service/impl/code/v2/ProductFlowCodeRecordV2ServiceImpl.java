package com.yelink.dfs.service.impl.code.v2;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.model.FacilitiesCountTypeEnum;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.CodeRecordInformationDTO;
import com.yelink.dfs.entity.common.config.dto.VerReportNumConfigDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProcedureControllerConfigEntity;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.mapper.code.ProductFlowCodeRecordMapper;
import com.yelink.dfs.open.v2.code.dto.CodeCheckReportDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordAddDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordCheckDTO;
import com.yelink.dfs.open.v2.code.vo.CodeRecordResultVO;
import com.yelink.dfs.service.code.CodeLogService;
import com.yelink.dfs.service.code.CodeReportService;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.code.ScannerService;
import com.yelink.dfs.service.code.v2.ProductFlowCodeRecordV2Service;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.ProcedureControllerConfigService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 生产流水码记录服务实现类（V2版本）
 *
 * @author yangyang
 * @date 2022/3/31 14:40
 */
@Slf4j
@Service
@AllArgsConstructor
public class ProductFlowCodeRecordV2ServiceImpl extends ServiceImpl<ProductFlowCodeRecordMapper, ProductFlowCodeRecordEntity> implements ProductFlowCodeRecordV2Service {

    private ProductFlowCodeService productFlowCodeService;
    private RedisTemplate redisTemplate;
    private FacilitiesService facilitiesService;
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    private CraftProcedureService craftProcedureService;
    private ScannerService scannerService;
    private WorkPropertise workPropertise;
    private WorkOrderService workOrderService;
    private ProcedureControllerConfigService procedureControllerConfigService;
    private CodeLogService codeLogService;
    private CodeReportService codeReportService;
    private BusinessConfigService businessConfigService;

    /**
     * 新增过站记录
     */
    @Transactional
    @Override
    public CodeRecordResultVO addCodeRecord(ProductFlowCodeRecordAddDTO dto) {
        //1、构造实体信息
        ProductFlowCodeRecordEntity productFlowCodeRecordEntity = this.buildCodeRecordEntity(dto);
        save(productFlowCodeRecordEntity);
        //2、工单报工
        if (StringUtils.isNotBlank(dto.getRelationNumber())) {
            if (dto.isInput() && dto.isReport()) {
                productFlowCodeRecordService.refreshCodeInputAndReport(productFlowCodeRecordEntity);
            } else if (dto.isInput()) {
                productFlowCodeRecordService.refreshCodeAndInput(productFlowCodeRecordEntity);
            } else if (dto.isReport()) {
                productFlowCodeRecordService.refreshCodeAndReport(productFlowCodeRecordEntity);
            }
        }
        // 添加条码日志
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(dto.getCode());
        codeLogService.add(productFlowCodeEntity, productFlowCodeRecordEntity, "扫码过站", "扫码过站");
        return CodeRecordResultVO.builder().id(productFlowCodeRecordEntity.getId()).build();
    }
//    /**
//     * 新增过站记录
//     */
//    @Transactional
//    @Override
//    public CodeRecordResultVO addCodeRecordQuantity(ProductFlowCodeRecordAddDTO dto) {
//        //1、构造实体信息
//        ProductFlowCodeRecordEntity productFlowCodeRecordEntity = this.buildCodeRecordEntity(dto);
//        productFlowCodeRecordEntity.set
//        save(productFlowCodeRecordEntity);
//        //2、工单报工
//        if (StringUtils.isNotBlank(dto.getRelationNumber())) {
//            if (dto.isInput() && dto.isReport()) {
//                productFlowCodeRecordService.refreshCodeInputAndReport(productFlowCodeRecordEntity);
//            } else if (dto.isInput()) {
//                productFlowCodeRecordService.refreshCodeAndInput(productFlowCodeRecordEntity);
//            } else if (dto.isReport()) {
//                productFlowCodeRecordService.refreshCodeAndReport(productFlowCodeRecordEntity);
//            }
//        }
//        // 添加条码日志
//        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(dto.getCode());
//        codeLogService.add(productFlowCodeEntity, productFlowCodeRecordEntity, "扫码过站", "扫码过站");
//        return CodeRecordResultVO.builder().id(productFlowCodeRecordEntity.getId()).build();
//    }

    /**
     * 获取过站记录需要的基本信息，并且做了基础数据合法性校验以及内容缓存
     *
     * @param dto 基本信息需要参数
     */
    private ProductFlowCodeRecordEntity buildCodeRecordEntity(ProductFlowCodeRecordAddDTO dto) {
        //1、构建参数
        ProductFlowCodeRecordEntity productFlowCodeRecordEntity = ProductFlowCodeRecordEntity.builder()
                .productFlowCode(dto.getCode())
                .relationNumber(dto.getRelationNumber())
                .produreId(dto.getCraftProcedureId())
                .reportBy(dto.getReportBy())
                .reportTime(dto.getReportTime() == null ? new Date() : dto.getReportTime())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .state(dto.getState() == null ? ProductFlowCodeRecordStateEnum.COMPLETE.getCode() : dto.getState())
                .isReport(dto.getIsReport())
                .isInput(dto.getIsInput())
                .remark(dto.getRemark())
                .version(dto.getVersion())
                .reportSignatureUrl(dto.getReportSignatureUrl())
                .build();
        //2、条码信息
        if (StringUtils.isBlank(dto.getCode())) {
            throw new ResponseException("条码号不能为空");
        }
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.getByProductFlowCode(dto.getCode());
        if (productFlowCodeEntity == null) {
            throw new ResponseException("条码号" + dto.getCode() + "无法解析");
        }
        productFlowCodeRecordEntity.setMaterialCode(productFlowCodeEntity.getMaterialCode());
        productFlowCodeRecordEntity.setMaterialName(productFlowCodeEntity.getMaterialName());
        productFlowCodeRecordEntity.setType(productFlowCodeEntity.getType());
        //3、工艺工序信息
        CraftProcedureEntity craftProcedureEntity = this.getCraftProcedureEntity(dto.getCraftProcedureId());
        if (craftProcedureEntity == null) {
            throw new ResponseException("找不到" + dto.getCraftProcedureId() + "对应工艺工序信息");
        }

        //4、工位信息
        FacilitiesEntity facilitiesEntity = this.getFacilitiesEntity(dto.getFcode());
        if (facilitiesEntity != null) {
            productFlowCodeRecordEntity.setFacId(facilitiesEntity.getFid());
            productFlowCodeRecordEntity.setLineId(facilitiesEntity.getProductionLineId());
        }
        return productFlowCodeRecordEntity;
    }

    /**
     * 获取工位信息
     *
     * @param fcode
     * @return
     */
    private FacilitiesEntity getFacilitiesEntity(String fcode) {
        if (StringUtils.isBlank(fcode)) {
            return null;
        }
        FacilitiesEntity facilitiesEntity;
        String facilitiesEntityKey = RedisKeyPrefix.SCANNER_FACILITIES + fcode;
        Object object = redisTemplate.opsForValue().get(facilitiesEntityKey);
        if (object != null) {
            facilitiesEntity = JSONObject.parseObject((String)object, FacilitiesEntity.class);
        } else {
            facilitiesEntity = facilitiesService.getByCode(fcode);
        }
        if (facilitiesEntity != null) {
            redisTemplate.opsForValue().set(facilitiesEntityKey, JSONObject.toJSONString(facilitiesEntity), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
        }
        return facilitiesEntity;
    }

    /**
     * 查找工艺工序信息
     *
     * @param craftProcedureId 工艺工序id
     * @return 工艺工序实体
     */
    private CraftProcedureEntity getCraftProcedureEntity(Integer craftProcedureId) {
        if (craftProcedureId == null) {
            throw new ResponseException("工艺工序id不能为空");
        }
        CraftProcedureEntity craftProcedureEntity;
        String craftProcedureEntityKey = RedisKeyPrefix.SCANNER_CRAFT_PROCEDURE + craftProcedureId;
        Object craftProcedureObject = redisTemplate.opsForValue().get(craftProcedureEntityKey);
        if (craftProcedureObject != null) {
            craftProcedureEntity = JSONObject.parseObject((String)craftProcedureObject, CraftProcedureEntity.class);
        } else {
            craftProcedureEntity = craftProcedureService.getById(craftProcedureId);
        }
        if (craftProcedureEntity != null) {
            redisTemplate.opsForValue().set(craftProcedureEntityKey,  JSONObject.toJSONString(craftProcedureEntity), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
        }
        return craftProcedureEntity;
    }

    /**
     * 获取工序控制信息
     */
    private ProcedureControllerConfigEntity getProcedureControllerConfigEntity(Integer craftProcedureId) {
        //获取工序控制信息
        ProcedureControllerConfigEntity procedureControllerConfigEntity;
        String procedureControllerConfigKey = RedisKeyPrefix.SCANNER_PROCEDURE_CONTROLLER_CONFIG + craftProcedureId;
        Object procedureControllerConfigObject = redisTemplate.opsForValue().get(procedureControllerConfigKey);
        if (procedureControllerConfigObject != null) {
            procedureControllerConfigEntity = JSONObject.parseObject((String)procedureControllerConfigObject, ProcedureControllerConfigEntity.class);
        } else {
            procedureControllerConfigEntity = procedureControllerConfigService.getDetail(craftProcedureId);
        }
        if (procedureControllerConfigEntity != null) {
            redisTemplate.opsForValue().set(procedureControllerConfigKey, JSONObject.toJSONString(procedureControllerConfigEntity), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
        }
        return procedureControllerConfigEntity;
    }

    /**
     * 过站记录校验
     */
    @Override
    public void checkAddCodeRecord(ProductFlowCodeRecordCheckDTO productFlowCodeRecordCheckDTO) {
        //1、拿到工艺工序信息、工序检查项配置、工单信息
        CraftProcedureEntity craftProcedureEntity = this.getCraftProcedureEntity(productFlowCodeRecordCheckDTO.getCraftProcedureId());
        WorkOrderEntity workOrderEntity = this.getWorkOrderEntity(productFlowCodeRecordCheckDTO.getRelationNumber());
        ProcedureControllerConfigEntity procedureControllerConfigEntity = this.getProcedureControllerConfigEntity(productFlowCodeRecordCheckDTO.getCraftProcedureId());
        CodeRecordInformationDTO codeRecordInformationDTO = CodeRecordInformationDTO.builder()
                .craftProcedureEntity(craftProcedureEntity)
                .procedureControllerConfigEntity(procedureControllerConfigEntity)
                .workOrderEntity(workOrderEntity)
                .build();

        //2、拿到关联条码
        Set<String> relevanceCodes = new HashSet<>();
        if (CollectionUtils.isEmpty(productFlowCodeRecordCheckDTO.getCodes())) {
            relevanceCodes = productFlowCodeRecordService.getRelevanceCodes(productFlowCodeRecordCheckDTO.getCode());
        } else {
            for (String productFlowCode : productFlowCodeRecordCheckDTO.getCodes()) {
                relevanceCodes.addAll(productFlowCodeRecordService.getRelevanceCodes(productFlowCode));
            }
        }

        //3、判断维修质检,返回该工序后的所有工序
        Set<Integer> lastProcedures = scannerService.checkMaintainAndQuality(relevanceCodes, craftProcedureEntity);
        //4、维修后将后续所有工序记录失效
        if (!CollectionUtils.isEmpty(lastProcedures)) {
            productFlowCodeRecordService.lambdaUpdate().in(ProductFlowCodeRecordEntity::getProductFlowCode, relevanceCodes)
                    .in(ProductFlowCodeRecordEntity::getProdureId, lastProcedures)
                    .set(ProductFlowCodeRecordEntity::getState, ProductFlowCodeRecordStateEnum.DISABLE.getCode())
                    .update();
        }
        //5、关键工序检查
        AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder().state(productFlowCodeRecordCheckDTO.getState()).build();
        scannerService.checkProcedureController(codeRecordInformationDTO, relevanceCodes, addFlowCodeDTO);
    }

    /**
     * 获取工单信息
     */
    private WorkOrderEntity getWorkOrderEntity(String relationNumber) {
        String workOrderEntityKey = RedisKeyPrefix.SCANNER_WORK_ORDER + relationNumber;
        Object workOrderEntityObject = redisTemplate.opsForValue().get(workOrderEntityKey);
        WorkOrderEntity workOrderEntity;
        if (workOrderEntityObject != null) {
            workOrderEntity = JSONObject.parseObject((String)workOrderEntityObject, WorkOrderEntity.class);
        } else {
            workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(relationNumber);
        }
        if (workOrderEntity != null) {
            redisTemplate.opsForValue().set(workOrderEntityKey, JSONObject.toJSONString(workOrderEntity), workPropertise.getScannerRecordTime(), TimeUnit.MINUTES);
        }
        return workOrderEntity;
    }

    @Override
    public CheckReportBackDTO checkReport(CodeCheckReportDTO dto) {
        CheckReportBackDTO checkReportBackDTO = CheckReportBackDTO.builder().isLimit(false).isTips(false).build();
        FullPathCodeDTO selectDto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.GENERAL_MACHINE_VER_COMPLETED).build();
        VerReportNumConfigDTO config = businessConfigService.getValueDto(selectDto, VerReportNumConfigDTO.class);
        if (Constants.NULL_STR.equals(config.getVerCompletedEnable())) {
            return checkReportBackDTO;
        }
        // 查询工位
        FacilitiesEntity facilitiesEntity = this.getFacilitiesEntity(dto.getFcode());
        if (facilitiesEntity == null) {
            throw new ResponseException(RespCodeEnum.DFS_FACILITIES_NOT_FOUND);
        }
        // 非产出工位
        if (FacilitiesCountTypeEnum.NONE.getCode() == facilitiesEntity.getIsCheck()) {
            return checkReportBackDTO;
        }
        // 获取工单
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(dto.getWorkOrderNumber());
        if (workOrderEntity == null) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_BATCH_NOT_FOUND);
        }
        Long count = codeReportService.lambdaQuery().eq(CodeReportEntity::getRelationNumber, dto.getWorkOrderNumber())
                .eq(CodeReportEntity::getProductFlowCode, dto.getCode())
                .eq(CodeReportEntity::getIsReport, true)
                .count();
        // 已报工过的不校验
        if (count > 0) {
            return checkReportBackDTO;
        }
        // 完成数大于计划数量校验
        if (workOrderEntity.getFinishCount() >= workOrderEntity.getPlanQuantity()) {
            if (Constants.LIMIT.equals(config.getVerCompletedEnable())) {
                checkReportBackDTO.setIsLimit(true);
                checkReportBackDTO.setLimitMessage(config.getVerCompletedLimit());
            } else if (Constants.TIPS.equals(config.getVerCompletedEnable())) {
                checkReportBackDTO.setIsTips(true);
                checkReportBackDTO.setTipsMessage(config.getVerCompletedTips());
            }
        }
        return checkReportBackDTO;
    }

}
