package com.yelink.dfs.entity.common;

import cn.hutool.core.util.StrUtil;
import com.yelink.dfscommon.constant.HttpMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.Optional;


/**
 * api转换 新增
 * @author shiqidi
 */
@Data
@ToString
public class ApiTransFormAddDTO {

    /**
     * 编码
     */
    @NotNull
    private String code;

    /**
     * 名称
     */
    @NotNull
    private String name;

    /**
     * url
     */
    @NotNull
    private String url;

    /**
     * 请求方式
     */
    @NotNull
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

    // enable的默认为false

    public Boolean getReqParamScriptEnable() {
        return Optional.ofNullable(reqParamScriptEnable).orElse(false);
    }

    public Boolean getReqBodyScriptEnable() {
        return Optional.ofNullable(reqBodyScriptEnable).orElse(false);
    }

    public Boolean getResBodyScriptEnable() {
        return Optional.ofNullable(resBodyScriptEnable).orElse(false);
    }


    // 统一脚本的空场景

    public String getReqParamScript() {
        return StrUtil.isBlank(reqParamScript)? null: reqParamScript;
    }

    public String getReqBodyScript() {
        return StrUtil.isBlank(reqBodyScript)? null: reqBodyScript;
    }

    public String getResBodyScript() {
        return StrUtil.isBlank(resBodyScript)? null: resBodyScript;
    }
}
