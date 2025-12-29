package com.yelink.dfscommon.dto.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeUpdateDTO {

    /**
     * 批次
     */
    private List<BarCodeDTO> barCodeEntities;

    /**
     * 出入库类型
     */
    private String inputType;

    /**
     * 出入库子类型
     */
    private String subInOrOutType;

    /**
     * 当前用户
     */
    private String username;

    /**
     * 仓库编号
     */
    private String warehouseCode;

    /**
     * 仓库名称
     */
    private String warehouseName;



}
