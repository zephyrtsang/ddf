package com.yelink.dfs.entity.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description: 总产量数据汇总
 * @Author: zhuang
 * @Date: 2022/2/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacCountVo {
    /**
     * 投入量
     */
    private Double inputQuantity;

    /**
     * 损耗量
     */
    private Double lossQuantity;

    /**
     * 待投量
     */
    private Double readyInputQuantity;

    /**
     * 计划总数
     */
    private Double totalQuantity;

    /**
     * 已加工数量(完成数量)
     */
    private Double finishQuantity;

    /**
     * 不合格数量
     */
    private Double unqualified;


}
