package com.yelink.dfs.entity.common;

import com.yelink.dfscommon.constant.ApiTransFormStateEnum;
import com.yelink.dfscommon.constant.HttpMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Optional;


/**
 * api转换
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ApiTransFormVO {

    /**
     * 主键
     */
    private Integer id;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    private ApiTransFormStateEnum state;

    public String getStateName() {
        return Optional.ofNullable(state).map(ApiTransFormStateEnum::getName).orElse(null);
    }

    /**
     * url
     */
    private String url;

    /**
     * 请求方式
     */
    private HttpMethod requestMethod;

    /**
     * 请求头
     */
    private String requestHeader;

    /**
     * 备注
     */
    private String remark;

    /**
     * 开启脚本_转换脚本： 入参-param
     */
    private Boolean reqParamScriptEnable;

    /**
     * 开启脚本_转换脚本： 入参-body
     */
    private Boolean reqBodyScriptEnable;

    /**
     * 开启脚本_转换脚本： 出参-body
     */
    private Boolean resBodyScriptEnable;


    /**
     * 转换脚本： 入参-param
     */
    private String reqParamScript;

    /**
     * 转换脚本： 入参-body
     */
    private String reqBodyScript;

    /**
     * 转换脚本： 出参
     */
    private String resBodyScript;




}
