package com.yelink.dfs.entity.furnace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @description: 返回前端的辅料载体
 * @time 2021/8/6 16:38
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SecondaryMaterialDto {
    private String materialCode;
    private String materialName;
    private Double correctionValue;
    private Double weigh;
}
