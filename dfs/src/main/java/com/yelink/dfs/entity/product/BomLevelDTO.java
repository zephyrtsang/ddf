package com.yelink.dfs.entity.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description: 级联选择器返回实体类
 * @author: zhuangwq
 * @create: 2022-08-03 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BomLevelDTO {
    private BomRawMaterialEntity entity;
    private List<BomLevelDTO> children;
}
