package com.yelink.dfs.inner;

import com.yelink.dfs.entity.common.config.dto.JurisdictionConfigDTO;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfscommon.api.dfs.CommonConfigInterface;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@AllArgsConstructor
@RestController
public class InnerCommonConfigController implements CommonConfigInterface {

    private BusinessConfigService businessConfigService;

    @Override
    public ResponseData getJurisdictionConfig(FullPathCodeDTO dto) {
        return ResponseData.success(businessConfigService.getValueDto(dto, JurisdictionConfigDTO.class));
    }

    @Override
    public ResponseData getValueMap(FullPathCodeDTO dto) {
        return ResponseData.success(businessConfigService.getValueMap(dto));
    }
}
