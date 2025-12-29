package com.yelink.dfs.entity.node.dto;

import com.yelink.dfs.entity.node.SaleOrderNodeConfigureEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author xiong
 * @Date 2021/11/3 10:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderListDTO {
    
    private List<SaleOrderNodeConfigureEntity> normal;
    private Integer normalCount;
    private List<SaleOrderNodeConfigureEntity> abnormal;
    private Integer abnormalCount;
    private List<SaleOrderNodeConfigureEntity> finish;
}
