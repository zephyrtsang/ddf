package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2023/2/16 9:43
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomVO {

    /**
     * ID
     */
    @Schema(description = "ID")
    private Integer id;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    private String bomNum;

    /**
     * bom版本号
     */
    @Schema(description = "bom版本号")
    private String version;

    @Schema(description = "bom版本修订次数")
    private Integer bomVersionRevision;

}
