package com.yelink.dfs.entity.product.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022/3/2 14:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BomImportDTO {
    /**
     * bom编号
     */
    private String bomCode;
    /**
     * 产品编号
     */
    private String materialCode;

    /**
     * 单位
     */
    private String unit;
    /**
     * 状态
     */
    private Integer state;

    private String stateName;
    /**
     * 版本号
     */
    private String version;
    /**
     * 更改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /**
     * 原料列表
     */
    private List<BomMaterialImportDTO> sonMaterialList;


}
