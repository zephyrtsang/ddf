package com.yelink.dfs.open.v1.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.CodeInformationDTO;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.entity.code.dto.CodeSelectDTO;
import com.yelink.dfs.entity.code.dto.CodeTargetDTO;
import com.yelink.dfs.entity.code.dto.FlowCodeInformationDTO;
import com.yelink.dfs.entity.code.dto.ListProcedureDTO;
import com.yelink.dfs.entity.code.dto.ProductFlowCodeRequestDTO;
import com.yelink.dfs.entity.code.dto.RelevanceCodeSetDTO;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfs.open.v1.code.dto.FlowCodeResultDTO;
import com.yelink.dfs.open.v1.code.dto.ProductFlowCodeDTO;
import com.yelink.dfs.open.v1.code.dto.ScannerFlowCodeDTO;
import com.yelink.dfs.open.v1.code.dto.UpdateCodeRecordDTO;
import com.yelink.dfs.open.v1.code.dto.UpdateFlowCodeStateDTO;
import com.yelink.dfs.service.code.LogScanner;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.code.ScannerService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.dto.BatchGenerateCodeDTO;
import com.yelink.dfscommon.dto.BatchGenerateCodeReqDTO;
import com.yelink.dfscommon.dto.BodeSelectDTO;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeResultEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.GeneralSubmitDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author yangyang
 * @Description 单品码对外接口
 * @Date 2022/3/31 14:36
 */
@Tag(name = "标识中心/V1/单品码接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/production/code")
public class ProductFlowCodeOpenController extends BaseController {

    private ProductFlowCodeService productFlowCodeService;
    private RedisTemplate redisTemplate;
    private ScannerService scannerService;
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    private CraftProcedureService craftProcedureService;
    private FacilitiesService facilitiesService;
    private SkuService skuService;
    /**
     * 同步单品码
     *
     * @param entityList
     * @return
     */
    @Operation(summary = "同步单品码", description = "同步单品码")
    @PostMapping("/syn")
    public Result synProductFlowCode(@RequestBody List<ProductFlowCodeDTO> entityList) {
        productFlowCodeService.synProductFlowCode(JacksonUtil.convertArray(entityList, ProductFlowCodeEntity.class),getUsername());
        return Result.success();
    }

    /**
     * 同步单品码状态
     *
     * @param dto
     * @return
     */
    @Operation(summary = "同步单品码状态", description = "同步单品码状态")
    @PutMapping("/syn/update/state")
    public Result synProductFlowCodeState(@RequestBody UpdateFlowCodeStateDTO dto) {
        productFlowCodeService.lambdaUpdate().set(ProductFlowCodeEntity::getState, dto.getState())
                .in(ProductFlowCodeEntity::getProductFlowCode, dto.getCodes()).update();
        return Result.success();
    }


    /**
     * 添加过站记录（标准版-包含过站控制、生产追溯，支持指定状态、不选工艺工序）
     *
     * @param scannerFlowCodeDTO
     * @return
     */
    @Operation(summary = "添加过站记录", description = "添加过站记录")
    @PostMapping("/general/scanner")
    public Result<FlowCodeResultDTO> addProductFlowCode(@RequestBody ScannerFlowCodeDTO scannerFlowCodeDTO) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + scannerFlowCodeDTO.getProductFlowCode() + scannerFlowCodeDTO.getFid() + scannerFlowCodeDTO.getCraftProcedureId(), new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("当前方法已被占用，稍后再试");
        }
        try {
            if (StringUtils.isBlank(scannerFlowCodeDTO.getProductFlowCode())) {
                throw new ResponseException("请输入流水码");
            }
            Integer fid=scannerFlowCodeDTO.getFid();
            if(fid==null) {
                FacilitiesEntity facilitiesEntity = facilitiesService.getByCode(scannerFlowCodeDTO.getFcode());
                if (facilitiesEntity == null) {
                    throw new ResponseException("找不到" + scannerFlowCodeDTO.getFcode() + "对应工位");
                }
                fid=facilitiesEntity.getFid();
            }
            AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder().productFlowCode(scannerFlowCodeDTO.getProductFlowCode()).fid(fid).userName(StringUtils.isNotBlank(scannerFlowCodeDTO.getUserName())?scannerFlowCodeDTO.getUserName():getUsername())
                    .state(ProductFlowCodeRecordStateEnum.COMPLETE.getCode()).craftProcedureId(scannerFlowCodeDTO.getCraftProcedureId()).isEndTime(true).remark(scannerFlowCodeDTO.getRemark()).build();
            ProductFlowCodeResultEntity map = scannerService.addCodeRecordGeneral(addFlowCodeDTO);
            return Result.success(map, FlowCodeResultDTO.class);
        } finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + scannerFlowCodeDTO.getProductFlowCode() + scannerFlowCodeDTO.getFid() + scannerFlowCodeDTO.getCraftProcedureId());
        }
    }

    /**
     * 添加过站记录，只做追溯
     *
     * @param generalSubmitDTO 生产流水号
     * @return
     */
    @PostMapping("/only/record")
    @Operation(summary = "添加过站记录并提交关联信息-不做控制", description = "添加过站记录并提交关联信息-不做控制")
    @LogScanner
    public Result<ProductFlowCodeResultEntity> addOnlyRecord(@RequestBody GeneralSubmitDTO generalSubmitDTO) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + generalSubmitDTO.getProductFlowCode() + generalSubmitDTO.getFid()+ generalSubmitDTO.getFcode(), new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("并发占用，稍后再试");
        }
        try {
            if (StringUtils.isBlank(generalSubmitDTO.getProductFlowCode())) {
                throw new ResponseException("请输入流水码");
            }
            Integer fid=generalSubmitDTO.getFid();
            if(fid==null) {
                FacilitiesEntity facilitiesEntity = facilitiesService.getByCode(generalSubmitDTO.getFcode());
                if (facilitiesEntity != null) {
                    fid=facilitiesEntity.getFid();
                }
            }
            generalSubmitDTO.setFid(fid);
            if(StringUtils.isNotBlank(generalSubmitDTO.getUserName())){
                generalSubmitDTO.setUserName(generalSubmitDTO.getUserName());
            }else {
                generalSubmitDTO.setUserName(getUsername());
            }
            generalSubmitDTO.setIsCheck(false);
            return  Result.success(scannerService.addRecordAndSubmit(generalSubmitDTO));
        }finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + generalSubmitDTO.getProductFlowCode() + generalSubmitDTO.getFid()+ generalSubmitDTO.getFcode());
        }
    }
    /**
     * 提交追溯信息 （包含指标记录、上料记录）
     *
     * @param generalSubmitDTO
     * @return
     */
    @Operation(summary = "提交追溯信息", description = "提交追溯信息")
    @PostMapping("/general/submit")
    public Result generalSubmit(@RequestBody GeneralSubmitDTO generalSubmitDTO) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + generalSubmitDTO.getCodeRecordId(), new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("当前方法已被占用，稍后再试");
        }
        try {
            scannerService.generalSubmit(generalSubmitDTO);
            return Result.success();
        } finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + generalSubmitDTO.getCodeRecordId());
        }
    }


    /**
     * 获取工艺工序对应检测项
     *
     * @param fid
     * @return
     */
    @Parameters({
            @Parameter(name = "fid", description = "工位id"),
            @Parameter(name = "craftProcedureId", description = "工艺工序id")
    })
    @Operation(summary = "获取工艺工序对应检测项", description = "获取工艺工序对应检测项")
    @GetMapping("/get/target")
    public Result<List<ProcedureInspectionConfigEntity>> getTargetValue(@RequestParam(required = false) Integer fid, @RequestParam Integer craftProcedureId) {
        return Result.success(scannerService.listProcedureInspection(craftProcedureId, fid));
    }

    /**
     * 查询单品码列表
     *
     * @return
     */
    @Operation(summary = "查询单品码列表", description = "查询单品码列表")
    @PostMapping("/list")
    public Result<PageResult<ProductFlowCodeEntity>> list(@RequestBody ProductFlowCodeSelectDTO productFlowCodeSelectDTO) {
        Page<ProductFlowCodeEntity> list = productFlowCodeService.list(productFlowCodeSelectDTO);
        return Result.success(list);
    }


    /**
     * 增加条码关联关系
     *
     * @return
     */
    @Operation(summary = "增加条码关联关系", description = "增加条码关联关系")
    @PostMapping("/add/code/relevance")
    public Result addCodeRelevance(@RequestBody CodeRelevanceEntity codeRelevanceEntity) {
        productFlowCodeService.relevanceCode(codeRelevanceEntity);
        return Result.success();
    }

    /**
     * 校验工序过站（只校验，不添加记录）
     *
     * @return
     */
    @Operation(summary = "校验工序过站（只校验，不添加记录）", description = "校验工序过站（只校验，不添加记录）")
    @PostMapping("/check/add/code/record")
    public Result<ProductFlowCodeResultEntity> checkAddCodeRecord(@RequestBody AddFlowCodeDTO addFlowCodeDTO) {
        if(addFlowCodeDTO.getFid()==null&& StringUtils.isNotBlank(addFlowCodeDTO.getFcode())){
            FacilitiesEntity facilitiesEntity=facilitiesService.getByCode(addFlowCodeDTO.getFcode());
            addFlowCodeDTO.setFid(facilitiesEntity==null?null:facilitiesEntity.getFid());
        }
        return Result.success( scannerService.checkAddCodeRecord(addFlowCodeDTO));
    }

    /**
     * 校验工序过站（get请求，只校验，不添加记录）
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "code", description = "条码编号"),
            @Parameter(name = "fcode", description = "工位编号"),
            @Parameter(name = "craftProcedureId", description = "工艺工序id")
    })
    @Operation(summary = "校验工序过站（get请求，只校验，不添加记录）", description = "校验工序过站（get请求，只校验，不添加记录）")
    @GetMapping("/check/add/code/record/get")
    public Result<ProductFlowCodeResultEntity> checkAddCodeRecordGet(@RequestParam String code,@RequestParam String fcode, @RequestParam Integer craftProcedureId) {
        AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder().productFlowCode(code).fcode(fcode).craftProcedureId(craftProcedureId).build();
        FacilitiesEntity facilitiesEntity = facilitiesService.getByCode(addFlowCodeDTO.getFcode());
        addFlowCodeDTO.setFid(facilitiesEntity == null ? null : facilitiesEntity.getFid());
        //工单加工位如果有对应工艺工序则填上,只支持工单流水码
        if (facilitiesEntity != null && addFlowCodeDTO.getCraftProcedureId() == null) {
            ProductFlowCodeEntity productFlowCodeEntity =productFlowCodeService.getByProductFlowCode(code);
            List<CraftProcedureEntity> craftProcedureEntityList = craftProcedureService.getCraftProcedureEntitiesByMaterialFid(facilitiesEntity.getFid(),productFlowCodeEntity.getRelationNumber());
            if (!CollectionUtils.isEmpty(craftProcedureEntityList)) {
                addFlowCodeDTO.setCraftProcedureId(craftProcedureEntityList.get(0).getId());
            }
        }
        return Result.success(scannerService.checkAddCodeRecord(addFlowCodeDTO));
    }


    /**
     * 查询单品码记录列表（单品追溯）
     *
     * @param codeRecordSelectDTO
     * @return
     */
    @PostMapping("/record/list")
    @Operation(summary = "查询单品码记录列表", description = "查询单品码记录列表")
    public Result<PageResult<ProductFlowCodeRecordEntity>> list(@RequestBody CodeRecordSelectDTO codeRecordSelectDTO) {
        if(codeRecordSelectDTO.getSynCurrentPage()!=null||codeRecordSelectDTO.getSynSize()!=null){
            if(codeRecordSelectDTO.getSynSize()>100000){
                throw new ResponseException("数据过大，请分页查询");
            }
            codeRecordSelectDTO.setCurrentPage(codeRecordSelectDTO.getSynCurrentPage());
            codeRecordSelectDTO.setSize(codeRecordSelectDTO.getSynSize());
        }
        Page<ProductFlowCodeRecordEntity> list = productFlowCodeRecordService.list(codeRecordSelectDTO);
        return Result.success(list);
    }

    /**
     * 查询条码关联信息
     *
     * @param productFlowCodeRequestDTO
     * @return
     */
    @PostMapping("/get/relevance/code")
    @Operation(summary = "查询条码关联条码（包含自己）", description = "查询条码关联条码（包含自己）")
    public Result<RelevanceCodeSetDTO> getRelevanceCode(@RequestBody ProductFlowCodeRequestDTO productFlowCodeRequestDTO) {
        Set<String> relevanceCodes = productFlowCodeRecordService.getRelevanceCodes(productFlowCodeRequestDTO.getProductFlowCode());
        RelevanceCodeSetDTO relevanceCodeSetDTO=RelevanceCodeSetDTO.builder().relevanceCodes(relevanceCodes).build();
        return Result.success(relevanceCodeSetDTO);
    }

    /**
     * 查询单品码详情
     *
     * @param productFlowCodeRequestDTO
     * @return
     */
    @PostMapping("/get/product/flow/code")
    @Operation(summary = "查询单品码详情", description = "查询单品码详情")
    public Result<ProductFlowCodeEntity> getProductFlowCode(@RequestBody ProductFlowCodeRequestDTO productFlowCodeRequestDTO) {
        ProductFlowCodeEntity productFlowCodeEntity=productFlowCodeService.getByProductFlowCode(productFlowCodeRequestDTO.getProductFlowCode());
         //显示skuCode和skuName
        if(productFlowCodeEntity!=null){
           SkuEntity skuEntity = skuService.getById(productFlowCodeEntity.getSkuId());
            if(skuEntity!=null){
                productFlowCodeEntity.setSkuCode(skuEntity.getSkuCode());
                productFlowCodeEntity.setSkuName(skuEntity.getSkuName());
            }
        }
        return Result.success(productFlowCodeEntity);
    }

    /**
     * 获取工位下工位类型对应的物料工艺工序列表
     *
     * @param listProcedureDTO
     * @return
     */
    @Operation(summary = "获取工位下工位类型对应的物料工艺工序列表")
    @PostMapping("/procedure/list/by/fid")
    public ResponseData getCraftProcedureListByFid(@RequestBody ListProcedureDTO listProcedureDTO) {
        return success(craftProcedureService.getCraftProcedureListByFid(listProcedureDTO.getFid(), listProcedureDTO.getProductFlowCode(), listProcedureDTO.getRelationNumber(),null));
    }

  /*  @PostMapping("/save/test/result")
    public Result<CodeTargetRecordEntity> saveEntity(@RequestBody CodeTargetRecordEntity codeTargetRecordEntity) {
        codeTargetRecordEntity.setReportTime(new Date());
        productFlowCodeRecordService.saveEntity(codeTargetRecordEntity);
        return Result.success();
    }*/

    /**
     * 根据单号列表查询流水码生成数量
     *
     * @param dto
     * @return
     */
    @Operation(summary = "根据单号列表查询流水码生成数量")
    @PostMapping("/generate/count")
    public Result generateCount(@RequestBody BatchGenerateCodeReqDTO dto) {
        return Result.success(productFlowCodeService.generateCount(dto));
    }

    /**
     * 根据单号列表和计划数自动生成流水码
     *
     * @param list
     * @return
     */
    @Operation(summary = "根据单号列表和计划数自动生成流水码")
    @PostMapping("/auto/generate")
    public Result autoGenerate(@RequestBody List<BatchGenerateCodeDTO> list) {
        productFlowCodeService.autoGenerate(list);
        return Result.success();
    }


    /**
     * 标识信息查询
     *
     * @param codeSelectDTO
     * @return
     */
    @PostMapping("/code/information/list")
    @Operation(summary = "标识信息查询", description = "标识信息查询")
    public Result<List<CodeInformationDTO>> codeInformationList(@RequestBody BodeSelectDTO codeSelectDTO) {
        if(CollectionUtils.isEmpty(codeSelectDTO.getMaterialCodeList())){
            throw new ResponseException("请指定查询产品code");
        }
        if(StringUtils.isBlank(codeSelectDTO.getStartTime())||StringUtils.isBlank(codeSelectDTO.getEndTime())){
            throw new ResponseException("请增加筛选时间");
        }
        return Result.success(productFlowCodeService.listCodeInforMation(codeSelectDTO));
    }

    /**
     * 同步条码属性
     *
     * @param codeTargetDTOList
     * @return
     */
    @PostMapping("/code/syn/target")
    @Operation(summary = "同步条码属性", description = "同步条码属性")
    public Result<List<CodeInformationDTO>> sysCodeTarget(@RequestBody List<CodeTargetDTO> codeTargetDTOList) {
        productFlowCodeService.sysCodeTarget(codeTargetDTOList);
        return Result.success();
    }


    /**
     * 查询条码信息
     *
     * @param codeSelectDTO
     * @return
     */
    @PostMapping("/get/code/information")
    @Operation(summary = "查询条码信息", description = "查询条码信息")
    public Result<FlowCodeInformationDTO> getCodeInformation(@RequestBody CodeSelectDTO codeSelectDTO) {
        return Result.success(productFlowCodeService.getCodeInformation(codeSelectDTO));
    }

    /**
     * 查询条码信息
     *
     * @param updateCodeRecordDTO 扫码记录修改信息
     */
    @PostMapping("/scanner/record/update")
    @Operation(summary = "修改过站记录", description = "修改过站记录")
    public Result updateCodeRecord(@RequestBody UpdateCodeRecordDTO updateCodeRecordDTO) {
        scannerService.updateCodeRecord(updateCodeRecordDTO);
        return Result.success();
    }
}
