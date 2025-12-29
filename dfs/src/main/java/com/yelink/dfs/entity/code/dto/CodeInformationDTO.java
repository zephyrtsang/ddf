package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeTargetRecordEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeInformationDTO {
    @Schema(description = "条码号")
    private String  code;
    @Schema(description = "条码信息")
    private ProductFlowCodeEntity productFlowCodeEntity;

    @Schema(description = "物料信息")
    private MaterialEntity materialEntity;

    @Schema(description = "工单信息")
    private WorkOrderEntity workOrderEntity;

    @Schema(description = "企业信息")
    private CompanyEntity companyEntity;

    @Schema(description = "上料信息")
    private List<FeedRecordEntity> feedRecordEntityList;

    @Schema(description = "质检信息")
    private List<CodeTargetRecordEntity> codeTargetRecordEntityList;
}
