package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 默认单据类型对象
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderTypeInfoVO {

    @Schema(description = "业务类型编号")
    private String businessTypeCode;

    @Schema(description = "业务类型编名称")
    private String businessTypeName;

    @Schema(description = "单据类型编码")
    private String orderType;

    @Schema(description = "单据类型名称")
    private String orderTypeName;

    @Schema(description = "是否允许编辑(一些业务场景需要控制单据类型能否编辑)")
    private Boolean isEdit;


}
