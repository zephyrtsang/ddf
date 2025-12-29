package com.yelink.dfs.service.impl.common.config;

import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.swagger.service.SwaggerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhenghengqiu
 * @Date 2025/6/17 16:05
 */
@Slf4j
@Service
public class SwaggerServiceImpl extends SwaggerService {

    /**
     * 获取响应码map
     * @return
     */
    @Override
    public Map<String, String> getRespMap() {
        Map<String, String> respMap = new HashMap<>();
        RespCodeEnum[] values = RespCodeEnum.values();
        for (RespCodeEnum stateEnum : values) {
            respMap.put(stateEnum.getMsgCode(), stateEnum.getMsgDes());
        }
        return respMap;
    }

}
