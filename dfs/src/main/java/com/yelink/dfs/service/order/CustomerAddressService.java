package com.yelink.dfs.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.order.CustomerAddressEntity;
import com.yelink.dfs.entity.order.CustomerEntity;

/**
 * 客户关联地址(DfsCustomerAddress)表服务接口
 *
 * @author makejava
 * @since 2024-01-04 10:32:19
 */
public interface CustomerAddressService extends IService<CustomerAddressEntity> {

    /**
     * 保存客户关联的地址
     *
     * @param entity
     */
    void saveRelateCustomerAddress(CustomerEntity entity);

    /**
     * 删除
     *
     * @param customerId 客户id
     */
    void removeRelateCustomerAddress(Integer customerId);

    /**
     * 设置默认地址
     *
     * @param customerId 客户id
     * @param addressId 地址id
     */
    void setDefaultAddress(Integer customerId, Integer addressId);
}

