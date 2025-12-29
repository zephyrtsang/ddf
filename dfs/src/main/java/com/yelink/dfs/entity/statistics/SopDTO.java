package com.yelink.dfs.entity.statistics;

import com.yelink.dfs.entity.product.ProcedureEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Description: 工位看板--设备状态统计
 * @Author: zengzhengfu
 * @Date: 2021/3/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SopDTO {

    /**
     * 产品编码
     */
    private String productCode;
    /**
     * 适用车间
     */
    private String gname;
    /**
     * 适用产线
     */
    private String productionLineName;

    /**
     * 工序
     */
    private List<ProcedureEntity> procedureList;

}

