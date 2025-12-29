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
@TableName("dfs_approve_node_module")
public class ApproveNodeModuleEntity extends Model<ApproveNodeModuleEntity> {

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
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField("module_code")
    private String moduleCode;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称")
    @TableField("module_name")
    private String moduleName;

    /**
     * 字段取值来源，数组时必填
     */
    @Schema(description = "字段取值来源，数组时必填")
    @TableField("value_source")
    private String valueSource;

    /**
     * 序号
     */
    @Schema(description = "序号")
    @TableField("seq")
    private Integer seq;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
