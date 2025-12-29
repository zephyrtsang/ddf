package com.yelink.dfs.open.v1.notice.dto;

import com.yelink.dfs.entity.notice.dto.NoticeDetailDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class InfoNoticeConfigInsertDTO {

    /**
     * 通知名称
     */
    @Schema(description = "通知名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "通知名称不能为空")
    private String configName;

    /**
     * 通知内容
     */
    @Schema(description = "通知内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "通知内容不能为空")
    private String noticeContent;

    /**
     * 通知类型
     */
    @Schema(description = "通知类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "通知类型不能为空")
    private String noticeType;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "通知详情")
    private List<NoticeDetailDTO> noticeDetailList;

    @Schema(description = "接收方")
    public List<RoleUserDTO> contacts;
    @Schema(description = "接收方")
    public List<RoleUserDTO> sends;

    public List<RoleUserDTO> getContacts() {
        return Optional.ofNullable(contacts).orElse(Collections.emptyList());
    }

    public List<RoleUserDTO> getSends() {
        return Optional.ofNullable(sends).orElse(Collections.emptyList());
    }
}
