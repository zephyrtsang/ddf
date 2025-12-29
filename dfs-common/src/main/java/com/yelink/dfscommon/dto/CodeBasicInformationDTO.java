package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CodeBasicInformationDTO {
    /**
     * 产品编号
     */
    @Schema(description = "产品编号")
    private String materialCode;

    /**
     * 产品名称
     */
    @Schema(description = "产品名称")
    private String materialName;


    /**
     * 产品规格
     */
    @Schema(description = "产品规格")
    private String standard;



    /**
     * 产品参数
     */
    @Schema(description = "产品参数")
    private String scaleFactor;


}
