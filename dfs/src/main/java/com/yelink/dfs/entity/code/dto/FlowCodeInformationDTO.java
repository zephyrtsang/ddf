package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfscommon.entity.dfs.MaterialAttributeListEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeLogEntity;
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
public class FlowCodeInformationDTO {
    @Schema(description = "条码号")
    private String code;

    @Schema(description = "条码基础信息")
    private ProductFlowCodeEntity productFlowCodeEntity;

    @Schema(description = "条码关联树状关系")
    private List<ProductFlowCodeEntity> relevanceCodeTree;

    @Schema(description = "条码关联属性")
    private List<MaterialAttributeListEntity> materialAttributeList;

    @Schema(description = "条码属性上传记录")
    private List<CodeTargetRecordEntity> codeTargetRecordEntityList;

    @Schema(description = "条码上料记录")
    private List<FeedRecordEntity> feedRecordEntityList;

    @Schema(description = "条码日志记录")
    private List<CodeLogEntity> codeLogEntityList;

    @Schema(description = "条码过站信息")
    private List<ProductFlowCodeRecordEntity> productFlowCodeRecordList;
}
