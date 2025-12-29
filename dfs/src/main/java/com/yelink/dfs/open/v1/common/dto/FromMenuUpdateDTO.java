package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
public class FromMenuUpdateDTO {

    @Schema(description = "菜单id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer id;

    /**
     * 菜单类型(小程序/web)
     */
    @Schema(description = "菜单类型(app/web)", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    /**
     * 是否为字段规则树
     */
    @Schema(description = "默认为空，如果是状态机则填0", requiredMode = Schema.RequiredMode.REQUIRED)
    private String isNameTree;

    /**
     * 配置编码
     */
    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 配置名称
     */
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 配置的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置的全路径编码，建议使用‘父级编码.子级编码’来确认唯一", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fullPathCode;

    /**
     * 父级配置的全路径编码
     */
    @Schema(description = "父级配置的全路径编码")
    private String parentFullPathCode;

    /**
     * 菜单所属模块（edit-create：编辑创建态  edit-other：编辑其他态 detail：详情 list：列表）, 用于扩展字段关联配置
     */
    @Schema(description = "菜单所属模块（edit-create：编辑创建态  edit-other：编辑其他态 detail：详情 list：列表）, 用于扩展字段关联配置")
    private String module;

    /**
     * 是否为内部数据
     */
    @Schema(description = "是否为内部数据,第三方请勿填写该数据，仅供内部系统使用")
    private Boolean isInner;

}
