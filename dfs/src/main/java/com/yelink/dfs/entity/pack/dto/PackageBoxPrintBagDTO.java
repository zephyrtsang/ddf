package com.yelink.dfs.entity.pack.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2023/5/16 11:57
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
public class PackageBoxPrintBagDTO extends CommSelectPageDTO {


    private String boxNumber;
    private String workOrderNumber;
    private String productCode;
    private String productName;
    private String customerMaterialCode;
    private String productBatchCode;

    private String number;
    private String weight;

    /**
     * 生产时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date productTime;

    /**
     * 操作员
     */
    private String operatorName;

    /**
     * 检验员
     */
    private String checkName;
    private Integer ruleId;
}
