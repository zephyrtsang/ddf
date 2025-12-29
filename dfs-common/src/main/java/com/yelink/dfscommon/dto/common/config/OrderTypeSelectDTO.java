package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@Builder
public class OrderTypeSelectDTO {

    @Schema(description = "单据大类编码")
    private String categoryCode;
    @Schema(description = "业务类型编码")
    private String businessCode;
    /**
     * {@link com.yelink.dfscommon.constant.dfs.OrderTypeShowTypeEnum}
     */
    @Schema(description = "展示类型：所有-all 或者 仅启用-enable, 不传默认为查询所有")
    private String showType;

}
