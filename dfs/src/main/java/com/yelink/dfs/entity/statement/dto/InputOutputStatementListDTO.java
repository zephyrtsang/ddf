package com.yelink.dfs.entity.statement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InputOutputStatementListDTO {

    private String saleOrderNumber;

    private String workOrderNumber;

    private String gridName;

    private String lineName;
    private String deviceName;
    private String teamName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date actualStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date recordTime;

    private String materialCode;

    private String materialName;

    private Double planQuantity;

    private Double inputQuantity;

    private Double produceQuantity;

    private Double unqualifiedQuantity;

    private Double qualifiedRate;

    private Double finishCount;

    private Double finishRate;

    private Double stockCount;

    /**
     * 不良品记录数量: 流水码去重
     */
    private Double unqualifiedRecordQuantity;

    /**
     * 不良项记录数量: 流水码不去重
     */
    private Double unqualifiedRecordItemQuantity;

}
