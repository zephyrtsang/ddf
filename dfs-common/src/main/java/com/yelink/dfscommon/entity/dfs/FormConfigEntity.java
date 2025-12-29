package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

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
@TableName("dfs_form_config")
public class FormConfigEntity extends Model<FormConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 类型(小程序/web)
     */
    @Schema(description = "类型(app/web)")
    @TableField(value = "type")
    private String type;

    /**
     * 是否为字段规则树（false-字段命名树  true-字段规则树）
     */
    @Schema(description = "是否为字段规则树（false-字段命名树  true-字段规则树")
    @TableField(value = "is_name_tree")
    private String isNameTree;

    /**
     * 配置编码
     */
    @Schema(description = "配置编码")
    @TableField(value = "code")
    private String code;

    /**
     * 配置名称
     */
    @Schema(description = "配置名称")
    @TableField(value = "name")
    private String name;

    /**
     * 配置的全路径编码，父级编码.子级编码
     */
    @Schema(description = "配置的全路径编码，父级编码.子级编码")
    @TableField(value = "full_path_code")
    private String fullPathCode;

    /**
     * 父级配置的全路径编码
     */
    @Schema(description = "父级配置的全路径编码")
    @TableField(value = "parent_full_path_code")
    private String parentFullPathCode;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 所属模块
     */
    @Schema(description = "所属模块（列表list/编辑-创建态edit-create/编辑-其他态edit-other/详情detail")
    @TableField(value = "module")
    private String module;

    /**
     * 是否为内部数据
     */
    @Schema(description = "是否为内部数据")
    @TableField(value = "is_inner")
    private Boolean isInner;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 是否同步节点
     */
    @Schema(description = "是否同步节点")
    @TableField(value = "sync_node")
    private Boolean syncNode;

    /**
     * 子节点列表
     */
    @Schema(description = "子节点列表")
    @TableField(exist = false)
    private List<FormConfigEntity> children;
}
