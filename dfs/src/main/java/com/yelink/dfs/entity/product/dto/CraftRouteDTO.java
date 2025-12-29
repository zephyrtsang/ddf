package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.vo.CraftRouteVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Collection;
import java.util.List;

/**
 * @author zhuang
 * @description 工艺路线对象
 * @Date 2021/6/8
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftRouteDTO {
    private Collection<CraftRouteVO> data;
    private List<CraftProcedureEntity> tree;

    private  Collection<CraftRouteVO> newData;
    private  Collection<CraftProcedureEntity> newTree;
}
