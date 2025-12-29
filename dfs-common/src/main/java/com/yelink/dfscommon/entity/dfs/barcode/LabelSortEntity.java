package com.yelink.dfscommon.entity.dfs.barcode;

import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag
public class LabelSortEntity {

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer ruleId;

    /**
     * 排序
     */
    @Schema(description = "排序")
    private String sort;

}
