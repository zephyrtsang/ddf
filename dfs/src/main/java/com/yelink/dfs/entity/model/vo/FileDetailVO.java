package com.yelink.dfs.entity.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileDetailVO {

    private String originalFilename;
    private String contentType;
}
