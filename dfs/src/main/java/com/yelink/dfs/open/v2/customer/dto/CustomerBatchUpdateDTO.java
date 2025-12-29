package com.yelink.dfs.open.v2.customer.dto;

import com.yelink.dfs.open.v1.production.dto.CustomerInsertOrUpdateDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author AI Assistant
 * @description 客户档案批量更新DTO
 * @Date 2025-07-25
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CustomerBatchUpdateDTO {

    /**
     * 客户档案列表
     */
    @Schema(description = "客户档案列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "客户档案列表不能为空")
    @Valid
    private List<CustomerInsertOrUpdateDTO> customers;

}
