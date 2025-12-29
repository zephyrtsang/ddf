package com.yelink.dfscommon.dto.common.config;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderTypeItemInsertDTO {

    /**
     * 编码
     */
    @Schema(description = "编码，非必填，不填则系统会随机生成一个编码")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用，默认为启用")
    private Boolean enable = true;

    /**
     * 是否默认
     */
    @Schema(description = "是否默认，默认为否")
    private Boolean isDefault = false;

    /**
     * 排序
     */
    @Schema(description = "排序，默认按顺序插入进行排序")
    private Integer sort = 1;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

}
