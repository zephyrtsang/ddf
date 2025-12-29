package com.yelink.dfscommon.entity.ams.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description:  生产订单日计划
 * @Author: shuang
 * @Date: 2024/10/10
 * @Version:
 */
@Builder
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderPlanPushRecordAddDTO {


    /**
     * 生产订单订单计划id*
     */
    @Schema(description = "生产订单订单计划id",requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer dailyPlanId;

    /**
     * 下推单据编码
     */
    @Schema(description = "下推单据编码",requiredMode = Schema.RequiredMode.REQUIRED)
    private String relateOrder;


    /**
     * 创建者
     */
    @TableField(value = "create_by")
    @Schema(description = "创建者")
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;


    /**
     * 下推数量
     */
    @Schema(description = "下推数量",requiredMode = Schema.RequiredMode.REQUIRED)
    private Double pushAmount;

}
