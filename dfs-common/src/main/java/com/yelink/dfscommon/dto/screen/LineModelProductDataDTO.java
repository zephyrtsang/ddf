package com.yelink.dfscommon.dto.screen;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author
 * @Date 2021-08-25 22:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LineModelProductDataDTO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**
     * 产线id
     */
    private Integer lineModelId;

    /**
     * 运行数量
     */
    private Integer runCount;

    /**
     * 暂停数量
     */
    private Integer suspendCount;

    /**
     * 停机数量
     */
    private Integer stopCount;

    /**
     * 产线数据
     */
    private List<LineProductDataDTO> dtos;


}


