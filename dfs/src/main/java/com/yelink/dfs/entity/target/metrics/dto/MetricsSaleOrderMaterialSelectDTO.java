package com.yelink.dfs.entity.target.metrics.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/8/15 16:45
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MetricsSaleOrderMaterialSelectDTO extends CommSelectPageDTO {

    private String saleOrderNumber;
    private String materialCode;
    private String materialName;

}
