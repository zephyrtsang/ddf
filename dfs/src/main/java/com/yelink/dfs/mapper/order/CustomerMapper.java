package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.CounterpartEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.open.v1.production.dto.CustomerAddressDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerSelectDTO;

import java.util.List;

/**
 * CustomerMapper
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
public interface CustomerMapper extends BaseMapper<CustomerEntity> {

    /**
     * 按照类型删除对接人表
     * @param type
     */
    void deleteCounterpartByType(String type);
    /**
     * 按照类型获取对接人表
     * @param type
     */
    List<CounterpartEntity> getCounterparts(String type);

    /**
     * 新增对接人数据
     *
     * @param counterpartEntity
     */
    void insertCounterparts(CounterpartEntity counterpartEntity);

    /**
     * 客户按地址维度查询
     *
     * @param selectDTO
     * @param page
     * @return
     */
    Page<CustomerAddressDTO> pageCustomerAddress(CustomerSelectDTO selectDTO, Page<Object> page);

    Page<CustomerEntity> getList(String sql, Page<Object> page);
}
