package com.yelink.dfs.entity.shift;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2023/2/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShiftInputFinishDTO {

    /**
     * 完成数量
     */
    private Double finishCount;

    /**
     * 投入数
     */
    private Double input;

}
