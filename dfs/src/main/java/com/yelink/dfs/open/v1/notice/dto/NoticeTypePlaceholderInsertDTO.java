package com.yelink.dfs.open.v1.notice.dto;

import com.baomidou.mybatisplus.annotation.TableField;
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
public class NoticeTypePlaceholderInsertDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型编号
     */
    @Schema(description = "消息类型编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "notice_type_code")
    @NotBlank(message = "消息类型编号不能为空")
    private String noticeTypeCode;

    /**
     * 字段替代符
     */
    @Schema(description = "字段替代符", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "placeholder")
    @NotBlank(message = "字段替代符不能为空")
    private String placeholder;

}
