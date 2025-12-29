package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(value = "dfs", path = "/api")
public interface CommonConfigInterface {

    /**
     * 业务配置-获取仓储权限配置
     */
    @RequestMapping(value = "/inner/common/config/getJurisdictionConfig")
    ResponseData getJurisdictionConfig(@RequestBody FullPathCodeDTO dto);

    /**
     * 业务配置-获取配置
     */
    @RequestMapping(value = "/inner/common/config/value/map")
    ResponseData getValueMap(@RequestBody FullPathCodeDTO dto);
}
