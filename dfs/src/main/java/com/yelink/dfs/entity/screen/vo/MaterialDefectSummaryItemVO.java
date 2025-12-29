package com.yelink.dfs.entity.screen.vo;

import com.yelink.dfscommon.vo.TopItemVO;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 特定产品的 不良分布
 * @author shiqidi
 */
@Data
@Builder
@ToString
public class MaterialDefectSummaryItemVO {

    private String materialName;

    private List<TopItemVO> topN;

    private Double totalCount;
}
