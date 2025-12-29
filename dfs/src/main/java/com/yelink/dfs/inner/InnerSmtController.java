package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfs.constant.product.MaterialStateEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialsSelectDTO;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.product.MaterialAuxiliaryAttrService;
import com.yelink.dfs.service.product.MaterialInspectMethodService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.api.dfs.BarCodeInterface;
import com.yelink.dfscommon.api.dfs.MaterialInterface;
import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommMaterialSkuEntitySelectDTO;
import com.yelink.dfscommon.dto.MaterialCodeAndSkuIdSelectDTO;
import com.yelink.dfscommon.dto.dfs.BarCodeDTO;
import com.yelink.dfscommon.dto.dfs.BarCodeSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.entity.dfs.material.MaterialInspectMethodEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author xiong
 * @description smt
 * @Date 2021/07/28
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerSmtController extends BaseController implements MaterialInterface, BarCodeInterface {

    private MaterialService materialService;
    private BarCodeService barCodeService;
    private final AppendixService appendixService;
    private SkuService skuService;
    private MaterialAuxiliaryAttrService materialAuxiliaryAttrService;
    private SysUserService sysUserService;
    private DictService dictService;
    private MaterialInspectMethodService materialInspectMethodService;
    private SysUserService userService;

    @Override
    public ResponseData detail(String code) {
        MaterialEntity entity = materialService.selectByMaterialCode(code);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData detailByCodeAndSkuId(String code, Integer skuId) {
        MaterialEntity entity = materialService.selectByCodeAndSkuId(code, skuId);
        return ResponseData.success(entity);
    }

    @Override
    public ResponseData simpleDetail(String code) {
        return ResponseData.success(this.getEntity(code));
    }

    private MaterialEntity getEntity(String code) {
        MaterialEntity entity = materialService.getSimpleMaterialByCode(code);
        if (entity != null) {
            entity.setSortName(MaterialSortEnum.getNameByCode(entity.getSort()));
            entity.setStateName(MaterialStateEnum.getNameByCode(entity.getState()));
            // 查询关联的特征参数
            entity.setAuxiliaryAttrEntities(materialAuxiliaryAttrService.lambdaQuery().eq(MaterialAuxiliaryAttrEntity::getMaterialCode, entity.getCode()).list());
        }
        return entity;
    }

    @Override
    public ResponseData simpleDetailByCodeAndSkuId(String code, Integer skuId) {
        MaterialEntity materialEntity = this.getEntity(code);
        if (materialEntity != null && skuId != null) {
            SkuEntity skuEntity = skuService.getById(skuId);
            materialEntity.setSkuEntity(skuEntity);
        }
        return ResponseData.success(materialEntity);
    }

    @Override
    public ResponseData listSimpleMaterialByCodesAndSkuIds(List<MaterialCodeAndSkuIdSelectDTO> codeAndSkuIds) {
        List<MaterialEntity> materials = materialService.listSimpleMaterialByCodesAndSkuIds(codeAndSkuIds);
        return ResponseData.success(materials);
    }

    @Override
    public ResponseData getMaterialsByCodes(String materialCodes) {
        List<MaterialEntity> list = new ArrayList<>();
        if (StringUtils.isNotBlank(materialCodes)) {
            List<String> materialCodeList = Arrays.asList(materialCodes.split(","));
            list = materialService.getMaterialsByCodes(materialCodeList);
        }
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getList(com.yelink.dfscommon.dto.MaterialsSelectDTO materialsSelectDT) {
        MaterialsSelectDTO materials = new MaterialsSelectDTO();
        BeanUtils.copyProperties(materialsSelectDT, materials);
        Page<MaterialEntity> list = materialService.getList(materials);
        return ResponseData.success(list);
    }

    /**
     * 根据codes查询物料列表信息
     *
     * @param materialCodes
     * @return
     */
    @Override
    public ResponseData getSimpleMaterialsByCodes(List<String> materialCodes) {
        if (CollectionUtils.isEmpty(materialCodes)) {
            return ResponseData.success(new ArrayList<>());
        }
        List<MaterialEntity> list = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .list();
        return ResponseData.success(list);
    }

    /**
     * 添加条码业务逻辑
     *
     * @param barCodeDTO
     * @return
     */
    @Override
    public ResponseData addBarCode(BarCodeDTO barCodeDTO) {
        BarCodeEntity barCodeEntity = barCodeService.getByBarCode(barCodeDTO.getBarCode());
        if (barCodeEntity != null) {
            return ResponseData.success();
        }
        BarCodeEntity codeEntity = JSON.parseObject(JSON.toJSONString(barCodeDTO), BarCodeEntity.class);
        // 在主线程中获取请求上下文（用于异步方法中记录操作日志）
        com.yelink.oplog.context.RequestContextHelper.RequestContext context =
                com.yelink.oplog.context.RequestContextHelper.getCurrentContext();
        barCodeService.generateAndAddBarCode(codeEntity, context);
        return ResponseData.success();
    }

    @Override
    public ResponseData getByBarCode(String scanCode) {
        BarCodeEntity barCodeEntity = barCodeService.getByBarCode(scanCode);
        return ResponseData.success(barCodeEntity);
    }

    @Override
    public ResponseData getByBarCodeId(String scanCodeId) {
        BarCodeEntity barCodeEntity = barCodeService.getById(scanCodeId);
        return ResponseData.success(barCodeEntity);
    }

    @Override
    public ResponseData getList(BarCodeSelectDTO selectDTO) {
        List<BarCodeEntity> barCodeEntities = barCodeService.lambdaQuery()
                .eq(StringUtils.isNotBlank(selectDTO.getRelateNumber()), BarCodeEntity::getRelateNumber, selectDTO.getRelateNumber())
                .eq(StringUtils.isNotBlank(selectDTO.getBarCode()), BarCodeEntity::getBarCode, selectDTO.getBarCode())
                .in(!CollectionUtils.isEmpty(selectDTO.getBarCodes()), BarCodeEntity::getBarCode, selectDTO.getBarCodes())
                .eq(StringUtils.isNotBlank(selectDTO.getRuleType()), BarCodeEntity::getRuleType, selectDTO.getRuleType())
                .eq(StringUtils.isNotBlank(selectDTO.getMaterialCode()), BarCodeEntity::getMaterialCode, selectDTO.getMaterialCode())
                .eq(null != selectDTO.getState(), BarCodeEntity::getState, selectDTO.getState())
                .eq(selectDTO.getSkuId() != null, BarCodeEntity::getSkuId, selectDTO.getSkuId())
                .in(!CollectionUtils.isEmpty(selectDTO.getRelateNumbers()), BarCodeEntity::getRelateNumber, selectDTO.getRelateNumbers())
                .list();
        showName(barCodeEntities);
        return ResponseData.success(barCodeEntities);
    }

    private void showName(List<BarCodeEntity> barCodeEntities) {
        if (CollectionUtils.isEmpty(barCodeEntities)) {
            return;
        }
        List<String> usernames = Stream.concat(
                barCodeEntities.stream().map(BarCodeEntity::getCreateBy),
                barCodeEntities.stream().map(BarCodeEntity::getUpdateBy)
        ).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);

        List<String> materialCodes = barCodeEntities.stream().map(BarCodeEntity::getMaterialCode).collect(Collectors.toList());
        List<MaterialEntity> materialEntities = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list();
        Map<String, MaterialEntity> materialMap = materialEntities.stream().collect(Collectors.toMap(MaterialEntity::getCode, o -> o));
        barCodeEntities.forEach(barCodeEntity -> {
            barCodeEntity.setCreateByNickName(userNameNickMap.get(barCodeEntity.getCreateBy()));
            barCodeEntity.setUpdateByNickName(userNameNickMap.get(barCodeEntity.getUpdateBy()));
            barCodeEntity.setMaterialFields(materialMap.get(barCodeEntity.getMaterialCode()));
        });
    }

    @Override
    public ResponseData saveBarCode(BarCodeDTO barCodeDTO) {
        barCodeDTO.setBarCodeId(null);
        BarCodeEntity barCodeEntity = barCodeService.getByBarCode(barCodeDTO.getBarCode());
        if (barCodeEntity != null) {
            return ResponseData.success();
        }
        BarCodeEntity codeEntity = JSON.parseObject(JSON.toJSONString(barCodeDTO), BarCodeEntity.class);
        barCodeService.save(codeEntity);
        return ResponseData.success();
    }

    @Override
    public ResponseData batchSaveBarCode(List<BarCodeDTO> dtos) {
        for (BarCodeDTO dto : dtos) {
            dto.setBarCodeId(null);
        }
        List<BarCodeEntity> barCodeEntities = JacksonUtil.convertArray(dtos, BarCodeEntity.class);
        barCodeService.saveOrUpdateBatch(barCodeEntities);
        return ResponseData.success();
    }

    @Override
    public ResponseData updateBatchById(List<BarCodeDTO> barCodeDTOs) {
        List<BarCodeEntity> barCodeEntities = JSON.parseArray(JSON.toJSONString(barCodeDTOs), BarCodeEntity.class);
        barCodeService.updateBatchById(barCodeEntities);
        return ResponseData.success();
    }

    @Override
    public ResponseData updateStateByBarCode(String barcode, Integer state) {
        barCodeService.lambdaUpdate().eq(BarCodeEntity::getBarCode, barcode)
                .set(BarCodeEntity::getState, state)
                .update();
        return ResponseData.success();
    }

    @Override
    public ResponseData deleteBarCodeByRelateNumber(String relateNumber, List<String> materielCodes) {
        barCodeService.lambdaUpdate()
                .eq(BarCodeEntity::getRelateNumber, relateNumber)
                .in(!CollectionUtils.isEmpty(materielCodes), BarCodeEntity::getMaterialCode, materielCodes)
                .remove();
        return ResponseData.success();
    }

    @Override
    public ResponseData getMaterialRelease() {
        List<MaterialEntity> list = materialService.lambdaQuery()
                .eq(MaterialEntity::getState, MaterialStateEnum.RELEASE.getCode())
                .list();
        List<String> materialCodes = null;
        if (!CollectionUtils.isEmpty(list)) {
            materialCodes = list.stream().map(MaterialEntity::getCode).collect(Collectors.toList());
        }
        return ResponseData.success(materialCodes);
    }

    @Override
    public ResponseData listCodesByCondition(CommMaterialEntitySelectDTO materialFields) {
        List<String> codes = new ArrayList<>();
        if (!Objects.isNull(materialFields)) {
            MaterialEntitySelectDTO materialEntitySelectDTO = new MaterialEntitySelectDTO();
            BeanUtils.copyProperties(materialFields, materialEntitySelectDTO);
            codes = materialService.materialCodesByMaterialFields(materialEntitySelectDTO);
        }
        return ResponseData.success(codes);
    }

    @Override
    public ResponseData listCodesAndSkuIdsByCondition(CommMaterialSkuEntitySelectDTO skuSelectDTO) {
        MaterialSkuEntitySelectDTO materialEntitySelectDTO = JacksonUtil.convertObject(skuSelectDTO, MaterialSkuEntitySelectDTO.class);
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(materialEntitySelectDTO);
        return ResponseData.success(skuDTO);
    }

    @Override
    public ResponseData getMaterialEntityByCode(String code) {
        MaterialEntity materialEntity = materialService.getMaterialEntityByCode(code);
        return success(materialEntity);
    }

    @Override
    public ResponseData getEntityByCodeAndSkuId(String code, Integer skuId) {
        MaterialEntity materialEntity = materialService.getEntityByCodeAndSkuId(code, skuId);
        return success(materialEntity);
    }

    @Override
    public ResponseData listFileByCode(String code) {
        MaterialEntity one = materialService.lambdaQuery()
                .select(MaterialEntity::getId, MaterialEntity::getCode)
                .eq(MaterialEntity::getCode, code)
                .one();
        List<AppendixEntity> appendixEntities = new ArrayList<>();
        if (Objects.nonNull(one)) {
            appendixEntities = appendixService.lambdaQuery()
                    .eq(AppendixEntity::getRelateId, one.getId())
                    .eq(AppendixEntity::getType, AppendixTypeEnum.MATERIAL_APPENDIX.getCode())
                    .list();
        }
        return ResponseData.success(appendixEntities);
    }

    @Override
    public ResponseData listByIds(List<Integer> materialIds) {
        List<String> materialCodes = materialService.lambdaQuery().in(MaterialEntity::getId, materialIds).list().stream().map(MaterialEntity::getCode).collect(Collectors.toList());
        return ResponseData.success(materialCodes);
    }

    @Override
    public ResponseData getSkusByIds(Set<Integer> skuIds) {
        List<SkuEntity> list = skuService.getSkusByIds(skuIds);
        return ResponseData.success(list);
    }

    @Override
    public ResponseData getMaterialEntityListByIds(List<Integer> materialIds) {
        List<MaterialEntity> materialEntities = materialService.listByIds(materialIds);
        for (MaterialEntity materialEntity : materialEntities) {
            materialEntity.setSortName(MaterialSortEnum.getNameByCode(materialEntity.getSort()));
            materialEntity.setTypeName(dictService.getNameById(materialEntity.getType()));
        }
        return ResponseData.success(materialEntities);
    }

    @Override
    public ResponseData materialCodesByMaterialFields(com.yelink.dfscommon.dto.MaterialEntitySelectDTO materialFields) {
        MaterialEntitySelectDTO materialEntitySelectDTO = JacksonUtil.convertObject(materialFields, MaterialEntitySelectDTO.class);
        List<String> materialCodes = materialService.materialCodesByMaterialFields(materialEntitySelectDTO);
        return ResponseData.success(materialCodes);

    }

    @Override
    public ResponseData listMaterialInspectMethod(List<String> materialCodes) {
        if (CollectionUtils.isEmpty(materialCodes)) {
            return ResponseData.success(new ArrayList<>());
        }
        List<MaterialInspectMethodEntity> list = materialInspectMethodService.lambdaQuery()
                .in(MaterialInspectMethodEntity::getMaterialCode, materialCodes)
                .list();
        return ResponseData.success(list);
    }
}
