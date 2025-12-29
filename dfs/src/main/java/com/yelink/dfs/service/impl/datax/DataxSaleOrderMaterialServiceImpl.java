package com.yelink.dfs.service.impl.datax;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.DsName;
import com.yelink.dfs.entity.datax.DataxSaleOrderMaterialEntity;
import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.mapper.datax.DataxSaleOrderMaterialMapper;
import com.yelink.dfs.service.datax.DataxSaleOrderMaterialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @author idea
 */
@Service
@DS(DsName.METRICS)
public class DataxSaleOrderMaterialServiceImpl extends ServiceImpl<DataxSaleOrderMaterialMapper, DataxSaleOrderMaterialEntity> implements DataxSaleOrderMaterialService {


    @Override
    public Double saleOrderCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleOrderCount(dto);
    }

    @Override
    public Double saleOrderShouldDeliveredCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleOrderShouldDeliveredCount(dto);
    }

    @Override
    public Double saleOrderDeliveredCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleOrderDeliveredCount(dto);
    }

    @Override
    public Double saleOrderDeliveredTimelyCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleOrderDeliveredTimelyCount(dto);
    }

    @Override
    public Double saleOrderDeliveredDelayCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleOrderDeliveredDelayCount(dto);
    }

    @Override
    public Double saleOrderNoDeliveredDelayCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleOrderNoDeliveredDelayCount(dto);
    }

    @Override
    public Double saleMaterialCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleMaterialCount(dto);
    }

    @Override
    public Double saleMaterialShouldDeliveredCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleMaterialShouldDeliveredCount(dto);
    }

    @Override
    public Double saleMaterialDeliveredCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleMaterialDeliveredCount(dto);
    }

    @Override
    public Double saleMaterialDeliveredTimelyCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleMaterialDeliveredTimelyCount(dto);
    }

    @Override
    public Double saleMaterialNoDeliveredCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleMaterialNoDeliveredCount(dto);
    }

    @Override
    public Double saleMaterialNoDeliveredDelayCount(SaleOrderQueryDTO dto) {
        return baseMapper.saleMaterialNoDeliveredDelayCount(dto);
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<DataxSaleOrderMaterialEntity> listByIds(Collection<? extends Serializable> idList) {
        return this.baseMapper.selectBatchIds(idList);
    }
}
