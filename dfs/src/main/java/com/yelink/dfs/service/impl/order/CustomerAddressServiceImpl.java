package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.CustomerAddressEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.mapper.order.CustomerAddressMapper;
import com.yelink.dfs.service.order.CustomerAddressService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户关联地址(DfsCustomerAddress)表服务实现类
 *
 * @author makejava
 * @since 2024-01-04 10:32:19
 */
@Service
public class CustomerAddressServiceImpl extends ServiceImpl<CustomerAddressMapper, CustomerAddressEntity> implements CustomerAddressService {

    @Override
    public void saveRelateCustomerAddress(CustomerEntity entity) {
        //为null不更新
        if (entity.getCustomerAddressList() == null) {
            return;
        }
        this.removeRelateCustomerAddress(entity.getCustomerId());

        if (CollectionUtils.isNotEmpty(entity.getCustomerAddressList())) {
            List<CustomerAddressEntity> saves = new ArrayList<>();
            boolean hasDefault = false;
            // 第一轮：检查是否有地址被明确设置为默认
            for (CustomerAddressEntity customerAddress : entity.getCustomerAddressList()) {
                if (Boolean.TRUE.equals(customerAddress.getIsDefault())) {
                    hasDefault = true;
                    break;
                }
            }

            // 如果没有默认地址，将第一个地址设为默认
            if (!hasDefault) {
                entity.getCustomerAddressList().get(0).setIsDefault(true);
                hasDefault = true;
            }

            // 第二轮：处理地址保存，确保只有一个默认地址
            boolean defaultProcessed = false;
            for (CustomerAddressEntity customerAddress : entity.getCustomerAddressList()) {
                customerAddress.setCustomerId(entity.getCustomerId());
                customerAddress.setCustomerCode(entity.getCustomerCode());

                // 如果当前地址设置为默认地址
                if (Boolean.TRUE.equals(customerAddress.getIsDefault())) {
                    if (defaultProcessed) {
                        // 如果已经处理过默认地址了，将当前地址设为非默认
                        customerAddress.setIsDefault(false);
                    } else {
                        defaultProcessed = true;
                    }
                } else {
                    // 确保非默认地址字段值为false
                    customerAddress.setIsDefault(false);
                }
                saves.add(customerAddress);
            }
            this.saveBatch(saves);
        }
    }

    @Override
    public void removeRelateCustomerAddress(Integer customerId) {
        this.lambdaUpdate()
                .eq(CustomerAddressEntity::getCustomerId, customerId)
                .remove();
    }

    @Override
    public void setDefaultAddress(Integer customerId, Integer addressId) {
        // 先将该客户的所有地址设为非默认
        this.lambdaUpdate()
                .eq(CustomerAddressEntity::getCustomerId, customerId)
                .set(CustomerAddressEntity::getIsDefault, false)
                .update();

        // 再将指定地址设为默认
        this.lambdaUpdate()
                .eq(CustomerAddressEntity::getCustomerId, customerId)
                .eq(CustomerAddressEntity::getId, addressId)
                .set(CustomerAddressEntity::getIsDefault, true)
                .update();
    }
}

