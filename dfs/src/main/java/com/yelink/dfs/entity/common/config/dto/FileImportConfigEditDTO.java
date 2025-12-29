package com.yelink.dfs.entity.common.config.dto;

import com.yelink.dfscommon.constant.dfs.FileImportTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class FileImportConfigEditDTO {

    @NotNull
    private FileImportTypeEnum code;

    @NotNull
    private Boolean enable;
}
