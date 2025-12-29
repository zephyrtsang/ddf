package com.yelink.dfs.open.v1.production.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/8/4 19:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerMaterialInsertDTO {

    /**
     * 客户编码
     */
    @Schema(description = "客户编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "客户编码不能为空")
    private String customerCode;

    /**
     * 客户物料清单
     */
    @Schema(description = "客户物料清单", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "客户物料清单不能为空")
    @Valid
    private List<CustomerMaterialListInsertDTO> materialList;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

}
