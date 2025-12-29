package com.yelink.dfs.entity.pack.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2023/5/16 11:57
 */
@Data
@Builder
@ToString
public class PackageBoxBatchAddDTO {
    /**
     * 包装工单号
     */
    @Schema(description = "包装工单号")
    private String packageOrderNumber;
    /**
     * 包装码
     */
    @Schema(description = "包装码")
    private String packageCode;

    /**
     * 包装层级
     */
    @Schema(description = "包装层级")
    private String level;

    /**
     * 包装物料编码
     */
    @Schema(description = "包装物料编码")
    private String packageMaterialCode;

    /**
     * 生成数量
     */
    @Schema(description = "生成数量")
    private Integer num;

    /**
     * 批号规则id
     */
    @Schema(description = "批号规则id")
    private Integer numberRuleId;


    /**
     * 生成规则json
     */
    @Schema(description = "生成规则json")
    private String ruleDetail;

    /**
     * 产出时间
     */
    @Schema(description = "产出时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "end_time")
    private Date endTime;

    /**
     * 关联单据对象
     * 第一个string为关联单号类型
     * 第二个string为关联单号（可以是生产工单号、销售订单号、采购订单。。。多种单号）
     * 举例说明：
     *       生成采购单品码
     *       relatedMap 需传 relatedMap: {"purchase": "值为具体的采购订单号"}
     */
    @TableField(exist = false)
    private Map<String, String> relatedMap;

}
