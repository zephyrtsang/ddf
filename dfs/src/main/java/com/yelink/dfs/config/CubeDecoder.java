package com.yelink.dfs.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yelink.dfs.manager.cube.CubeDTO;
import feign.FeignException;
import feign.Response;
import feign.Util;
import feign.codec.DecodeException;
import feign.codec.Decoder;
import lombok.AllArgsConstructor;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * @author huangxiaochneg
 * @description: feign配置
 * @time 2021/7/8 21:22
 */
@AllArgsConstructor
public class CubeDecoder implements Decoder {
    private final ObjectMapper objectMapper;

    @Override
    public Object decode(Response response, Type type) throws IOException, DecodeException, FeignException {
        if (response.body() == null) {
            throw new DecodeException(response.status(), "没有返回有效的数据", response.request());
        }
        String bodyStr = Util.toString(response.body().asReader(Util.UTF_8));
        //对结果进行转换
        CubeDTO cubeDTO = objectMapper.readValue(bodyStr, CubeDTO.class);
        return cubeDTO;
    }
}
