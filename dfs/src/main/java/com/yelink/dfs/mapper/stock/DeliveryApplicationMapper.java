package com.yelink.dfs.mapper.stock;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.open.v2.order.dto.DeliveryApplicationMaterialVO;

/**
 * DeliveryApplicationMapper
 *
 * @author zengzhengfu
 * @Date 2021-05-10 10:31
 */
public interface DeliveryApplicationMapper extends BaseMapper<DeliveryApplicationEntity> {

    Page<DeliveryApplicationEntity> getList(String sql, Page<Object> page);

    Page<DeliveryApplicationMaterialVO> materialsList(String sql, Page<Object> page);

}
