package com.yelink.dfs.service.impl.common.config;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.mapper.common.config.FieldMappingMapper;
import com.yelink.dfs.service.common.config.FieldMappingService;
import com.yelink.dfscommon.dto.common.config.FieldMappingSelectDTO;
import com.yelink.dfscommon.entity.dfs.FieldMappingEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhenghengqiu
 * @since 2023-04-19 10:48:30
 */
@AllArgsConstructor
@Slf4j
@Service
public class FieldMappingServiceImpl extends ServiceImpl<FieldMappingMapper, FieldMappingEntity> implements FieldMappingService {

    @Override
    public List<FieldMappingEntity> getFieldMappingList(FieldMappingSelectDTO selectDTO) {
        return this.lambdaQuery()
                .eq(StringUtils.isNotBlank(selectDTO.getUpstreamOrderType()), FieldMappingEntity::getUpstreamOrderType, selectDTO.getUpstreamOrderType())
                .eq(StringUtils.isNotBlank(selectDTO.getDownstreamOrderType()), FieldMappingEntity::getDownstreamOrderType, selectDTO.getDownstreamOrderType())
                .list();
    }
}

