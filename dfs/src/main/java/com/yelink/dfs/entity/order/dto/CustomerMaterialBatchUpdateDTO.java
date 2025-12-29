package com.yelink.dfs.entity.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialBatchUpdateDTO {

    /**
     * 客户物料清单ID
     */
    @Schema(description = "客户物料清单ID")
    private List<Integer> customerMaterialIds;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;


}
