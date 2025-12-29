package com.yelink.dfs.open.v1.production.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Author：zengzf
 * @Date：2025-06-24
 * @Description：优先加载类
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerAddressUpsertEntity {

    /**
     * 联系人
     */
    @Schema(description = "联系人")
    private String contactPerson;
    /**
     * 联系方式
     */
    @Schema(description = "联系方式")
    private String phone;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    private String detailAddress;

    /**
     * 是否为默认地址
     */
    @Schema(description = "是否为默认地址")
    private Boolean isDefault;

}
