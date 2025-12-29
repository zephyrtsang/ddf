package com.yelink.dfs.open.v2.procedure.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureUpsertDefFileDTO {


    @Schema(description = "附件url")
    private String fileUrl;

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    private String name;



}
