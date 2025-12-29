package com.yelink.dfs.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v1.material.dto.SkuDetailDTO;
import com.yelink.dfscommon.entity.dfs.SkuEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * @author shenzm
 * @Date 2022-09-21 10:40
 */
public interface SkuService extends IService<SkuEntity> {
    /**
     * 通过skuId集合查询sku列表
     *
     * @param skuIds
     * @return
     */
    List<SkuEntity> getSkusByIds(Set<Integer> skuIds);

    /**
     * 查询sku列表
     *
     * @param dto
     * @return
     */
    List<SkuEntity> getSkuList(SkuDetailDTO dto);

    Map<Integer, SkuEntity> getIdMap(Collection<Integer> ids);

    /**
     * 通过skuName查询skuId
     *
     * @param skuName SKU名称
     * @return skuId，如果未找到返回null
     */
    Integer getSkuIdByName(String skuName);
}
