package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description:删除附件实体类
 * @Author: SQ
 * @Date: 2022/3/28 11:05
 * @Version:1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class RelatedAppendixDTO {

    /**
     * 关联ID
     */
    @Schema(description = "关联ID")
    private String relateId;

    /**
     * 关联ID列表
     */
    @Schema(description = "关联ID列表")
    private List<String> relateIds;

    /**
     * 附件类型
     */
    @Schema(description = "附件类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

}
