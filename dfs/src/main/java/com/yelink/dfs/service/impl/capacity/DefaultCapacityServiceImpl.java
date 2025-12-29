package com.yelink.dfs.service.impl.capacity;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.capacity.DefaultCapacityEntity;
import com.yelink.dfs.mapper.capacity.DefaultCapacityMapper;
import com.yelink.dfs.service.capacity.DefaultCapacityService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Service
@AllArgsConstructor
public class DefaultCapacityServiceImpl extends ServiceImpl<DefaultCapacityMapper, DefaultCapacityEntity> implements DefaultCapacityService {
}
