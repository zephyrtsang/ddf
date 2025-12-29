package com.yelink.dfs.entity.defect.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefineBatchUpdateDTO {

    @Schema(description = "不良定义id")
    private List<Integer> ids;

    @Schema(description = "状态")
    private Integer state;

    @Schema(description = "编辑人")
    private String username;


}
