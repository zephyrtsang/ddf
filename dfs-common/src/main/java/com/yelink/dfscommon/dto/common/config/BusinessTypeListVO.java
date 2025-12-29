package com.yelink.dfscommon.dto.common.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BusinessTypeListVO {

    @Schema(description = "业务类型编号")
    private String businessTypeCode;

    @Schema(description = "业务类型编名称")
    private String businessTypeName;

    @Schema(description = "是否默认")
    private Boolean isDefault;

    @Schema(description = "单据类型列表")
    private List<OrderTypeListVO> orderTypeListVOList;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderTypeListVO {
        /**
         * 单据类型编码
         */
        @Schema(description = "单据类型编码")
        private String orderType;

        /**
         * 单据类型名称
         */
        @Schema(description = "单据类型名称")
        private String orderTypeName;

        /**
         * 是否默认
         */
        @Schema(description = "是否默认")
        private Boolean isDefault;
    }


}
