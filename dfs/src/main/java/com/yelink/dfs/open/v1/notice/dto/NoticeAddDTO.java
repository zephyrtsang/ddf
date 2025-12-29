package com.yelink.dfs.open.v1.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class NoticeAddDTO {

    /**
     * 通知人名称
     */
    @Schema(description = "通知人名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "通知人名称不能为空")
    private List<String> userNames;

    /**
     * 通知内容
     */
    @Schema(description = "通知内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "通知内容不能为空")
    private String message;

}
