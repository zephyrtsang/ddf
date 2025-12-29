package com.yelink.dfs.entity.code.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author yangyang
 * @Description 打印流水码的打印条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeAddDTO {

    private Integer size;

    private Integer currentPage;

    /**
     * 生产流水码
     */
    private String productFlowCode;

    /**
     * 生产流水码
     */
    private String productFlowCodes;


    /**
     * 生产工单号
     */
    private String workOrder;

    /**
     * 物料名称
     */
    private String materialName;


    /**
     * 物料编码
     */
    private String materialCode;


    /**
     * 上报时间
     */
    private String startTime;

    /**
     * 上报时间
     */
    private String endTime;

    /**
     * 类型
     */
    private Integer type;

    private List<ProductFlowCodeEntity> list;
}
