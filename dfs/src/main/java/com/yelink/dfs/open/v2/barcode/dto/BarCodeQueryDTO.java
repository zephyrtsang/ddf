package com.yelink.dfs.open.v2.barcode.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeQueryDTO extends QueryDTO<BarCodeQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息：material展示物料信息
     */
    @Schema(description = "materialFields: 查询关联的物料信息")
    private List<String> queryAddition;

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"barCode", "material"})
        @Schema(description = "字段名")
        private String field;
    }
}
