package com.yelink.dfs.entity.pack.dto;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2023/5/16 11:57
 */
@Data
@Builder
@ToString
public class PackageBoxAddDTO {
    private String workOrderNumber;
    private String boxNumber;

    private List<String> relateCodes;


    private String relateCode;

    /**
     * 工艺工序表id
     */
    private Integer craftProcedureId;


    /**
     * 数量
     */
    private Integer number;


    /**
     * 重量
     */
    private Double weight;
}
