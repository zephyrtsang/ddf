package com.yelink.dfs.entity.code.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeEndDTO{

    /**
     * 单品码
     */
    private String productFlowCode;

    /**
     * 关联单号
     */
    private String relationNumber;

    /**
     * 物料编码
     */
    private String materialCode;
    private String materialName;


    /**
     * 工序id
     */
    private Integer produreId;

    /**
     * 投入时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 产出时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;


}
