package com.yelink.dfscommon.dto.wms;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author py
 * @Date 2023-02-22 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialBarCodeDTO {


    /**
     * id
     */
    private Integer id;

    /**
     * 物料明细ID
     */
    private Integer materialDetailId;

    /**
     * 条码号/标签号
     */
    private String barCode;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 计划数量
     */
    private Double planAmount;

    /**
     * 实际数量
     */
    private Double actualAmount;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 修改人
     */
    private String updateBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


}
