package com.yelink.dfscommon.dto.dfs.push;

import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * 下推统一父类
 *
 * @author sunwu
 * @Date 2024/9/10 9:22
 */
@Data
@ToString
public class AbstractPushDTO {

    /**
     * 原单类型
     */
    private String pushDownOrigin;
    /**
     * 下推规则id
     */
    private Integer itemId;

    /**
     * 原单据物料行信息
     */
    private List<SourceOrderPushDownMaterialListVO> sourcePushDownMaterialList;


}
