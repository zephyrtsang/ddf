package com.yelink.dfscommon.entity.dfs.productFlowCode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 扫描批次后展示给前端的对象
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AddCodeDTO {

    /**
     * 单品码
     */
    private String productFlowCode;

    /**
     * 自动添加流水码，默认为true
     */
    private Boolean autoAddCode;
    /**
     * 工单号
     */
    private String workOrderNumber;

    /**
     * 条码类型，1-生产流水码，4-订单流水码
     */
    private Integer type;

    public Boolean getAutoAddCode() {
        if (autoAddCode == null) {
            return true;
        }
        return autoAddCode;
    }

}
