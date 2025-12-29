package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author huangxiaocheng
 * @description: 物料产量dto
 * @time 2021/7/20 10:05
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class MaterialOutputDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物料编号
     */
    private Integer lineId;

    /**
     * 物料编号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 数量
     */
    private Double count;


    @Data
    @Builder
    public static class MaterialTypeOutput {
        /**
         * 物料类型名称
         */
        private String materialTypeName;
        /**
         * 数量
         */
        private Double count;
    }
}
