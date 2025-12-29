package com.yelink.dfs.service.open;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDTO;

import java.util.List;
import java.util.Map;

/**
 * @author zhuangwq
 * @description: 对外接口配置
 * @time 2023/3/3 10:35
 */
public interface OpenApiConfigService extends IService<ExtApiConfig> {

    /**
     * 调用第三方接口，返回object对象
     *
     * @param openApiDTO 需要发送的对象
     * @param cls 需要返回的对象
     * @return
     */
    <T> T callOpenUrlToGetObject(OpenApiDTO openApiDTO, Class<T> cls);

    /**
     * 调用第三方接口，返回数组对象
     *
     * @param openApiDTO 需要发送的对象
     * @param cls 需要返回的对象
     * @return
     */
    <T> List<T> callOpenUrlToGetArray(OpenApiDTO openApiDTO, Class<T> cls);

    /**
     * 调用第三方接口，返回map对象
     *
     * @param openApiDTO 需要发送的对象
     * @return
     */
    Map callOpenUrlToGetMap(OpenApiDTO openApiDTO);

    /**
     * 调用第三方接口
     *
     * @param openApiDTO 需要发送的对象
     * @return
     */
    JSONObject callOpenUrl(OpenApiDTO openApiDTO);

    ExtRequestReq getRequestReq(OpenApiDTO openApiDTO);

}
