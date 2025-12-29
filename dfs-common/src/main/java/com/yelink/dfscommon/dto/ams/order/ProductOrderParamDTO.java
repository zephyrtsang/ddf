package com.yelink.dfscommon.dto.ams.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2021-03-26 18:33
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderParamDTO {

    /**
     * 生产订单号
     */
    @Schema(description = "生产订单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "生产订单编号不能为空")
    private String productOrderNumber;




}




