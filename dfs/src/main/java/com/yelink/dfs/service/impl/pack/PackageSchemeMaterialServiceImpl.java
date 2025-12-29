package com.yelink.dfs.service.impl.pack;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.product.MaterialSortEnum;
import com.yelink.dfs.entity.pack.PackageSchemeMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.pack.PackageSchemeMaterialMapper;
import com.yelink.dfs.mapper.product.MaterialMapper;
import com.yelink.dfs.service.pack.PackageSchemeMaterialService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class PackageSchemeMaterialServiceImpl extends ServiceImpl<PackageSchemeMaterialMapper, PackageSchemeMaterialEntity> implements PackageSchemeMaterialService {

    @Resource
    private MaterialMapper materialMapper;

    @Override
    public List<PackageSchemeMaterialEntity> getMaterials(List<String> schemeCodes) {
        List<PackageSchemeMaterialEntity> list = this.lambdaQuery().in(CollectionUtils.isNotEmpty(schemeCodes), PackageSchemeMaterialEntity::getSchemeCode, schemeCodes).list();
        showName(list);
        return list;
    }

    private void showName(List<PackageSchemeMaterialEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<String> materialCodes = list.stream().map(PackageSchemeMaterialEntity::getMaterialCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        QueryWrapper<MaterialEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().in(MaterialEntity::getCode, materialCodes);
        Map<String, MaterialEntity> materialEntityMap = materialMapper.selectList(wrapper)
                .stream().collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        for (PackageSchemeMaterialEntity entity : list) {
            MaterialEntity materialFields = materialEntityMap.get(entity.getMaterialCode());
            if (materialFields != null) {
                materialFields.setSortName(MaterialSortEnum.getNameByCode(materialFields.getSort()));
                entity.setMaterialFields(materialEntityMap.get(entity.getMaterialCode()));
            }
        }
    }
}
