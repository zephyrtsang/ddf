package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;


/**
 * @Description: 产线id和作业工单集合查询作业工单
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DeviceOrderDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 产线id
     */
    private Integer lineId;

    /**
     * 集合
     */
    private List<String> collect;

}
