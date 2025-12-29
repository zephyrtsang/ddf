package com.yelink.dfs.open.v1.craft.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author yangyang
 * @Description 工序检验配置表
 * @Date 2022/5/6 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectionConfigEditDTO {



    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联的工序检验项id
     */
    @Schema(description = "关联的工序检验项id")
    @TableField(value = "procedure_inspection_id")
    private Integer procedureInspectionId;


    /**
     * 关联的工序id
     */
    @Schema(description = "关联的工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 关联的工艺id
     */
    @Schema(description = "关联的工艺id")
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 检验说明
     */
    @Schema(description = "检验说明")
    @TableField(value = "description")
    private String description;

    /**
     * 比较符
     */
    @Schema(description = "比较符")
    @TableField(value = "comparator")
    private String comparator;


    /**
     * 标准值
     */
    @Schema(description = "标准值")
    @TableField(value = "standard_value")
    private String standardValue;


    /**
     * 上限值
     */
    @Schema(description = "上限值")
    @TableField(value = "upper_limit")
    private String upperLimit;

    /**
     * 下限值
     */
    @Schema(description = "下限值")
    @TableField(value = "down_limit")
    private String downLimit;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;


}
