package com.yelink.dfs.entity.aql;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author Chensn
 * @Date 2023-05-31 19:22
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("aql_contrast")
public class AqlContrastEntity extends Model<AqlContrastEntity> {

    private static final long serialVersionUID = 1L;


    /**
     * 批量范围代码
     */
    @TableField(value = "scope_code")
    @Schema(description = "批量范围代码")
    private String scopeCode;

    /**
     * 批量范围数值
     */
    @TableField(value = "scope_num")
    @Schema(description = "批量范围数值")
    private String scopeNum;

    /**
     * s1
     */
    @TableField(value = "s1")
    @Schema(description = "特殊检查水平s1")
    private String s1;

    /**
     * s2
     */
    @TableField(value = "s2")
    @Schema(description = "特殊检查水平s2")
    private String s2;

    /**
     * s3
     */
    @TableField(value = "s3")
    @Schema(description = "特殊检查水平s3")
    private String s3;

    /**
     * s4
     */
    @TableField(value = "s4")
    @Schema(description = "特殊检查水平s4")
    private String s4;

    /**
     * g1
     */
    @TableField(value = "g1")
    @Schema(description = "正常检查水平g1")
    private String g1;

    /**
     * g2
     */
    @TableField(value = "g2")
    @Schema(description = "正常检查水平g2")
    private String g2;

    /**
     * g3
     */
    @TableField(value = "g3")
    @Schema(description = "正常检查水平g3")
    private String g3;


}
