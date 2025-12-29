package com.yelink.dfs.open.v2.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderDetailQueryDTO {

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrderNumber;

    /**
     * 附加查询信息
     */
    @Schema(description =
            "materialFields: 查询关联物料信息\n" +
            "file: 查询关联的附件信息\n" +
            "craftProcedure: 查询关联的工艺工序信息\n" +
            "workCenter: 查询关联的工作中心\n" +
            "relatedResources: 查询关联资源信息\n" +
            "productBasicUnitInvestRecord: 查询生产基本单元投产记录信息\n" +
            "packageScheme: 查询关联的包装方案信息\n" +
            "workOrderHours: 查询工单相关工时信息,注意：需要使用到工艺信息，传递craftProcedure\n" +
            "projectContractInfo: 查询关联的项目合同信息\n" +
            "workOrderInvestCheckResult: 查询投产检查结果信息\n" +
            "productBasicUnitInvestRecord: 查询生产基本单元投产记录信息\n" +
            "batch: 查询批次相关信息\n" +
            "maintain: 查询关联的维修信息\n" +
            "workOrderPlan: 查询工单计划信息\n" +
            "directAccess: 查询直通信息\n")
    private List<String> queryAddition = new ArrayList<>();
}
