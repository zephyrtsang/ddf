package com.yelink.dfs.open.v2.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class FacilitiesDetailQueryDTO {

    /**
     * 附加查询信息
     */
    @Schema(description = ""
            + "defectScheme:质检方案\n"
            + "maintainScheme:维修方案\n"
    )
    private List<String> queryAddition;

    /**
     * 工位编码（优先使用）
     */
    @Schema(description = "工位编码（优先使用）")
    private String fcode;

    /**
     * 工位ID（编码为空时使用）
     */
    @Schema(description = "工位ID（编码为空时使用）")
    private Integer fid;

}
