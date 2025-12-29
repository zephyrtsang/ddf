package com.yelink.dfs.mapper.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.order.CustomerAddressEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户关联地址(DfsCustomerAddress)表数据库访问层
 *
 * @author makejava
 * @since 2024-01-04 10:32:19
 */
@Mapper
public interface CustomerAddressMapper extends BaseMapper<CustomerAddressEntity> {

}

