package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialSkuSelectDTO {

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号")
    private String auxiliaryAttrCode;

    /**
     * 特征值名称
     */
    @Schema(description = "特征值名称")
    private String valueName;

}
