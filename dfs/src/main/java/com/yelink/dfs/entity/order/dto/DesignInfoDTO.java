package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description: 前端传设计追溯信息实体类
 * @author: zhuangwq
 * @create: 2021-07-20 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DesignInfoDTO {

    private MaterialEntity materialEntity;
    private List<CraftEntity> craftEntities;

}
