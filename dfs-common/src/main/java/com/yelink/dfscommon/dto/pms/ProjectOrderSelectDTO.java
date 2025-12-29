package com.yelink.dfscommon.dto.pms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProjectOrderSelectDTO {

    private static final long serialVersionUID = 1L;
    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private String relationType;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> relationNumbers;

}
