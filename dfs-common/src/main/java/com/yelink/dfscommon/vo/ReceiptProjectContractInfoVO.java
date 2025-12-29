package com.yelink.dfscommon.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author wuzhipan
 * @Date 2023-10-11 20:01
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReceiptProjectContractInfoVO {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Integer id;

    /**
     * 项目ID
     */
    private Integer projectDefineId;

    /**
     * 项目名称
     */
    private String projectDefineName;

    /**
     * 合同ID
     */
    private Integer contractId;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 单据ID
     */
    private Integer relationId;

    /**
     * 名称
     */
    private String relationName;

    /**
     * 类型
     */
    private String type;

    /**
     * 类型名称
     */
    private String typeName;
}
