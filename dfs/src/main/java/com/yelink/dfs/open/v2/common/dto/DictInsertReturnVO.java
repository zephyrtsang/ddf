package com.yelink.dfs.open.v2.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DictInsertReturnVO {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "附件id")
    private List<Integer> dictFileIds;
}
