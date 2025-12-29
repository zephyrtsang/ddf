package com.yelink.dfs.open.v2.order.dto;

import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryApplicationQueryDTO extends QueryDTO<DeliveryApplicationQueryDTO.DeliveryApplicationQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description = "附加查询信息:deliveryApplicationEntity:主数据信息、deliveryApplicationMaterialEntity:物料行基础信息、sum：汇总信息")
    private List<String> queryAddition;

    public List<String> getQueryAddition() {
        return queryAddition == null ? new ArrayList<>() : queryAddition;
    }

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeliveryApplicationQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"deliveryApplicationEntity", "deliveryApplicationMaterialEntity"})
        @Schema(description = "字段名")
        private String field;
    }
}
