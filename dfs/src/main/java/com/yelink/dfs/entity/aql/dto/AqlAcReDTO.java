package com.yelink.dfs.entity.aql.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * AQL输出DTO
 *
 * @author Chensn
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AqlAcReDTO {

    /**
     * 合格判定数
     */
    private Integer ac;

    /**
     * 不合格判定数
     */
    private Integer re;

    /**
     * 是否通过
     */
    private Boolean isPass;

    /**
     * 样本量
     */
    private Integer sampleNum;

}
