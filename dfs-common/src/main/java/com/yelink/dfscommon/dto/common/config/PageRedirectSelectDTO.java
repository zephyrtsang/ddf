package com.yelink.dfscommon.dto.common.config;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/11/1 15:12
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PageRedirectSelectDTO extends BasePageDTO {

    @Schema(description = "唯一标识编码")
    private String redirectCode;

    @Schema(description = "状态")
    private String state;

    @Schema(description = "跳转地址")
    private String redirectLocation;
    @Schema(description = "标记")
    private String tag;
    @Schema(description = "标记(逗号分割)")
    private String tags;
}
