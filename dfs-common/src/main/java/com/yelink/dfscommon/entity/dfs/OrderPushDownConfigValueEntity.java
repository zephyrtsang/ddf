package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 单据下推配置值表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_order_push_down_config_value")
public class OrderPushDownConfigValueEntity extends Model<OrderPushDownConfigValueEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 配置项id
     */
    @Schema(description = "配置项id")
    @TableField(value = "item_id")
    private Integer itemId;

    /**
     * 配置值编码
     */
    @Schema(description = "配置值编码")
    @TableField(value = "value_code")
    private String valueCode;

    /**
     * 配置值名称
     */
    @Schema(description = "配置值名称")
    @TableField(value = "value_name")
    private String valueName;

    /**
     * 配置值的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置值的全路径编码，父级编码.子级编码")
    @TableField(value = "value_full_path_code")
    private String valueFullPathCode;

    /**
     * 配置的全路径编码
     */
    @Schema(description = "配置的全路径编码")
    @TableField(value = "config_full_path_code")
    private String configFullPathCode;

    /**
     * 输入框类型，单选，多选，输入框，文本框，json，文本
     * select，select-multiple，input，textarea，json，span
     */
    @Schema(description = "输入框类型，单选，多选，输入框，文本框，json，文本 select，select-multiple，input，textarea，json，span")
    @TableField(value = "input_type")
    private String inputType;

    /**
     * 可选值来源类型，api接口、table表字段option_values、input手输、pageApi分页接口
     */
    @Schema(description = "可选值来源类型，api接口、table表字段option_values、input手输、pageApi分页接口")
    @TableField(value = "option_values_type")
    private String optionValuesType;

    /**
     * 可选值请求接口
     */
    @Schema(description = "可选值请求接口")
    @TableField(value = "url")
    private String url;

    /**
     * 接口请求方式，get，post
     */
    @Schema(description = "接口请求方式，get，post")
    @TableField(value = "method")
    private String method;

    /**
     * 接口请求参数，json格式
     */
    @Schema(description = "接口请求参数，json格式")
    @TableField(value = "params")
    private String params;

    /**
     * 接口响应参数取值定义，可选值唯一辨识,名称，如：code,name
     */
    @Schema(description = "接口响应参数取值定义，可选值唯一辨识,名称，如：code,name")
    @TableField(value = "resp_param_field")
    private String respParamField;

    /**
     * 可选值选项，option_values_type为api时，可进一步过滤接口值，为table时，就是具体的可选值选项，json格式
     */
    @Schema(description = "可选值选项，option_values_type为api时，可进一步过滤接口值，为table时，就是具体的可选值选项，json格式")
    @TableField(value = "option_values")
    private String optionValues;

    /**
     * 实际值，json格式
     */
    @Schema(description = "实际值，json格式")
    @TableField(value = "value")
    private String value;

    /**
     * 正则校验规则
     */
    @Schema(description = "正则校验规则")
    @TableField(value = "rules")
    private String rules;

    /**
     * `组类型`，用于细分配置项的分类，目前有源单据配置、目标单据配置、系统配置
     */
    @Schema(description = "`组类型`，用于细分配置项的分类，目前有源单据配置、目标单据配置、系统配置")
    @TableField(value = "group_type")
    private String groupType;
}
