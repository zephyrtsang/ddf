package com.yelink.dfs.entity.notice;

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
@TableName("dfs_notice_field_info")
public class NoticeFieldInfoEntity extends Model<NoticeFieldInfoEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 字段编号
     */
    @Schema(description = "字段编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "code")
    @NotBlank(message = "字段编号不能为空")
    private String code;

    /**
     * 字段名称
     */
    @Schema(description = "字段名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "name")
    @NotBlank(message = "字段名称不能为空")
    private String name;

    /**
     * 字段替代符
     */
    @Schema(description = "字段替代符", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "placeholder")
    @NotBlank(message = "字段替代符不能为空")
    private String placeholder;

    /**
     * 是否为系统字段
     */
    @Schema(description = "是否为系统字段")
    @TableField(value = "is_sys_field")
    private Boolean isSysField;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
