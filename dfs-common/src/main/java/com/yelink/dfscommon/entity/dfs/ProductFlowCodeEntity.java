package com.yelink.dfscommon.entity.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 单品码表
 * @Date 2022/3/31 14:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductFlowCodeEntity {


    /**
     * 生产流水码
     */
    private String productFlowCode;

    /**
     * 类型
     */
    private Integer type;


    /**
     * 关联单号
     */
    private String relationNumber;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 备注
     */
    private String remark;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * skuid
     */
    private Integer skuId;

    /**
     * 是否检查，如工序控制检查
     */
    private Boolean isCheck;

    public Boolean getIsCheck() {
        if (isCheck == null) {
            return true;
        }
        return isCheck;
    }

    /**
     * 设备id
     */
    @Schema(description = "设备id")
    private String deviceId;

}
