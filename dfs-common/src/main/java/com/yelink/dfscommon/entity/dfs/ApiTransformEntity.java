package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.constant.ApiTransFormStateEnum;
import com.yelink.dfscommon.constant.HttpMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 指标组api
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_api_transform")
public class ApiTransformEntity extends Model<ApiTransformEntity> {


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 唯一编码
     */
    @TableField(value = "code")
    private String code;

    /**
     * 名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 状态
     */
    @TableField(value = "state")
    private ApiTransFormStateEnum state;

    /**
     * url
     */
    @TableField(value = "url")
    private String url;

    /**
     * 请求方式
     */
    @TableField(value = "request_method")
    private HttpMethod requestMethod;

    /**
     * 请求头
     */
    @TableField(value = "request_header")
    private String requestHeader;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 开启脚本_转换脚本： 入参-param
     */
    @TableField(value = "req_param_script_enable")
    private Boolean reqParamScriptEnable;

    /**
     * 开启脚本_转换脚本： 入参-body
     */
    @TableField(value = "req_body_script_enable")
    private Boolean reqBodyScriptEnable;

    /**
     * 开启脚本_转换脚本： 出参-body
     */
    @TableField(value = "res_body_script_enable")
    private Boolean resBodyScriptEnable;


    /**
     * 转换脚本： 入参-param
     */
    @TableField(value = "req_param_script")
    private String reqParamScript;

    /**
     * 转换脚本： 入参-body
     */
    @TableField(value = "req_body_script")
    private String reqBodyScript;

    /**
     * 转换脚本： 出参-body
     */
    @TableField(value = "res_body_script")
    private String resBodyScript;

}
