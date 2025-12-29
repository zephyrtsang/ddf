package com.yelink.dfs.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OperationLogSelectDTO {

    /**
     * 日期
     */
    @Schema(description = "日期")
    private String date;
//    /**
//     * 日期
//     */
//    @Schema(description = "日期")
//    private String date;
//    /**
//     * 日期
//     */
//    @Schema(description = "日期")
//    private String date;
//    /**
//     * 日期
//     */
//    @Schema(description = "日期")
//    private String date;


}
