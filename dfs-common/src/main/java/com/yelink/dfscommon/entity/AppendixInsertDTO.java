package com.yelink.dfscommon.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 附件上传入参
 * @author idea
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class AppendixInsertDTO {

    /**
     * 附件名称
     */
    @Schema(description = "附件名称")
    private String fileName;

    /**
     * 附件大小
     */
    @Schema(description = "附件大小")
    private String fileSize;

    /**
     * 附件地址
     */
    @Schema(description = "附件地址")
    private String filePath;

}
