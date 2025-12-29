package com.yelink.dfs.open.v1.common.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.FormParentModuleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
public class FormFieldUpdateDTO {

    @Schema(description = "所属小程序/菜单路由", requiredMode = Schema.RequiredMode.REQUIRED)
    private String route;

    @Schema(description = "该字段所在的菜单路径编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fullPathCode;

    @Schema(description = "字段编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fieldCode;

    @Schema(description = "字段名称")
    private String fieldName;

    @Schema(description = "模块编码")
    private String moduleCode;

    @Schema(description = "父模块编码,默认为base,可以为base或者extend,对应基础字段或者扩展字段")
    private String parentModuleCode;

    public String getModuleCode() {
        if (StringUtils.isBlank(moduleCode)) {
            return Constants.BASE_FIELD;
        }
        return moduleCode;
    }

    public String getParentModuleCode() {
        if (StringUtils.isBlank(parentModuleCode)) {
            return FormParentModuleEnum.BASE.getCode();
        }
        return parentModuleCode;
    }

    @Schema(description = "字段规则")
    private FromFieldRuleDTO fieldRule;

    @Data
    @ToString
    @AllArgsConstructor
    public static class FromFieldRuleDTO {

        @Schema(description = "字段规则id")
        private Integer id;

//        @Schema(description = "字段命名全路径编号,除了状态机的路径，该字段为父路径编码，其他情况下和fullPathCode的值一致", requiredMode = Schema.RequiredMode.REQUIRED)
//        private String fieldNameFullPathCode;

        @Schema(description = "是否显示字段,不填默认为是")
        private Boolean isShow;

        @Schema(description = "是否必填,不填默认为是")
        private Boolean isNeed;

        @Schema(description = "是否允许编辑,不填默认为是")
        private Boolean isEdit;

        @Schema(description = "是否支持扫码,不填默认为是")
        private Boolean isScan;

        @Schema(description = "输入框类型，单选，多选，输入框 \n" +
                "对应为 select，select-multiple，input")
        private String inputType;

        @Schema(description = "可选值来源类型，接口、枚举、公式\n" +
                "对应为api、table、formula")
        private String optionValuesType;

        @Schema(description = "关联API编码")
        private String relatedApiCode;

        @Schema(description = "全选值")
        @TableField(value = "all_option")
        private String allOption;

        @Schema(description = "可选值选项，option_values_type为api时，可进一步过滤接口值，为table时，就是具体的可选值选项，json格式")
        private String optionValues;

        @Schema(description = "默认值,目前相当于备注")
        private String defaultValue;

        @Schema(description = "正则校验规则")
        private String rules;

        @Schema(description = "显示是否置灰,不填默认置灰")
        private Boolean showGray;

        @Schema(description = "必填是否置灰,不填默认置灰")
        private Boolean needGray;

        @Schema(description = "编辑是否置灰,不填默认置灰")
        private Boolean editGray;

        @Schema(description = "输入方式是否置灰,不填默认置灰")
        private Boolean inputGray;

        @Schema(description = "可选值是否置灰,不填默认置灰")
        private Boolean valueGray;

        @Schema(description = "默认值是否置灰,不填默认置灰")
        private Boolean defaultValueGray;

        @Schema(description = "正则数据校验是否置灰,不填默认置灰")
        private Boolean rulesGray;

        @Schema(description = "扫码是否置灰,不填默认置灰")
        private Boolean scanGray;

        @Schema(description = "字段说明")
        private String remark;

        @Schema(description = "取值公式")
        private String formula;

        @Schema(description = "排序")
        private Integer sort;

    }

}
