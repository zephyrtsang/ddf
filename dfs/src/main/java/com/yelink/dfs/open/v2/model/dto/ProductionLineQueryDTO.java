package com.yelink.dfs.open.v2.model.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductionLineQueryDTO extends QueryDTO<ProductionLineQueryDTO.ProductionLineQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    employeeList:绑定员工信息
                    lineFileUrlList:产线附件地址列表
                    producingWorkOrderList:正在生产的工单列表
                    """)
    private List<String> queryAddition;


    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ProductionLineQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {
        /**
         * 字段名
         */
        @Query(prefixs = {"line"})
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.LINE)}))
        private String field;
    }

}

























