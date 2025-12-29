package com.yelink.dfs.open.v2.order.dto;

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
 * @author zhenghengqiu
 * @Date 2025/3/24 16:26
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderListQueryDTO extends QueryDTO<WorkOrderListQueryDTO.CustomerQueryCriteriaDTO> {

    /**
     * 附加查询信息
     */
    @Schema(description =
            """
                    materialFields: 查询关联的物料信息
                    file: 查询关联的附件信息
                    craftProcedure: 查询关联的工艺工序信息
                    workCenter: 查询关联的工作中心
                    relatedResources: 查询关联资源信息
                    packageScheme: 查询关联的包装方案信息
                    workOrderHours: 查询工单相关工时信息,注意：需要使用到工艺信息，传递craftProcedure
                    projectContractInfo: 查询关联的项目合同信息
                    workOrderInvestCheckResult: 查询投产检查结果信息
                    productBasicUnitInvestRecord: 查询生产基本单元投产记录信息
                    pushDownIdentifierInfos: 查询下推标识信息列表信息
                    batch: 查询批次相关信息
                    maintain: 查询关联的维修信息
                    workOrderPlan: 查询工单计划信息
                    directAccess: 查询直通信息
                    sum: 查询相关数量的总和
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
        @Query(prefixs = {"workOrder", "material", "workOrderBasicUnitRelation", "workOrderProcedureRelation"})
        @Schema(description = "字段名", extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.WORK_ORDER)}))
        private String field;
    }
}
