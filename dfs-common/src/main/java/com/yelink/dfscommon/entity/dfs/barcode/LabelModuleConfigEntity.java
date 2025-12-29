package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.dto.dfs.RuleInfoDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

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
@TableName("dfs_label_module_config")
public class LabelModuleConfigEntity extends Model<LabelModuleConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 标签类型编号
     */
    @Schema(description = "标签类型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "type_code")
    @NotBlank(message = "标签类型编号不能为空")
    private String typeCode;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "module_code")
    @NotBlank(message = "模块编码不能为空")
    private String moduleCode;

    /**
     * 模块名称
     */
    @Schema(description = "模块名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "module_name")
    @NotBlank(message = "模块名称不能为空")
    private String moduleName;

    /**
     * 是否有模块所有字段
     */
    @Schema(description = "是否有模块所有字段")
    @TableField(value = "have_all_field")
    private Boolean haveAllField;

    /**
     * 表单路径编码
     */
    @Schema(description = "表单路径编码")
    @TableField(value = "form_full_path_code")
    private String formFullPathCode;

    /**
     * 字段信息
     */
    @TableField(exist = false)
    private List<RuleInfoDTO> ruleInfoDtos;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
