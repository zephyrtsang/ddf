package com.yelink.dfs.open.v2.unit.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/9/23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UnitVO {

    /**
     * 主键
     */
    @Schema(description = "主键id")
    private Integer id;

    /**
     * 单位名称
     */
    @Schema(description = "单位名称")
    private String name;

    /**
     * 码值
     */
    @Schema(description = "码值")
    private String code;

    /**
     * 单位精度位数
     */
    @Schema(description = "单位精度位数")
    private String unit;

    /**
     * 值(多个按逗号分隔)
     */
    @Schema(description = "舍入类型\n进位--CEILING\n" +
            "舍位--FLOOR\n" +
            "四舍五入--HALF_UP")
    private String value;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String des;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @ExcelIgnore
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

}
