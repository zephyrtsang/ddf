package com.yelink.dfs.entity.oplog;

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

import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志统一搜索查询DTO
 *
 * @author cwp
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OpLogListQueryDTO extends QueryDTO<OpLogListQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description = """
            nickname: 查询操作人姓名
            """)
    private List<String> queryAddition = new ArrayList<>();

    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CustomerQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"oplog", "operator"})
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.OP_LOG)}))
        private String field;
    }
}

