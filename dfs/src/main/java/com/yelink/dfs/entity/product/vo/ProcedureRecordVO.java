package com.yelink.dfs.entity.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description
 * @Date 2021/5/26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureRecordVO {


    /**
     * 工序名称
     */
    private String procedureName;

    /**
     * 是否有扫码记录
     */
    private Boolean procedureIsRecord;

    /**
     * 是否补报
     */
    private Boolean supplementaryReport;

}

