package com.yelink.dfs.open.v1.material;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.material.dto.MaterialAuxiliaryAttrSkuInsertDTO;
import com.yelink.dfs.open.v1.material.dto.MaterialAuxiliaryAttrSkuSyncDTO;
import com.yelink.dfs.service.product.MaterialAuxiliaryAttrSkuService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.dfs.MaterialSkuAndAttrDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuInsertResDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrSkuEntity;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zhuang
 * @description 物料sku
 * @Date 2021/4/14
 */
@Tag(name = "工艺中心/V1/物料特征参数（sku）接口")
@Slf4j
@Validated
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/material/sku")
public class MaterialSkuOpenController extends BaseController {

    private MaterialAuxiliaryAttrSkuService materialSkuService;

    /**
     * 查询特征参数和sku列表
     *
     * @param skuDTO
     * @return
     */
    @Operation(summary = "查询特征参数和sku列表", description = "查询特征参数和sku列表")
    @PostMapping("/attr/list")
    public Result<List<MaterialAuxiliaryAttrSkuEntity>> getAttrList(@RequestBody @Valid MaterialSkuAndAttrDTO skuDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        List<MaterialAuxiliaryAttrSkuEntity> list = materialSkuService.getAttrList(skuDTO);
        return Result.success(list);
    }

    /**
     * 新增物料sku
     *
     * @param
     * @return
     */
    @Operation(summary = "新增物料sku", description = "新增物料sku，sku信息由dfs生成")
    @PostMapping("/add")
    public Result<MaterialSkuInsertResDTO> add(@RequestBody @Valid List<MaterialAuxiliaryAttrSkuInsertDTO> list, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        if (CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.MATERIAL_SKU_LIST_IS_EMPTY);
        }
        MaterialSkuInsertResDTO skuDTO = materialSkuService.add(JacksonUtil.convertArray(list, MaterialAuxiliaryAttrSkuEntity.class), getUsername());
        return Result.success(skuDTO);
    }

    /**
     * 同步物料sku
     *
     * @param
     * @return
     */
    @Operation(summary = "同步物料sku", description = "同步物料sku")
    @PostMapping("/sync")
    public Result syncSku(@RequestBody @Valid List<MaterialAuxiliaryAttrSkuSyncDTO> list, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        if (CollectionUtils.isEmpty(list)) {
            throw new ResponseException(RespCodeEnum.MATERIAL_SKU_LIST_IS_EMPTY);
        }
        materialSkuService.syncSku(JacksonUtil.convertArray(list, MaterialAuxiliaryAttrSkuEntity.class));
        return Result.success();
    }

}
