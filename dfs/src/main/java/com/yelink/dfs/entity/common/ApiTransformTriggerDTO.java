package com.yelink.dfs.entity.common;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;


/**
 * api转换 触发器
 * @author shiqidi
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiTransformTriggerDTO {

    @NotNull
    private Integer id;

    /**
     * 额外的请求头
     */
    private Map<String, String> extraReqHeader;

    /**
     * 请求参数，用于拼接
     */
    private Map<String, Object> replaceReqParam;

    /**
     * 自定义请求体
     */
    private Object replaceReqBody;


}
