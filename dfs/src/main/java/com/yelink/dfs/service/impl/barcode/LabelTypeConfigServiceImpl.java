package com.yelink.dfs.service.impl.barcode;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.barcode.dto.RuleTypeDTO;
import com.yelink.dfs.mapper.barcode.LabelTypeConfigMapper;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeInsertDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeSelectDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeUpdateDTO;
import com.yelink.dfs.service.barcode.LabelTypeConfigService;
import com.yelink.dfs.service.barcode.LabelTypeTagRelateService;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.constant.DictConstant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeTypeEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeTagRelateEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@Slf4j
@Service
public class LabelTypeConfigServiceImpl extends ServiceImpl<LabelTypeConfigMapper, LabelTypeConfigEntity> implements LabelTypeConfigService {

    @Resource
    @Lazy
    private DictService dictService;
    @Resource
    private LabelTypeTagRelateService labelTypeTagRelateService;


    /**
     * 获取调用对外接口路径
     *
     * @param typeCode
     * @return
     */
    @Override
    public String getOutUrlByTypeCode(String typeCode) {
        LambdaQueryWrapper<LabelTypeConfigEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(LabelTypeConfigEntity::getTypeCode, typeCode).last("limit 1");
        LabelTypeConfigEntity labelTypeConfigEntity = this.getOne(lambdaQueryWrapper);
        return labelTypeConfigEntity == null ? null : labelTypeConfigEntity.getOpenUrl();
    }

    @Override
    public void updatePrintAppType(List<DictEntity> list) {
        dictService.updateBatchById(list);
    }

    @Override
    public List<RuleTypeDTO> getSingleItemType() {
        List<RuleTypeDTO> list = dictService.lambdaQuery().eq(DictEntity::getType, DictConstant.SINGLE_ITEM_PRINT)
                .list().stream().map(
                        typeEnum -> RuleTypeDTO.builder()
                                .code(String.valueOf(ProductFlowCodeTypeEnum.getCodeByType(typeEnum.getCode())))
                                .type(typeEnum.getCode())
                                .name(typeEnum.getName())
                                .build()).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<RuleTypeDTO> getBarCodeType() {
        List<RuleTypeDTO> list = dictService.lambdaQuery().eq(DictEntity::getType, DictConstant.BATCH_PRINT)
                .list().stream().map(
                        typeEnum -> RuleTypeDTO.builder()
                                .type(typeEnum.getCode())
                                .name(typeEnum.getName())
                                .build()).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<RuleTypeDTO> getOrderType() {
        List<RuleTypeDTO> list = dictService.lambdaQuery().eq(DictEntity::getType, DictConstant.ORDER_PRINT_TYPE)
                .list().stream().map(
                        typeEnum -> RuleTypeDTO.builder()
                                .type(typeEnum.getCode())
                                .name(typeEnum.getName())
                                .build()).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<RuleTypeDTO> getOtherType() {
        List<RuleTypeDTO> list = dictService.lambdaQuery().eq(DictEntity::getType, DictConstant.OTHER_PRINT_TYPE)
                .list().stream().map(
                        typeEnum -> RuleTypeDTO.builder()
                                .type(typeEnum.getCode())
                                .name(typeEnum.getName())
                                .build()).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<DictEntity> getPrintAppType() {
        return dictService.lambdaQuery().eq(DictEntity::getDes, DictConstant.BAR_CODE_PRINT_TYPE).list();
    }

    @Override
    public Page<LabelTypeConfigEntity> list(LabelTypeSelectDTO selectDTO) {
        Page<LabelTypeConfigEntity> page = selectDTO.buildPage();
        page = this.lambdaQuery()
                .like(StringUtils.isNotBlank(selectDTO.getTypeName()), LabelTypeConfigEntity::getTypeName, selectDTO.getTypeName())
                .page(page);
        // 将关联tag查询出来
        page.getRecords().forEach(o -> {
            List<LabelTypeTagRelateEntity> tagRelateEntities = labelTypeTagRelateService.lambdaQuery()
                    .eq(LabelTypeTagRelateEntity::getLabelTypeCode, o.getTypeCode()).list();
            if (!CollectionUtils.isEmpty(tagRelateEntities)) {
                o.setTagEntities(tagRelateEntities.stream().map(LabelTypeTagRelateEntity::getTag).collect(Collectors.toList()));
            }
        });
        return page;
    }

    @Override
    public void updateLabelType(LabelTypeUpdateDTO updateDTO) {
        this.lambdaUpdate().eq(LabelTypeConfigEntity::getTypeCode, updateDTO.getTypeCode())
                .set(LabelTypeConfigEntity::getTypeName, updateDTO.getTypeName())
                .set(LabelTypeConfigEntity::getOpenUrl, updateDTO.getOpenUrl())
                .update();
        labelTypeTagRelateService.lambdaUpdate().eq(LabelTypeTagRelateEntity::getLabelTypeCode, updateDTO.getTypeCode()).remove();
        List<String> tags = updateDTO.getTags();
        if (CollectionUtils.isEmpty(tags)) {
            return;
        }
        List<LabelTypeTagRelateEntity> tagRelateEntities = tags.stream().map(o ->
                LabelTypeTagRelateEntity.builder()
                        .labelTypeCode(updateDTO.getTypeCode())
                        .tag(o)
                        .build()
        ).collect(Collectors.toList());
        labelTypeTagRelateService.saveBatch(tagRelateEntities);
    }

    @Override
    public void addLabelType(LabelTypeInsertDTO insertDTO) {
        Long count = this.lambdaQuery().eq(LabelTypeConfigEntity::getTypeCode, insertDTO.getTypeCode()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.NUMBER_DUPLICATE);
        }
        this.save(LabelTypeConfigEntity.builder()
                .typeCode(insertDTO.getTypeCode())
                .typeName(insertDTO.getTypeName())
                .build());
        List<LabelTypeTagRelateEntity> tagRelateEntities = insertDTO.getTags().stream().map(o ->
                LabelTypeTagRelateEntity.builder()
                        .labelTypeCode(insertDTO.getTypeCode())
                        .tag(o)
                        .build()
        ).collect(Collectors.toList());
        labelTypeTagRelateService.saveBatch(tagRelateEntities);
    }

    @Override
    public LabelTypeConfigEntity detail(String typeCode) {
        LabelTypeConfigEntity entity = this.lambdaQuery().eq(LabelTypeConfigEntity::getTypeCode, typeCode).one();
        if (Objects.isNull(entity)) {
            return null;
        }
        List<String> tags = labelTypeTagRelateService.lambdaQuery().eq(LabelTypeTagRelateEntity::getLabelTypeCode, typeCode)
                .list().stream().map(LabelTypeTagRelateEntity::getTag).collect(Collectors.toList());
        entity.setTagEntities(tags);
        return entity;
    }

}
