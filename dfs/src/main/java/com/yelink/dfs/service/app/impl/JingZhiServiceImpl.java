package com.yelink.dfs.service.app.impl;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.entity.terminal.AppsEntity;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.service.app.JingZhiService;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.OpenApiEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author idea
 */
@Slf4j
@Service
public class JingZhiServiceImpl implements JingZhiService {
    @Resource
    private OpenApiConfigService openApiConfigService;

    @Override
    public String getAppid(String applicationId) {

        // 获取精致小程序的appId
        OpenApiDTO openApiDTO = OpenApiDTO.builder()
                .modelCode(OpenApiEnum.GET_JZ_APP_DETAIL.getModelCode())
                .interfaceCode(OpenApiEnum.GET_JZ_APP_DETAIL.getInterfaceCode())
                .build();
        JSONObject res = openApiConfigService.callOpenUrl(openApiDTO);
        // 如果为空说明服务不可用
        ResponseData appDetail = JacksonUtil.convertObject(res, ResponseData.class);
        if (appDetail == null) {
            log.error(RespCodeEnum.SERVICE_NOT_USE.getMsgDes());
            return null;
        }
        if (ResponseData.JZ_SUCCESS_CODE.equals(appDetail.getCode())) {
            if (appDetail.getData() != null) {
                // 处理响应数据，拿到某厂的小程序列表
                Map<String, Object> resData = JacksonUtil.getResponseObject(appDetail, new TypeReference<Map<String, Object>>() {});
                List<AppsEntity> appsEntities = JacksonUtil.convertObject(resData.get(Constant.APPS), new TypeReference<List<AppsEntity>>() {});
                for (AppsEntity app : appsEntities) {
                    String curApplicationId = app.getReleases().get(0).getApplicationId();
                    if (Objects.equals(applicationId, curApplicationId)) {
                        return app.getAppId();
                    }
                }
            } else {
                log.info("GET_JZ_APP_DETAIL获取小程序列表为空");
            }
        } else {
            log.error("GET_JZ_APP_DETAIL获取小程序列表失败，精制错误码: {}", appDetail.getCode());
        }
        return null;
    }
}
