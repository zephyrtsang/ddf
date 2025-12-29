package com.yelink.dfs.open.v2.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;



/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/4/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductionLineEmployeeVO {

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    private String employeeName;

    /**
     * 负责人电话
     */
    @Schema(description = "负责人电话")
    private String employeeNickName;

}
