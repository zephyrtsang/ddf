package com.yelink.dfs.service.impl.product;

import com.yelink.dfs.entity.common.config.dto.MaterialQueryConfigDTO;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfscommon.cache.RedisCache;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * Service
 * @author shiqidi
 */
@Slf4j
@Service
public class MaterialExtendService {
    @Resource
    private BusinessConfigService businessConfigService;

    @RedisCache
    public MaterialQueryConfigDTO queryConf() {
        FullPathCodeDTO dto = FullPathCodeDTO.builder().fullPathCode(ConfigConstant.MATERIAL_QUERY_CONF).build();
        return businessConfigService.getValueDto(dto, MaterialQueryConfigDTO.class);
    }

}
