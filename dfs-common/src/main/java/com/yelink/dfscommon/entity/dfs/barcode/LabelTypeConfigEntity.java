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
@TableName("dfs_config_label_type")
public class LabelTypeConfigEntity extends Model<LabelTypeConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 标签类型编号
     */
    @Schema(description = "标签类型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "type_code")
    @NotBlank(message = "标签类型编号不能为空")
    private String typeCode;

    /**
     * 标签类型名称
     */
    @Schema(description = "标签类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "type_name")
    @NotBlank(message = "标签类型名称不能为空")
    private String typeName;

    /**
     * 调用对外接口路径
     */
    @Schema(description = "调用对外接口路径")
    @TableField(value = "open_url")
    private String openUrl;

    /**
     * tag
     */
    @TableField(exist = false)
    private List<String> tagEntities;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    @TableField(value = "relate_type")
    private String relateType;

}
