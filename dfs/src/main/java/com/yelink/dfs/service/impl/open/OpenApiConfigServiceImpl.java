package com.yelink.dfs.service.impl.open;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.mapper.open.OpenApiConfigMapper;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Slf4j
@Service
public class OpenApiConfigServiceImpl extends ServiceImpl<OpenApiConfigMapper, ExtApiConfig> implements OpenApiConfigService {


    @Override
    public <T> T callOpenUrlToGetObject(OpenApiDTO openApiDTO, Class<T> cls) {
        JSONObject res = callOpenUrl(openApiDTO);
        // 如果为空说明服务不可用
        if (res == null) {
            throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
        }
        return ExtApiUtil.generateObjectResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<T>>() {
        }), cls);
    }

    @Override
    public <T> List<T> callOpenUrlToGetArray(OpenApiDTO openApiDTO, Class<T> cls) {
        JSONObject res = callOpenUrl(openApiDTO);
        // 如果为空说明服务不可用
        if (res == null) {
            throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
        }
        return ExtApiUtil.generateArrayResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<T>>() {
        }), cls);
    }

    @Override
    public Map callOpenUrlToGetMap(OpenApiDTO openApiDTO) {
        JSONObject res = callOpenUrl(openApiDTO);
        // 如果为空说明服务不可用
        if (res == null) {
            throw new ResponseException(RespCodeEnum.SERVICE_NOT_USE);
        }
        return ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new TypeReference<Result<Map>>() {
        }));
    }

    @Override
    public JSONObject callOpenUrl(OpenApiDTO openApiDTO) {
        // 获取对应接口
        ExtRequestReq req = getRequestReq(openApiDTO);
        return ExtApiUtil.call(req);
    }

    @Override
    public ExtRequestReq getRequestReq(OpenApiDTO openApiDTO) {
        ExtApiConfig extApiConfig = this.lambdaQuery()
                .eq(StringUtils.isNotBlank(openApiDTO.getService()), ExtApiConfig::getService, openApiDTO.getService())
                .eq(ExtApiConfig::getModel, openApiDTO.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, openApiDTO.getInterfaceCode())
                .last("limit 1")
                .one();
        if (extApiConfig == null || StringUtils.isBlank(extApiConfig.getPath())) {
            throw new ResponseException(RespCodeEnum.API_NOT_FOUND.fmtDes("请确认是否存在接口"));
        }
        extApiConfig.setPath(String.format(extApiConfig.getPath(), openApiDTO.getSendReqUrlParam()));
        extApiConfig.setMediaType(openApiDTO.getMediaType());
        return ExtRequestReq.builder().param(openApiDTO.getSendReqParam()).extApiConfig(extApiConfig).token(openApiDTO.getToken()).body(openApiDTO.getSendReqObject()).build();
    }

}
