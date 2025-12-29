package com.yelink.dfs.open.v2.customer.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2024/1/4 10:33
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerAddressVO {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * 客户编号
     */
    @Schema(description = "客户编码")
    private String customerCode;
    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    private String detailAddress;
    /**
     * 地址联系人
     */
    @Schema(description = "地址联系人")
    private String contactPerson;
    /**
     * 地址联系方式
     */
    @Schema(description = "地址联系方式")
    private String phone;
    /**
     * 是否为默认地址
     */
    @Schema(description = "是否为默认地址")
    private Boolean isDefault;

}
