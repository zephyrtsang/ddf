package com.yelink.dfscommon.entity.dfs.barcode;

import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName("dfs_config_label_type_info_relate")
public class LabelTypeInfoRelateConfigEntity extends Model<LabelTypeInfoRelateConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 标签类型编号
     */
    @Schema(description = "标签类型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "label_type_code")
    @NotBlank(message = "标签类型编号不能为空")
    private String labelTypeCode;

    /**
     * 标签组成信息编号
     */
    @Schema(description = "标签组成信息编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "label_info_code")
    @NotBlank(message = "标签组成信息编号不能为空")
    private String labelInfoCode;

    /**
     * 模块编码
     */
    @Schema(description = "模块编码")
    @TableField(value = "module_code")
    private String moduleCode;

}
