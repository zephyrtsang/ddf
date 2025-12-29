package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@SuperBuilder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PackageOrderDetailDTO {

    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String packageOrderNumber;

    /**
     * 是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空或者否
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空或者否")
    private Boolean isShowSimpleInfo;
}
