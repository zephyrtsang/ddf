package com.yelink.dfs.open.v2.common.config.vo;

import com.yelink.dfscommon.entity.dfs.ApiTransformEntity;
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
public class FormFieldRuleConfigVO {

    @Schema(description = "Id")
    private Integer id;

    @Schema(description = "所属小程序/web页面路由")
    private String route;

    @Schema(description = "配置的全路径编码，父级编码.子级编码")
    private String fullPathCode;

    @Schema(description = "字段命名全路径编号")
    private String fieldNameFullPathCode;

    @Schema(description = "字段编码")
    private String fieldCode;

    @Schema(description = "自定义名称")
    private String fieldCustomName;

    @Schema(description = "字段默认值")
    private String fieldDefaultName;

    @Schema(description = "是否显示字段")
    private Boolean isShow;

    @Schema(description = "是否必填")
    private Boolean isNeed;

    @Schema(description = "是否允许编辑")
    private Boolean isEdit;

    @Schema(description = "是否支持扫码")
    private Boolean isScan;

    @Schema(description = "输入方式(单选--select，输入框--input)")
    private String inputType;

    @Schema(description = "取值选项(api--接口、table--枚举、formula--公式)")
    private String optionValuesType;

    @Schema(description = "关联API编码(仅取值选项配置为api时有值)")
    private String relatedApiCode;

    @Schema(description = "关联API对象(仅取值选项配置为api时有值)")
    private ApiTransformEntity relatedApiEntity;

    @Schema(description = "枚举值(仅取值选项配置为table时有值)")
    private String allOption;

    @Schema(description = "取值公式(仅取值选项配置为formula时有值)")
    private String formula;

    @Schema(description = "字段说明")
    private String remark;

    @Schema(description = "模块编码(baseField--单据基本信息、baseExtendField--单据基础信息扩展字段、" +
            "baseMaterialLineField--单据物料行字段、baseMaterialLineExtendField--单据物料行扩展字段、" +
            "materialBaseField--物料基础字段、materialBaseField--物料扩展字段)")
    private String moduleCode;

    @Schema(description = "是否是动态添加")
    private Boolean isDynamicAdd;

}
