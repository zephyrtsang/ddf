package com.yelink.dfs.entity.approve.config;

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

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_approve_control_field")
public class ApproveControlFieldEntity extends Model<ApproveControlFieldEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 节点的全路径编码，父级编码.子级编码
     */
    @Schema(description = "节点的全路径编码，父级编码.子级编码")
    @TableField("full_path_code")
    private String fullPathCode;

    /**
     * 模板ID
     */
    @Schema(description = "模板ID")
    @TableField("template_id")
    private Integer templateId;

    /**
     * 控件ID
     */
    @Schema(description = "控件ID")
    @TableField("control_id")
    private Integer controlId;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField("module_code")
    private String moduleCode;

    /**
     * 业务字段编码
     */
    @Schema(description = "业务字段编码")
    @TableField("field_code")
    private String fieldCode;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
