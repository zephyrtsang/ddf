package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @description:
 * @author: shenzm
 * @create: 2022-11-1 16:34
 **/
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CounterpartDTO {

    /**
     * 用户表id集合
     */
    private List<Integer> userIds;

}
