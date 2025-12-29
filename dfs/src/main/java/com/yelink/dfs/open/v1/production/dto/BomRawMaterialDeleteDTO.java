package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/3/18
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomRawMaterialDeleteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id列表
     */
    @Schema(description = "id列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @Valid
    @NotEmpty(message = " id不能为空")
    private List<Integer> ids;


}
