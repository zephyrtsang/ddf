package com.yelink.dfs.open.v1.material;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialTypeAddDTO;
import com.yelink.dfs.entity.product.dto.MaterialsSelectDTO;
import com.yelink.dfs.open.v1.common.dto.DictDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialDeleteDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialDetailDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialSelectDetailDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialTypeDetailDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialTypeInsert2DTO;
import com.yelink.dfs.open.v1.material.dto.MaterialTypeInsertDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialTypeSelectDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialUpdateDTO;
import com.yelink.dfs.open.v1.material.dto.UpdateInsertMaterialDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.MaterialTypeConfigFieldService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.dto.MaterialCodeAndSkuIdSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zhuang
 * @description 物料对外接口
 * @Date 2022/9/19
 */
@Tag(name = "工艺中心/V1/物料接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/materials")
public class MaterialOpenController extends BaseController {
    private final MaterialService materialService;
    private DictService dictService;
    private MaterialTypeConfigFieldService materialTypeConfigFieldService;
    private OpenApiConfigService openApiConfigService;

    /**
     * 查询物料列表
     *
     * @param materialDTO
     * @return
     */
    @Operation(summary = "查询物料列表")
    @PostMapping("/list")
    public Result<PageResult<MaterialSelectDetailDTO>> list(@RequestBody MaterialsSelectDTO materialDTO) {
        Page<MaterialEntity> list = materialService.getList(materialDTO);
        Page<MaterialSelectDetailDTO> materialSelectDetailDTOPage = JacksonUtil.convertPage(list, MaterialSelectDetailDTO.class);
        return Result.success(materialSelectDetailDTOPage);
    }

    /**
     * 新增物料
     *
     * @param materialDTO 物料对象
     * @return
     */
    @PostMapping("/insert")
    @Operation(summary = "新增物料", description = "返回状态码说明：\n" +
            "1535：物料编号重复")
    public Result add(@RequestBody @Validated MaterialDTO materialDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        MaterialEntity entity = JSON.parseObject(JSON.toJSONString(materialDTO), MaterialEntity.class);
        Date now = new Date();
        entity.setUpdateTime(entity.getUpdateTime() == null ? now : entity.getUpdateTime());
        entity.setCreateTime(entity.getCreateTime() == null ? now : entity.getCreateTime());
        materialService.saveEntity(entity);
        return Result.success(entity.getId());
    }

    /**
     * 新增生效物料
     *
     * @param materialDTO 物料对象
     * @return
     */
    @Operation(summary = "新增生效物料", description = "返回状态码说明：\n" +
            "1535：物料编号重复")
    @PostMapping("/insert/released")
    public Result addReleasedEntity(@RequestBody @Validated MaterialDTO materialDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        MaterialEntity materialEntity = JSON.parseObject(JSON.toJSONString(materialDTO), MaterialEntity.class);
        materialEntity.setCreateTime(new Date());
        materialEntity.setUpdateTime(new Date());
        materialService.saveReleasedEntity(materialEntity);
        return Result.success(materialEntity.getId());
    }

    /**
     * 新增-更新物料
     *
     * @param materialDTO 物料对象
     * @return
     */
    @PostMapping("/upsert")
    @Operation(summary = "新增-更新物料", description = "唯一标识:物料编码，不存在新增，存在则更新，返回状态码说明：\n" + "1535：物料编号重复")
    public Result upsert(@RequestBody @Validated UpdateInsertMaterialDTO materialDTO, BindingResult bindingResult) {
        //忽略父类对于Type字段的校验
        String typeField = ColumnUtil.getField(UpdateInsertMaterialDTO::getType);
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            if (fieldError.getField().equals(typeField)) {
                continue;
            }
            throw new ParamException(fieldError.getDefaultMessage());
        }

        MaterialEntity entity = materialService.upsert(materialDTO);
        return Result.success(entity.getId());
    }

    /**
     * 更新物料
     *
     * @param materialUpdateDTO 物料对象
     * @return
     */
    @Operation(summary = "更新物料", description = "特殊状态码  1535:物料编号重复")
    @PutMapping("/update")
    public Result update(@RequestBody @Validated MaterialUpdateDTO materialUpdateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        materialUpdateDTO.setUpdateTime(new Date());
        materialService.updateEntity(JacksonUtil.convertObject(materialUpdateDTO, MaterialEntity.class));
        return Result.success();
    }

    /**
     * 删除物料
     *
     * @param id 物料ID
     * @return
     */
    @Parameter(name = "id", required = true, description = "物料ID")
    @Operation(summary = "删除物料")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        materialService.removeEntityById(id);
        return Result.success();
    }

    /**
     * 通过名称/编码删除物料
     *
     * @param dto
     * @return
     */
    @Operation(summary = "通过名称/编码删除物料")
    @DeleteMapping("/delete")
    public Result delete(@RequestBody MaterialDeleteDTO dto) {
        MaterialEntity entity;
        if (StringUtils.isNotBlank(dto.getName())) {
            entity = materialService.lambdaQuery().eq(MaterialEntity::getName, dto.getName()).one();
        } else if (StringUtils.isNotBlank(dto.getCode())) {
            entity = materialService.lambdaQuery().eq(MaterialEntity::getCode, dto.getCode()).one();
        } else {
            return Result.fail();
        }
        if (entity == null) {
            return Result.success();
        }
        materialService.removeEntityById(entity.getId());
        return Result.success();
    }

    /**
     * 根据物料编码查询物料详细信息
     *
     * @param dto 物料code
     * @return
     */
    @Operation(summary = "根据物料编码查询物料详细信息")
    @PostMapping("/detail")
    public Result<MaterialSelectDetailDTO> detail(@RequestBody MaterialDetailDTO dto) {
        MaterialEntity materialEntity;
        if (dto.getIsShowSimpleInfo() != null && dto.getIsShowSimpleInfo()) {
            materialEntity = StringUtils.isBlank(dto.getCode()) ?
                    materialService.lambdaQuery().eq(MaterialEntity::getName, dto.getName()).last("limit 1").one() :
                    materialService.getSimpleMaterialByCode(dto.getCode());
            materialService.setMaterialUnit(materialEntity);
            return Result.success(JacksonUtil.convertObject(materialEntity, MaterialSelectDetailDTO.class));
        }
        if (StringUtils.isBlank(dto.getCode())) {
            materialEntity = materialService.lambdaQuery().eq(MaterialEntity::getName, dto.getName()).last("limit 1").one();
            if (Objects.isNull(materialEntity)) {
                return Result.success();
            }
            materialEntity = materialService.selectByMaterialCode(materialEntity.getCode());
        } else {
            materialEntity = materialService.selectByMaterialCode(dto.getCode());
        }
        materialService.setMaterialUnit(materialEntity);
        return Result.success(JacksonUtil.convertObject(materialEntity, MaterialSelectDetailDTO.class));
    }

    /**
     * 根据物料和sku查询 符合条件的物料code和skuId
     *
     * @param skuSelectDTO
     * @return
     */
    @Operation(summary = "根据物料和sku查询 符合条件的物料code和skuId")
    @PostMapping("/attr/info")
    public Result<MaterialSkuDTO> listCodesAndSkuIdsByCondition(@RequestBody MaterialSkuEntitySelectDTO skuSelectDTO) {
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        return Result.success(skuDTO);
    }

    /**
     * 根据物料编码、skuId 查询物料信息
     *
     * @param dto 物料code
     * @return
     */
    @Operation(summary = "根据物料编码、skuId 查询物料信息")
    @PostMapping("/sku/detail")
    public Result<MaterialSelectDetailDTO> detailByCodeAndSkuId(@RequestBody MaterialDetailDTO dto) {
        if (dto.getIsShowSimpleInfo() != null && dto.getIsShowSimpleInfo()) {
            MaterialEntity materialEntity = materialService.getEntityByCodeAndSkuIdAndShowBom(dto.getCode(), dto.getSkuId());
            materialService.setMaterialUnit(materialEntity);
            return Result.success(JacksonUtil.convertObject(materialEntity, MaterialSelectDetailDTO.class));
        }
        MaterialEntity materialEntity = materialService.selectByCodeAndSkuId(dto.getCode(), dto.getSkuId());
        return Result.success(JacksonUtil.convertObject(materialEntity, MaterialSelectDetailDTO.class));
    }

    /**
     * 根据物料编码、skuId 查询物料信息
     *
     * @return
     */
    @Operation(summary = "根据物料编码、skuId 查询物料集合")
    @PostMapping("/sku/list")
    public Result<Map<String, MaterialEntity>> detailByCodeAndSkuId(@RequestBody List<MaterialCodeAndSkuIdSelectDTO> codeSkuIds) {
        return Result.success(materialService.getMaterialEntity(codeSkuIds));
    }

    /**
     * ######################## 物料类型 ###################################
     */
    @PostMapping("/common/type/list")
    @Operation(summary = "查询物料类型列表", description = "查询物料类型列表")
    public Result<PageResult<DictEntity>> commonTypeList(@RequestBody MaterialTypeSelectDTO dto) {
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();

        current = current == null ? 1 : current;
        size = size == null ? 100 : size > 100 ? 100 : size;

        DictDTO build = DictDTO.builder().name(dto.getName()).id(dto.getId()).type(DictTypeEnum.MATERIAL_TYPE.getType()).current(current).size(size).build();
        Page<DictEntity> list = dictService.commonTypeList(build);
        return Result.success(list);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询物料类型详情", description = "查询物料类型详情")
    @Parameter(name = "id", description = "主键id")
    public Result<MaterialTypeAddDTO> getMaterialTypeDetail(@PathVariable(value = "id") Integer id) {
        DictEntity entity = dictService.getById(id);
        List<MaterialTypeConfigFieldEntity> list = materialTypeConfigFieldService.lambdaQuery().eq(MaterialTypeConfigFieldEntity::getMaterialTypeId, id).list();
        MaterialTypeAddDTO build = MaterialTypeAddDTO.builder().dictEntity(entity).materialTypeConfigFieldEntityList(list).build();
        return Result.success(build);
    }

    @PostMapping("/detail/name")
    @Operation(summary = "查询物料类型详情", description = "询物料类型详情")
    public Result<MaterialTypeAddDTO> getMaterialTypeDetailByName(@RequestBody MaterialTypeDetailDTO dto) {
        DictEntity entity = materialService.getMaterialTypeByName(dto.getName());
        List<MaterialTypeConfigFieldEntity> list = new ArrayList<>();
        if (entity != null) {
            list = materialTypeConfigFieldService.lambdaQuery().eq(MaterialTypeConfigFieldEntity::getMaterialTypeId, entity.getId()).list();
        }
        MaterialTypeAddDTO build = MaterialTypeAddDTO.builder().dictEntity(entity).materialTypeConfigFieldEntityList(list).build();
        return Result.success(build);
    }

    @PostMapping("/material/type/insert")
    @Operation(summary = "新增物料类型信息", description = "新增物料类型信息")
    public Result addMaterialType(@RequestBody MaterialTypeInsertDTO dto) {
        materialService.addMaterialTypeWithDefaultConfig(dto);
        return Result.success();
    }

    @PostMapping("/material/type/upsert")
    @Operation(summary = "新增-更新物料类型信息", description = "新增-更新物料类型信息,唯一标识:物料类型名称，不存在新增，存在则更新")
    public Result upsertMaterialType(@RequestBody MaterialTypeInsertDTO dto) {
        materialService.upsertMaterialType(dto);
        return Result.success();
    }

    @PostMapping("/material/type/upsert2")
    @Operation(summary = "新增-更新物料类型信息", description = "新增-更新物料类型信息,唯一标识:物料类型编码，不存在新增，存在则更新")
    public Result upsertMaterialType(@RequestBody MaterialTypeInsert2DTO dto) {
        materialService.upsertMaterialType2(dto);
        return Result.success();
    }

    @PutMapping("/material/type/update")
    @Operation(summary = "更新物料类型信息", description = "更新物料类型信息")
    public Result updateMaterialType(@RequestBody MaterialTypeAddDTO entity) {
        entity.getDictEntity().setUpdateTime(new Date());
        dictService.updateMaterialType(entity);
        return Result.success(entity);
    }

    @DeleteMapping("/material/type/delete/{id}")
    @Parameter(name = "id", description = "物料类型id")
    @Operation(summary = "删除物料类型信息", description = "删除物料类型信息")
    public Result deleteMaterialType(@PathVariable Integer id) {
        DictEntity entity = dictService.getById(id);
        dictService.removeMaterialTypeById(id);
        return Result.success(entity);
    }

/*    @PostMapping("/inventory/ledger/list")
    @Operation(summary = "物料台账列表", hidden = true)
    public Result<PageResult<StockInventoryLedgerReq>> inventoryLedgerList(@RequestBody StockInventoryLedgerRes res) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel, WmsOpenApiEnum.INVENTORY_LEDGER_LIST.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, WmsOpenApiEnum.INVENTORY_LEDGER_LIST.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(res).build();
        JSONObject request = ExtApiUtil.call(req);
        PageResult<StockInventoryLedgerReq> stockInventoryLedgerReq = request != null ? ExtApiUtil.generateResult(JSONArray.parseObject(request.toJSONString(), new TypeReference<Result<PageResult<StockInventoryLedgerReq>>>() {
        })) : new PageResult<>();
        return Result.success(stockInventoryLedgerReq);
    }*/

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            materialType.add：新增物料类型
            materialType.update：修改物料类型
            materialType.delete：删除物料类型
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增物料类型", description = "materialType.add"),
                    @Parameter(name = "修改物料类型", description = "materialType.update"),
                    @Parameter(name = "删除物料类型", description = "materialType.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<DictEntity>> message() {
        return KafkaMessageResult.success();
    }

}
