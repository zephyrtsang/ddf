package com.yelink.dfs.open.v1.notice.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 *
 * 流转通知配置表
 * @author yejiarun1
 * @Date 2022-05-10 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NoticeLevelRelationConfigUpdateDTO {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 消息类型编码
     */
    @Schema(description = "消息类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "code")
    private String code;

    /**
     * 消息类型名称
     */
    @Schema(description = "消息类型名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "name")
    private String name;

    /**
     * 父类型编码
     */
    @Schema(description = "父类型编码")
    @TableField(value = "parent_code")
    private String parentCode;

    /**
     * 通知的小程序id
     */
    @Schema(description = "通知的支持跳转的小程序id, since v3.19")
    private String applicationId;

}
