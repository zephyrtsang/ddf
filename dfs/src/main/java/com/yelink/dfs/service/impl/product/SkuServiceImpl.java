package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.product.SkuMapper;
import com.yelink.dfs.open.v1.material.dto.SkuDetailDTO;
import com.yelink.dfs.service.product.SkuService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
@Service
@AllArgsConstructor
public class SkuServiceImpl extends ServiceImpl<SkuMapper, SkuEntity> implements SkuService {

    @Override
    public List<SkuEntity> getSkusByIds(Set<Integer> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            skuIds = new HashSet<>();
        }
        skuIds.add(Constants.SKU_ID_DEFAULT_VAL);
        return this.lambdaQuery()
                .in(SkuEntity::getSkuId, skuIds)
                .list();
    }

    @Override
    public List<SkuEntity> getSkuList(SkuDetailDTO dto) {
        return this.lambdaQuery()
                .in(!CollectionUtils.isEmpty(dto.getSkuIds()), SkuEntity::getSkuId, dto.getSkuIds())
                .eq(dto.getSkuId() != null, SkuEntity::getSkuId, dto.getSkuId())
                .eq(StringUtils.isNotBlank(dto.getCode()), SkuEntity::getSkuCode, dto.getCode())
                .eq(StringUtils.isNotBlank(dto.getName()), SkuEntity::getSkuName, dto.getName())
                .in(!CollectionUtils.isEmpty(dto.getNames()), SkuEntity::getSkuName, dto.getNames())
                .list();
    }

    @Override
    public Map<Integer, SkuEntity> getIdMap(Collection<Integer> ids) {
        List<SkuEntity> skus = CollectionUtils.isEmpty(ids) ? Collections.emptyList() : this.listByIds(ids);
        return skus.stream().collect(Collectors.toMap(SkuEntity::getSkuId, Function.identity()));
    }

    @Override
    public Integer getSkuIdByName(String skuName) {
        if (StringUtils.isBlank(skuName)) {
            return null;
        }
        SkuEntity skuEntity = this.lambdaQuery()
                .eq(SkuEntity::getSkuName, skuName)
                .one();
        return skuEntity != null ? skuEntity.getSkuId() : null;
    }
}
