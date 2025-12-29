package com.yelink.dfscommon.vo.pushdown;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.dfs.pushdown.PushDownItemTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * @author idea
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AbstractOrderPushDownItemVO {

    private Integer id;

    /**
     * 配置路径
     */
    @Schema(description = "配置路径")
    private String configPath;

    /**
     * 内置编码
     */
    @Schema(description = "内置编码")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private PushDownItemTypeEnum type;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    private Boolean enable;


    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

    /**
     * 是否内置
     */
    @Schema(description = "是否内置")
    private Boolean isInner;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;
    @Schema(description = "创建人昵称")
    private String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;
    @Schema(description = "修改人昵称")
    private String updateByName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 实例类型
     */
    @Schema(description = "实例类型")
    private String instanceType;

    /**
     * 实例类型名称
     */
    @Schema(description = "实例类型名称")
    private String instanceTypeName;

}
