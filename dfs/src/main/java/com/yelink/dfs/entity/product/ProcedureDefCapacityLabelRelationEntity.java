package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 工序定义和能力标签的关联表实体类
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_def_capacity_label_relation")
public class ProcedureDefCapacityLabelRelationEntity extends Model<ProcedureDefCapacityLabelRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_def_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureDefCode;

    /**
     * 关联的能力标签编码
     */
    @Schema(description = "关联的能力标签编码")
    @NotNull(message = "关联的能力标签编码不能为空", groups = {Insert.class})
    @TableField(value = "related_label_code")
    @OpLogField(name = "关联的能力标签编码", isKey = true)
    private String relatedLabelCode;

    /**
     * 优先级
     */
    @Schema(description = "优先级")
    @TableField(value = "priority")
    @OpLogField(name = "优先级")
    private Integer priority;

    /**
     * 关联的能力标签名称
     */
    @Schema(description = "关联的能力标签名称")
    @TableField(exist = false)
    @OpLogField(name = "关联的能力标签名称")
    private String relatedLabelName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }
}