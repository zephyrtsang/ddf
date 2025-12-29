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
 * 表单配置表
 *
 * @author zhenghengqiu
 * @Date 2023-04-17 15:59
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_form_field_rule_config")
public class FormFieldRuleConfigEntity extends Model<FormFieldRuleConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 所属小程序/web页面路由
     */
    @Schema(description = "所属小程序/web页面路由")
    @TableField(value = "route")
    private String route;

    /**
     * 配置的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置的全路径编码，父级编码.子级编码")
    @TableField(value = "full_path_code")
    private String fullPathCode;

    /**
     * 字段命名全路径编号
     */
    @Schema(description = "字段命名全路径编号")
    @TableField(value = "field_name_full_path_code")
    private String fieldNameFullPathCode;

    /**
     * 字段编码
     */
    @Schema(description = "字段编码")
    @TableField(value = "field_code")
    private String fieldCode;

    /**
     * 自定义名称
     */
    @Schema(description = "自定义名称")
    @TableField(exist = false)
    private String fieldCustomName;

    /**
     * 全局默认设置的显示字段
     */
    @Schema(description = "全局默认设置的显示字段")
    @TableField(exist = false)
    private String fieldDefaultName;

    /**
     * 是否显示字段
     */
    @Schema(description = "是否显示字段")
    @TableField(value = "is_show")
    private Boolean isShow;
    /**
     * 是否必填
     */
    @Schema(description = "是否必填")
    @TableField(value = "is_need")
    private Boolean isNeed;

    /**
     * 是否允许编辑
     */
    @Schema(description = "是否允许编辑")
    @TableField(value = "is_edit")
    private Boolean isEdit;

    /**
     * 是否支持扫码
     */
    @Schema(description = "是否支持扫码")
    @TableField(value = "is_scan")
    private Boolean isScan;

    /**
     * 输入框类型，单选，多选，输入框
     * select，select-multiple，input
     */
    @Schema(description = "输入方式")
    @TableField(value = "input_type")
    private String inputType;

    /**
     * 可选值来源类型，接口、枚举、公式
     * 对应为api、table、formula
     */
    @Schema(description = "取值选项")
    @TableField(value = "option_values_type")
    private String optionValuesType;

    /**
     * 关联API编码
     */
    @Schema(description = "关联API编码")
    @TableField(value = "related_api_code")
    private String relatedApiCode;

    @Schema(description = "关联API对象")
    @TableField(exist = false)
    private ApiTransformEntity relatedApiEntity;

    @Schema(description = "子项类型")
    @TableField(value = "sub_type")
    private String subType;

    /**
     * 可选值请求接口（仅迁移数据使用，删除会导致flyway执行报错）
     */
    @Schema(description = "可选值请求接口")
    @Deprecated
    @TableField(value = "url")
    private String url;

    /**
     * 全选值
     */
    @Schema(description = "全选值")
    @TableField(value = "all_option")
    private String allOption;

    /**
     * 可选值选项，option_values_type为api时，可进一步过滤接口值，为table时，就是具体的可选值选项，json格式
     */
    @Schema(description = "可选值选项，option_values_type为api时，可进一步过滤接口值，为table时，就是具体的可选值选项，json格式")
    @TableField(value = "option_values")
    private String optionValues;

    /**
     * 默认值
     */
    @Schema(description = "默认值")
    @TableField(value = "default_value")
    private String defaultValue;
    /**
     * 正则校验规则
     */
    @Schema(description = "正则校验规则")
    @TableField(value = "rules")
    private String rules;

    /**
     * 显示是否置灰
     */
    @Schema(description = "显示是否置灰")
    @TableField(value = "show_gray")
    private Boolean showGray;
    /**
     * 必填是否置灰
     */
    @Schema(description = "必填是否置灰")
    @TableField(value = "need_gray")
    private Boolean needGray;
    /**
     * 编辑是否置灰
     */
    @Schema(description = "编辑是否置灰")
    @TableField(value = "edit_gray")
    private Boolean editGray;
    /**
     * 输入方式是否置灰
     */
    @Schema(description = "输入方式是否置灰")
    @TableField(value = "input_gray")
    private Boolean inputGray;
    /**
     * 可选值是否置灰
     */
    @Schema(description = "可选值是否置灰")
    @TableField(value = "value_gray")
    private Boolean valueGray;
    /**
     * 默认值是否置灰
     */
    @Schema(description = "默认值是否置灰")
    @TableField(value = "default_value_gray")
    private Boolean defaultValueGray;
    /**
     * 正则数据校验是否置灰
     */
    @Schema(description = "正则数据校验是否置灰")
    @TableField(value = "rules_gray")
    private Boolean rulesGray;
    /**
     * 扫码是否置灰
     */
    @Schema(description = "扫码是否置灰")
    @TableField(value = "scan_gray")
    private Boolean scanGray;

    /**
     * 字段说明
     */
    @Schema(description = "字段说明")
    @TableField(value = "remark")
    private String remark;

    /**
     * 取值公式
     */
    @Schema(description = "取值公式")
    @TableField(value = "formula")
    private String formula;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 是否进行了全局配置
     */
    @Schema(description = "是否进行了全局配置")
    @TableField(value = "is_overall")
    private Boolean isOverall;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField(value = "module_code")
    private String moduleCode;

    /**
     * 是否是动态添加
     */
    @Schema(description = "是否是动态添加")
    @TableField(value = "is_dynamic_add")
    private Boolean isDynamicAdd;

    /**
     * 父模块编码
     */
    @Schema(description = "父模块编码")
    @TableField(exist = false)
    private String parentModuleCode;

}
