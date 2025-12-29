package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.target.CountEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @author xiong
 * @Date 2021/6/15 16:39
 */
@Data
@Builder
@AllArgsConstructor
public class CountDTO {
    /**
     * countEntity
     */
    private CountEntity countEntity;
    /**
     * 累加值
     */
    private Double total;

}
