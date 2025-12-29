package com.yelink.dfs.open.v2.order.dto;

import com.yelink.filter.domain.QueryDTO;
import com.yelink.swagger.annotation.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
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
public class ReportQueryDTO extends QueryDTO<ReportQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    lineModelName: 制造单元模型名称
                    workOrderEntity: 查询关联的工单信息
                    inspectionEntity: 查询关联的工序检验项信息
                    picUrls: 图片
                    sum: 汇总
                    processAssemblyList: 工装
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
        @Query(prefixs = {"report"})
        @Schema(description = "字段名")
        private String field;
    }

}

