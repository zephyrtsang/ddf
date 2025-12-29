package com.yelink.dfs.service.excel;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.dto.MaterialTypeAddDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.excel.excel.MaterialTypeImportDTO;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfscommon.constant.WhetherEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Component
public class MaterialTypeExcelImport extends AbstractExcelImport<MaterialTypeImportDTO> {

    @Resource
    private DictService dictService;
    @Resource
    private CraftService craftService;

    @Override
    protected String lockKey() {
        return "MATERIAL_TYPE_IMPORT_LOCK";
    }

    @Override
    protected String progressKey() {
        return "MATERIAL_TYPE_IMPORT_PROGRESS";
    }

    @Override
    protected ImportTypeEnum importType() {
        return ImportTypeEnum.MATERIAL_TYPE_IMPORT;
    }

    @Override
    protected void verifyFormat(List<MaterialTypeImportDTO> allRecord) {
        // 工艺模板
        List<String> allCraftCodes = allRecord.stream().filter(e -> StringUtils.isNotEmpty(e.getDefaultCraftTemplate()))
                .map(e -> Arrays.asList(e.getDefaultCraftTemplate().split(Constant.SEP)))
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toList());
        Map<String, CraftEntity> craftMap = craftService.getCodeMap(allCraftCodes);
        // 物料单位
        List<String> unitNames = allRecord.stream().map(MaterialTypeImportDTO::getUrl).collect(Collectors.toList());
        List<DictEntity> units = CollUtil.isEmpty(unitNames) ? Collections.emptyList() :
                dictService.lambdaQuery().eq(DictEntity::getType, Constant.UNIT).in(DictEntity::getName, unitNames).list();
        Set<String> unitNameSet = units.stream().map(DictEntity::getName).collect(Collectors.toSet());

        for (MaterialTypeImportDTO dto : allRecord) {
            StringBuilder msg = new StringBuilder();

            if (StringUtils.isEmpty(dto.getName())) {
                msg.append("物料类型名称不能为空；\n\t");
            }

            // 默认工艺模板
            String defaultCraftTemplate = dto.getDefaultCraftTemplate();
            if (StringUtils.isNotEmpty(defaultCraftTemplate)) {
                String value = Arrays.stream(defaultCraftTemplate.split(Constant.SEP))
                        .map(craftCode -> {
                            CraftEntity craft = craftMap.get(craftCode);
                            if (craft == null) {
                                msg.append("工艺模板编码:[").append(craftCode).append("]不存在；\n\t");
                            } else if (!Objects.equals(CraftStateEnum.RELEASED.getCode(), craft.getState())) {
                                msg.append("工艺模板编码:[").append(craftCode).append("]未生效；\n\t");
                            } else if (!Objects.equals(craft.getIsTemplate(), Boolean.TRUE)) {
                                msg.append("工艺编码：[").append(craftCode).append("]非模板；\n\t");
                            }
                            return craft;
                        })
                        .filter(Objects::nonNull)
                        .map(e -> e.getCraftId().toString())
                        .collect(Collectors.joining(Constant.SEP));
                dto.setValue(value);
            }
            // 是否启用默认工艺由  有无绑定工艺模板来判断
            dto.setEnable(StringUtils.isNotEmpty(defaultCraftTemplate));

            // 是否是工装品
            if (StringUtils.isEmpty(dto.getIsProcessAssemblyStr())) {
                msg.append("是否是工装品不能为空；\n\t");
            } else {
                Boolean whether = WhetherEnum.getCodeByName(dto.getIsProcessAssemblyStr());
                if (whether == null) {
                    msg.append("是否是工装品错误；\n\t");
                } else {
                    dto.setIsProcessAssembly(whether);
                }
            }

            // 默认单位
            if (!StringUtils.isEmpty(dto.getUrl()) && !unitNameSet.contains(dto.getUrl())) {
                msg.append("默认单位不存在；\n\t");
            }

            dto.setImportResult(msg.toString());
        }
    }

    @Override
    protected void save(MaterialTypeImportDTO record) {
        DictEntity materialType = BeanUtil.copyProperties(record, DictEntity.class);
        String username = userAuthenService.getUsername();
        materialType.setCreateBy(username);
        materialType.setCreateTime(new Date());
        MaterialTypeAddDTO build = MaterialTypeAddDTO.builder()
                .materialTypeConfigFieldEntityList(Collections.emptyList())
                .materialTypeConfigAttributeEntityList(Collections.emptyList())
                .dictEntity(materialType)
                .build();
        dictService.addMaterialType(build);
    }
}
