package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_config_label_info")
public class LabelInfoConfigEntity extends Model<LabelInfoConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 标签组成信息编号
     */
    @Schema(description = "标签组成信息编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "code")
    @NotBlank(message = "标签组成信息编号不能为空")
    private String code;

    /**
     * 标签组成信息名称
     */
    @Schema(description = "标签组成信息名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "name")
    @NotBlank(message = "标签组成信息名称不能为空")
    private String name;

    /**
     * 替代符
     */
    @Schema(description = "替代符", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "placeholder")
    @NotBlank(message = "替代符不能为空")
    private String placeholder;

    /**
     * 是否为系统字段
     */
    @Schema(description = "是否为系统字段")
    @TableField(value = "is_sys_field")
    private Boolean isSysField;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField(value = "module_code")
    private String moduleCode;

    /**
     * 表单字段编码
     */
    @Schema(description = "表单字段编码")
    @TableField(value = "form_field_code")
    private String formFieldCode;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
