package com.yelink.dfs.open.v1.supplier.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialInsertDTO {

    /**
     * 供应商ID
     */
    @Schema(description = "供应商ID")
    private Integer id;


    /**
     * 关联的原料ID
     */
    @Schema(description = "关联的原料ID")
    private List<Integer> materialIds;

}
