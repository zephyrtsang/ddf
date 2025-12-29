package com.yelink.dfs.open.v1.mongodb.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MongodbSelectDTO extends CommSelectPageDTO {

    /**
     * 条件
     */
    @Schema(description = "条件")
    private List<ConditionDTO> conditions;

    /**
     * 排序条件
     */
    @Schema(description = "排序条件")
    private SortDTO sort;

    /**
     * 表名
     */
    @Schema(description = "表名")
    private String collectionName;


}
