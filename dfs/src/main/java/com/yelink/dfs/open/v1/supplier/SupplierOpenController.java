package com.yelink.dfs.open.v1.supplier;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import com.yelink.dfs.entity.supplier.dto.SupplierMaterialDTO;
import com.yelink.dfs.open.v1.supplier.dto.MaterialInsertDTO;
import com.yelink.dfs.open.v1.supplier.dto.MaterialSelectDTO;
import com.yelink.dfs.open.v1.supplier.dto.MaterialUpdateInsertDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDeleteDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDetailDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierSelectDTO;
import com.yelink.dfs.open.v1.supplier.dto.SupplierUpdateDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.supplier.SupplierMaterialService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.supplier.SupplierMaterialSelectDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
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
 * @author zhuang
 * @description 供应商档案对外接口
 * @Date 2022/9/17
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/suppliers")
@Tag(name = "工作中心/V1/供应商档案接口")
public class SupplierOpenController extends BaseController {

    private SupplierService supplierService;
    private SupplierMaterialService supplierMaterialService;
    private MessagePushToKafkaService messagePushToKafkaService;

    /**
     * 查询供应商详细信息，同时查询绑定的物料
     *
     * @param dto 供应商编号
     * @return
     */
    @PostMapping("/detail")
    @Operation(summary = "查询供应商详细信息")
    public Result<SupplierEntity> detail(@RequestBody SupplierDetailDTO dto) {
        return Result.success(supplierService.getEntityByCode(dto));
    }

    /**
     * 查询供应商列表
     *
     * @return
     */
    @PostMapping("/list")
    @Operation(summary = "查询供应商列表")
    public Result<PageResult<SupplierEntity>> getPage(@RequestBody SupplierSelectDTO dto) {
        Page<SupplierEntity> page = supplierService.supplierOpenPage(dto);
        return Result.success(page);
    }

    /**
     * 新增供应商，同时绑定所关联的原料
     *
     * @param supplierDTO 供应商对象
     * @return
     */
    @Operation(summary = "新增供应商", description = "返回状态码说明：\n" +
            "1233：客户名称不能重复")
    @PostMapping("/insert")
    public Result<Integer> add(@RequestBody @Valid SupplierDTO supplierDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SupplierEntity entity = JacksonUtil.convertObject(supplierDTO, SupplierEntity.class);
        Date now = new Date();
        entity.setCreateTime(entity.getCreateTime() == null ? now : entity.getCreateTime());
        entity.setUpdateTime(entity.getUpdateTime() == null ? now : entity.getUpdateTime());
        supplierService.saveEntity(entity);
        return Result.success(entity.getId());
    }

    /**
     * 新增生效的供应商
     *
     * @param supplierDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增生效的供应商，同时绑定所关联的原料", description = "返回状态码说明：\n" +
            "1233：客户名称不能重复")
    @PostMapping("/insert/released")
    public Result<Integer> addReleasedEntity(@RequestBody @Valid SupplierDTO supplierDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SupplierEntity entity = JacksonUtil.convertObject(supplierDTO, SupplierEntity.class);

        Date now = new Date();
        entity.setUpdateTime(entity.getUpdateTime() == null ? now : entity.getUpdateTime());
        entity.setCreateTime(entity.getCreateTime() == null ? now : entity.getCreateTime());
        supplierService.saveReleasedEntity(entity);
        return Result.success(entity.getId());
    }

    /**
     * 新增-更新供应商
     *
     * @param supplierDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "新增-更新供应商", description = "唯一标识:供应商编码，不存在新增，存在则更新，返回状态码说明：\n" +
            "1233：客户名称不能重复")
    @PostMapping("/upsert")
    public Result<Integer> upsert(@RequestBody @Valid SupplierDTO supplierDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SupplierEntity entity = JacksonUtil.convertObject(supplierDTO, SupplierEntity.class);
        supplierService.upsert(entity);
        return Result.success(entity.getId());
    }

    /**
     * 修改供应商
     *
     * @param updateDTO 供应商对象
     * @return
     */
    @Operation(summary = "修改供应商", description = "返回状态码说明：\n" +
            "1233：客户名称不能重复")
    @PutMapping("/update")
    public Result update(@RequestBody @Valid SupplierUpdateDTO updateDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        updateDTO.setUpdateTime(new Date());
        SupplierEntity entity = JacksonUtil.convertObject(updateDTO, SupplierEntity.class);
        supplierService.updateEntityById(entity);
        return Result.success();
    }

    /**
     * 删除供应商对象，同时删除绑定的物料信息
     *
     * @param id 供应商ID
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除供应商")
    @Parameter(name = "id", required = true, description = "供应商ID")
    public Result delete(@PathVariable Integer id) {
        SupplierEntity entity = supplierService.getById(id);
        supplierService.removeById(id);
        supplierMaterialService.removeBySupplierId(id);
        // 调用删除供应商的方法时，推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SUPPLIER_DELETE_MESSAGE);
        return Result.success();
    }

    /**
     * 删除供应商对象，同时删除绑定的物料信息
     *
     * @param dto
     * @return
     */
    @DeleteMapping("/delete")
    @Operation(summary = "通过名称/编码删除供应商")
    public Result delete(@RequestBody SupplierDeleteDTO dto) {
        SupplierEntity entity;
        if (StringUtils.isNotBlank(dto.getCode())) {
            entity = supplierService.lambdaQuery().eq(SupplierEntity::getCode, dto.getCode()).one();
        } else if (StringUtils.isNotBlank(dto.getName())) {
            entity = supplierService.lambdaQuery().eq(SupplierEntity::getName, dto.getName()).one();
        } else {
            return Result.fail();
        }
        if (entity == null) {
            return Result.success();
        }
        delete(entity.getId());
        return Result.success();
    }

    /**
     * 查询供应商物料清单列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/material/list")
    @Operation(summary = "查询供应商物料清单列表")
    public Result<PageResult<SupplierMaterialEntity>> getSupplierMaterialList(@RequestBody SupplierMaterialSelectDTO dto) {
        Page<SupplierMaterialEntity> page = supplierMaterialService.getSupplierMaterialListByCondition(dto);
        return Result.success(page);
    }

    /**
     * 通过物料编码查询供应商物料列表
     *
     * @return
     */
    @PostMapping("/materials")
    @Operation(summary = "通过物料编码查询供应商物料列表", hidden = true)
    public Result<List<SupplierMaterialDTO>> getMaterials(@RequestBody MaterialSelectDTO dto) {
        List<SupplierMaterialDTO> list = supplierService.getMaterials(dto.getMaterialCode());
        return Result.success(list);
    }

    /**
     * 添加供应商物料清单
     *
     * @param
     * @return
     */
    @PostMapping("/insert/material")
    @Operation(summary = "添加供应商物料清单")
    public Result<Integer> addSupplierMaterials(@RequestBody MaterialInsertDTO entity) {
        SupplierEntity supplierEntity = JacksonUtil.convertObject(entity, SupplierEntity.class);
        supplierService.refreshSupplierMaterialsBySupplier(supplierEntity);
        return Result.success(supplierEntity.getId());
    }

    /**
     * 新增-更新供应商物料清单
     *
     * @param
     * @return
     */
    @PostMapping("/upsert/materials")
    @Operation(summary = "新增-更新供应商物料清单", description = "唯一标识:供应商编码+原料编码，不存在新增，存在则更新")
    public Result upsertSupplierMaterials(@RequestBody MaterialUpdateInsertDTO dto) {
        supplierService.upsertSupplierMaterials(dto);
        return Result.success();
    }

    /**
     * 删除供应商物料清单
     *
     * @param
     * @return
     */
    @Operation(summary = "删除供应商物料清单")
    @Parameters({
            @Parameter(name = "supplierId", required = true, description = "供应商ID"),
            @Parameter(name = "materialId", required = true, description = "物料ID"),
    })
    @DeleteMapping("/delete/material")
    public Result deleteRawMaterial(@RequestParam(value = "supplierId") Integer supplierId,
                                    @RequestParam(value = "materialId") Integer materialId) {
        supplierMaterialService.removeEntityById(materialId, supplierId);
        return Result.success();
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            supplier.add：新增供应商
            supplier.update：修改供应商
            supplier.delete：删除供应商
            supplier.statusChange：供应商状态改变
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增供应商", description = "supplier.add"),
                    @Parameter(name = "修改供应商", description = "supplier.update"),
                    @Parameter(name = "删除供应商", description = "supplier.delete"),
                    @Parameter(name = "供应商状态改变", description = "supplier.statusChange")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<SupplierEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            supplierMaterial.add：添加供应商物料
            supplierMaterial.delete：删除供应商物料""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "添加供应商物料", description = "supplierMaterial.add"),
                    @Parameter(name = "删除供应商物料", description = "supplierMaterial.delete")
            })
    @GetMapping("/kafka/message2")
    public KafkaMessageResult<NewMessageEntity<SupplierMaterialEntity>> message2() {
        return KafkaMessageResult.success();
    }

}
