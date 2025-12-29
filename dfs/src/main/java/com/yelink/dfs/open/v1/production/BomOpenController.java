package com.yelink.dfs.open.v1.production;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.order.BomTileEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.dto.BomSelectDTO;
import com.yelink.dfs.open.v1.production.dto.BomInsertDTO;
import com.yelink.dfs.open.v1.production.dto.BomMaterialSelectDTO;
import com.yelink.dfs.open.v1.production.dto.BomOpenEntityDTO;
import com.yelink.dfs.open.v1.production.dto.BomOpenSelectDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialDeleteDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialInsertDTO;
import com.yelink.dfs.open.v1.production.dto.BomRawMaterialUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.BomUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.BomUpdateDeleteDTO;
import com.yelink.dfs.open.v2.bom.dto.BomUpdateInsertDTO;
import com.yelink.dfs.service.order.BomTileService;
import com.yelink.dfs.service.product.BomRawMaterialService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.common.unit.config.UnitFormatMethod;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.dfs.BomRawMaterialReturnDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author shenzm
 * @description bom管理接口
 * @Date 2022/9/26
 */
@Tag(name = "工艺中心/V1/bom管理接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/boms")
public class BomOpenController extends BaseController {

    private BomService bomService;
    private BomTileService bomTileService;
    private BomRawMaterialService bomRawMaterialService;

    /**
     * 查询BOM列表
     */
    @Operation(summary = "查询BOM列表", description = "查询BOM列表")
    @PostMapping("/list")
    public Result<PageResult<BomEntity>> list(@RequestBody BomOpenSelectDTO selectDTO) {
        Page<BomEntity> list = bomService.list(JacksonUtil.convertObject(selectDTO, BomSelectDTO.class));
        return Result.success(list);
    }

    /**
     * 通过物料查询最新BOM列表，只能获取一层，如果原料本身也是bom，不会把原料的原料找出来
     */
    @Operation(summary = "查询最新BOM", description = "根据物料编码查询最新BOM，只能获取一层，如果原料本身也是bom，不会把原料的原料找出来\n" +
            "查询原则: 如果携带特征参数，先找特征参数的BOM，找不到则找无特征参数的BOM")
    @PostMapping("/latest")
//    @UnitFormatMethod(UnitFormatMethod.MethodType.RESPONSE)
    public Result<BomEntity> getNewBom(@RequestBody BomMaterialSelectDTO bomMaterialSelectDTO) {
        BomEntity entity = bomService.getNewBom(bomMaterialSelectDTO);
        return Result.success(entity);
    }

    /**
     * 根据物料查询Bom列表
     *
     * @param materialCode 物料编码
     * @return
     */
    @GetMapping("/list/by/code")
    @UnitFormatMethod(UnitFormatMethod.MethodType.RESPONSE)
    public ResponseData listByCode(@RequestParam(value = "materialCode") String materialCode,
                                   @RequestParam(value = "skuId", required = false) Integer skuId,
                                   @RequestParam(value = "productionState", required = false) String productionState) {
        List<BomEntity> bomEntityList = bomService.getListByCodeAndSkuId(materialCode, skuId, productionState);
        return success(bomEntityList);
    }

    /**
     * 获取多级BOM（树形结构）
     *
     * @param
     * @return
     */
    @Operation(summary = "获取多级BOM（树形结构）", description = "获取多级BOM（树形结构）\n" +
            "查询原则: 如果携带特征参数，先找特征参数的BOM，找不到则找无特征参数的BOM")
    @PostMapping("/multi/level")
    public Result<List<BomRawMaterialEntity>> getMultiLevelBom(@RequestBody BomMaterialSelectDTO bomMaterialSelectDTO) {
        List<BomRawMaterialEntity> list = bomService.getMultiLevelBom(bomMaterialSelectDTO.getMaterialCode(), bomMaterialSelectDTO.getSkuId(), bomMaterialSelectDTO.getBomCode(), bomMaterialSelectDTO.getProductionState());
        return Result.success(list);
    }

    /**
     * 获取多级BOM（平铺结构）
     *
     * @param
     * @return
     */
    @Operation(summary = "获取多级BOM（平铺结构）", description = "获取多级BOM（树平铺结构结构）\n" +
            "查询原则: 如果携带特征参数，先找特征参数的BOM，找不到则找无特征参数的BOM;如果只传入了物料编码，会获取生效状态、创建时间最新的bom;")
    @PostMapping("/multi/level/tile")
    public Result<List<BomRawMaterialReturnDTO>> getMultiLevelTileBom(@RequestBody BomMaterialSelectDTO bomMaterialSelectDTO) {
        List<BomRawMaterialReturnDTO> list = bomService.getNextBomByCode(bomMaterialSelectDTO);
        return Result.success(list);
    }

    /**
     * 通过接口同步Bom信息
     *
     * @param
     * @return
     */
    @Operation(summary = "通过接口同步Bom信息", description = "返回状态码说明\n" +
            "1566: BOM对应的物料编码不存在", hidden = true)
    @PostMapping("/sysnchBoms")
    public Result sysnchBoms(@RequestBody @Validated BomOpenEntityDTO bomOpenEntityDTO) {
        bomService.sysnchBoms(bomOpenEntityDTO, bomOpenEntityDTO.getCreateBy());
        return Result.success();
    }

    /**
     * 新增BOM
     *
     * @param bomInsertDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增创建BOM", description = "返回状态码说明: \n" +
            "1553: BOM编号和版本号重复")
    @PostMapping("/insert")
    public Result<Integer> addBom(@RequestBody @Validated BomInsertDTO bomInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        bomInsertDTO.setCreateTime(new Date());
        bomInsertDTO.setUpdateTime(new Date());
        BomEntity bomEntity = bomService.saveEntity(JacksonUtil.convertObject(bomInsertDTO, BomEntity.class));
        return Result.success(bomEntity.getId());
    }


    /**
     * 新增生效BOM
     *
     * @param bomOpenEntityDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增生效BOM", description = "返回状态码说明\n" +
            "9550: 单据未经审批")
    @PostMapping("/insert/released")
    public Result addReleasedBom(@RequestBody @Validated BomOpenEntityDTO bomOpenEntityDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        bomOpenEntityDTO.setCreateTime(new Date());
        bomOpenEntityDTO.setUpdateTime(new Date());
        BomEntity bomEntity = JacksonUtil.convertObject(bomOpenEntityDTO, BomEntity.class);
        bomService.saveReleasedEntity(bomEntity);
        return Result.success();
    }

    /**
     * 更新BOM
     *
     * @param bomUpdateDTO BOM对象
     * @return
     */
    @Operation(summary = "更新BOM", description = "返回状态码说明\n " +
            "1553: BOM编号和版本号重复")
    @PutMapping("/update")
    public Result update(@RequestBody @Validated BomUpdateDTO bomUpdateDTO) {
        bomUpdateDTO.setUpdateTime(new Date());
        BomEntity bomEntity = JacksonUtil.convertObject(bomUpdateDTO, BomEntity.class);
        bomService.updateEntity(bomEntity);
        return Result.success();
    }

    /**
     * 新增-更新BOM
     *
     * @param dto BOM对象
     * @return
     */
    @Operation(summary = "更新BOM", description = "唯一标识:bom编码，不存在新增，存在则更新")
    @PostMapping("/upsert")
    public Result upsert(@RequestBody @Validated BomUpdateInsertDTO dto) {
        bomService.upsert(dto);
        return Result.success();
    }

    /**
     * 删除BOM
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "id", required = true)
    })
    @Operation(summary = "删除BOM", description = "删除BOM")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        bomService.removeEntityById(id);
        return Result.success();
    }

    /**
     * 删除BOM
     *
     * @param dto
     * @return
     */
    @Operation(summary = "删除BOM")
    @DeleteMapping("/delete")
    public Result delete(@RequestBody BomUpdateDeleteDTO dto) {
        BomEntity bomEntity;
        if (StringUtils.isNotBlank(dto.getBomNum())) {
            bomEntity = bomService.lambdaQuery().eq(BomEntity::getBomNum, dto.getBomNum()).one();
        } else if (StringUtils.isNotBlank(dto.getBomName())) {
            bomEntity = bomService.lambdaQuery().eq(BomEntity::getBomName, dto.getBomName()).one();
        } else {
            return Result.fail();
        }
        if (bomEntity == null) {
            return Result.success();
        }
        bomService.removeEntityById(bomEntity.getId());
        return Result.success();
    }

    /**
     * 通过id查询BOM详细信息
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "id", required = true),
            @Parameter(name = "是否仅查询简单的信息（不包含关联的数据）", description = "false"),
    })
    @Operation(summary = "通过id查询BOM详细信息", description = "通过id查询BOM详细信息")
    @GetMapping("/detail/{id}")
    public Result<BomEntity> detail(@PathVariable(value = "id") Integer id,
                                    @RequestParam(value = "isShowSimpleInfo", required = false, defaultValue = "false") Boolean isShowSimpleInfo) {
        if (isShowSimpleInfo) {
            BomEntity bomEntity = bomService.getById(id);
            if (bomEntity != null) {
                bomEntity.setBomRawMaterialEntities(bomRawMaterialService.getListByBomId(bomEntity.getId()));
            }
            return Result.success(bomEntity);
        }
        return Result.success(bomService.selectById(id));
    }

    /**
     * 通过物料编码查询最新BOM详细信息
     *
     * @param code
     * @return
     */
    @Parameters({
            @Parameter(name = "物料编码", description = "code", required = true),
            @Parameter(name = "skuId", description = "skuId")
    })
    @Operation(summary = "通过物料编码查询最新BOM详细信息")
    @GetMapping("/detail/by/code")
    public Result<BomEntity> detailByCode(@RequestParam(value = "code") String code,
                                          @RequestParam(value = "skuId", required = false) Integer skuId) {
        return Result.success(bomService.getLatestBomByCode(code, skuId));
    }

    /**
     * 审批
     */
    @Parameters({
            @Parameter(name = "approvalStatus", description = "审批状态"),
            @Parameter(name = "approvalSuggestion", description = "审批意见"),
            @Parameter(name = "actualApprover", description = "实际审批人"),
            @Parameter(name = "id", description = "bom ID")
    })
    @Operation(summary = "审批", description = "审批")
    @GetMapping("/examine/approve")
    public Result examineOrApprove(@RequestParam(value = "approvalStatus") Integer approvalStatus,
                                   @RequestParam(value = "approvalSuggestion", required = false) String approvalSuggestion,
                                   @RequestParam(value = "actualApprover", required = false) String actualApprover,
                                   @RequestParam(value = "id") Integer id) {
        bomService.examineOrApprove(approvalStatus, approvalSuggestion, id, actualApprover);
        return Result.success();
    }

    /**
     * 批量审批
     *
     * @return
     */
    @Operation(summary = "批量审批", description = "批量审批")
    @PostMapping("/approve/batch")
    public Result approveBatch(@RequestBody @Validated ApproveBatchDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        bomService.approveBatch(dto);
        return Result.success();
    }

    /**
     * 通过子物料编码，获取bom层级中父子物料的对应关系
     *
     * @param rawMaterialCodes 子物料编码
     * @return
     */
    @Operation(summary = "通过子物料编码，获取bom层级中父子物料的对应关系", description = "通过子物料编码，获取bom层级中父子物料的对应关系")
    @PostMapping("/tile/list")
    public Result<List<BomTileEntity>> getBomTileByRawMaterialCode(@RequestBody List<String> rawMaterialCodes) {
        List<BomTileEntity> bomTileEntities = bomTileService.lambdaQuery().in(BomTileEntity::getMaterialCode, rawMaterialCodes).list();
        return Result.success(bomTileEntities);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            bom.add：新增bom
            bom.update：修改bom
            bom.delete：删除bom
            bom.approvalStatusChange：审批bom""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增bom", description = "bom.add"),
                    @Parameter(name = "修改bom", description = "bom.update"),
                    @Parameter(name = "删除bom", description = "bom.delete"),
                    @Parameter(name = "审批bom", description = "bom.approvalStatusChange")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<BomEntity>> message() {
        return KafkaMessageResult.success();
    }


    /**
     * 通过物料编码获取对应BOM。并且获取所有子物料关联的物料信息
     *
     * @param bomMaterialSelectDTO 包含物料编码、特征参数ID和生产状态的DTO
     * @return
     */
    @Operation(summary = "通过物料查询bom树",
            description = "通过物料编码获取对应BOM。并且获取所有子物料关联的物料信息\n" +
                    "查询原则: 如果携带特征参数，先找特征参数的BOM，找不到则找无特征参数的BOM")
    @PostMapping("/get/relate/bom/material")
    public ResponseData getRelateBomMaterials(@RequestBody BomMaterialSelectDTO bomMaterialSelectDTO) {
        return success(bomService.getRelateBomMaterials(
                bomMaterialSelectDTO.getMaterialCode(),
                bomMaterialSelectDTO.getSkuId(),
                bomMaterialSelectDTO.getProductionState()));
    }

    /**
     * 批量新增BOM子物料
     *
     * @param dto BOM对象
     * @return
     */
    @Operation(summary = "批量新增BOM子物料")
    @PostMapping("/materials/batch/add")
    public Result<List<Integer>> batchAddMaterials(@RequestBody BomRawMaterialInsertDTO dto) {
        List<Integer> ids = bomService.batchAddMaterials(dto);
        return Result.success(ids);
    }

    /**
     * 批量更新BOM子物料
     *
     * @param dto BOM对象
     * @return
     */
    @Operation(summary = "批量更新BOM子物料")
    @PostMapping("/materials/batch/update")
    public Result<List<Integer>> batchUpdateMaterials(@RequestBody BomRawMaterialUpdateDTO dto) {
        List<Integer> ids = bomService.batchUpdateMaterials(dto);
        return Result.success(ids);
    }

    /**
     * 批量删除BOM子物料
     *
     * @param dto BOM对象
     * @return
     */
    @Operation(summary = "批量删除BOM子物料")
    @DeleteMapping("/materials/batch/delete")
    public Result<List<Integer>> batchDeleteMaterials(@RequestBody BomRawMaterialDeleteDTO dto) {
        List<Integer> ids = bomService.batchDeleteMaterials(dto);
        return Result.success(ids);
    }


}
