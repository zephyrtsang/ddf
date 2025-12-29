package com.yelink.dfs.entity.aql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * @author yangyang
 * @Date 2021-11-02 19:22
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("aql_standard")
public class AqlStandardEntity extends Model<AqlStandardEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键id")
    private Integer id;

    /**
     * 方案标准类型 0-正常 1-加严 2-放宽
     */
    @TableField(value = "type")
    @Schema(description = "方案标准类型 0-正常 1-加严 2-放宽")
    private Integer type;

    /**
     * 采样批次(1-一次 2-二次 3-多次)
     */
    @TableField(value = "batch")
    @Schema(description = "采样批次(1-一次 2-二次 3-多次)")
    private Integer batch;

    /**
     * 样本量代码
     */
    @TableField(value = "sample_code")
    @Schema(description = "样本量代码")
    private String sampleCode;

    /**
     * 样本量
     */
    @TableField(value = "sample_num")
    @Schema(description = "样本量")
    private Integer sampleNum;

    /**
     * AQL值 0.01-1000
     */
    @TableField(value = "ac_0010")
    @Schema(description = "ac_0.010")
    private Integer ac0010;
    @TableField(value = "re_0010")
    @Schema(description = "re_0.010")
    private Integer re0010;
    @TableField(value = "ac_0015")
    @Schema(description = "ac_0.015")
    private Integer ac0015;
    @TableField(value = "re_0015")
    @Schema(description = "re_0.015")
    private Integer re0015;
    @TableField(value = "ac_0025")
    @Schema(description = "ac_0.025")
    private Integer ac0025;
    @TableField(value = "re_0025")
    @Schema(description = "re_0.025")
    private Integer re0025;
    @TableField(value = "ac_0040")
    @Schema(description = "ac_0.040")
    private Integer ac0040;
    @TableField(value = "re_0040")
    @Schema(description = "re_0.040")
    private Integer re0040;
    @TableField(value = "ac_0065")
    @Schema(description = "ac_0.065")
    private Integer ac0065;
    @TableField(value = "re_0065")
    @Schema(description = "re_0.065")
    private Integer re0065;
    @TableField(value = "ac_010")
    @Schema(description = "ac_0.10")
    private Integer ac010;
    @TableField(value = "re_010")
    @Schema(description = "re_0.10")
    private Integer re010;
    @TableField(value = "ac_015")
    @Schema(description = "ac_0.15")
    private Integer ac015;
    @TableField(value = "re_015")
    @Schema(description = "re_0.15")
    private Integer re015;
    @TableField(value = "ac_025")
    @Schema(description = "ac_0.25")
    private Integer ac025;
    @TableField(value = "re_025")
    @Schema(description = "re_0.25")
    private Integer re025;
    @TableField(value = "ac_040")
    @Schema(description = "ac_0.40")
    private Integer ac040;
    @TableField(value = "re_040")
    @Schema(description = "re_0.40")
    private Integer re040;
    @TableField(value = "ac_065")
    @Schema(description = "ac_0.65")
    private Integer ac065;
    @TableField(value = "re_065")
    @Schema(description = "re_0.65")
    private Integer re065;
    @TableField(value = "ac_1")
    @Schema(description = "ac_1")
    private Integer ac1;
    @TableField(value = "re_1")
    @Schema(description = "re_1")
    private Integer re1;
    @TableField(value = "ac_105")
    @Schema(description = "ac_1.5")
    private Integer ac105;
    @TableField(value = "re_105")
    @Schema(description = "re_1.5")
    private Integer re105;
    @TableField(value = "ac_205")
    @Schema(description = "ac_2.5")
    private Integer ac205;
    @TableField(value = "re_205")
    @Schema(description = "re_2.5")
    private Integer re205;
    @TableField(value = "ac_4")
    @Schema(description = "ac_4.0")
    private Integer ac4;
    @TableField(value = "re_4")
    @Schema(description = "re_4.0")
    private Integer re4;
    @TableField(value = "ac_605")
    @Schema(description = "ac_6.5")
    private Integer ac605;
    @TableField(value = "re_605")
    @Schema(description = "re_6.5")
    private Integer re605;
    @TableField(value = "ac_10")
    @Schema(description = "ac_10")
    private Integer ac10;
    @TableField(value = "re_10")
    @Schema(description = "re_10")
    private Integer re10;
    @TableField(value = "ac_15")
    @Schema(description = "ac_15")
    private Integer ac15;
    @TableField(value = "re_15")
    @Schema(description = "re_15")
    private Integer re15;
    @TableField(value = "ac_25")
    @Schema(description = "ac_25")
    private Integer ac25;
    @TableField(value = "re_25")
    @Schema(description = "re_25")
    private Integer re25;
    @TableField(value = "ac_40")
    @Schema(description = "ac_40")
    private Integer ac40;
    @TableField(value = "re_40")
    @Schema(description = "re_40")
    private Integer re40;
    @TableField(value = "ac_65")
    @Schema(description = "ac_65")
    private Integer ac65;
    @TableField(value = "re_65")
    @Schema(description = "re_65")
    private Integer re65;
    @TableField(value = "ac_100")
    @Schema(description = "ac_100")
    private Integer ac100;
    @TableField(value = "re_100")
    @Schema(description = "re_100")
    private Integer re100;
    @TableField(value = "ac_150")
    @Schema(description = "ac_150")
    private Integer ac150;
    @TableField(value = "re_150")
    @Schema(description = "re_150")
    private Integer re150;
    @TableField(value = "ac_250")
    @Schema(description = "ac_250")
    private Integer ac250;
    @TableField(value = "re_250")
    @Schema(description = "re_250")
    private Integer re250;
    @TableField(value = "ac_400")
    @Schema(description = "ac_400")
    private Integer ac400;
    @TableField(value = "re_400")
    @Schema(description = "re_400")
    private Integer re400;
    @TableField(value = "ac_650")
    @Schema(description = "ac_650")
    private Integer ac650;
    @TableField(value = "re_650")
    @Schema(description = "re_650")
    private Integer re650;
    @TableField(value = "ac_1000")
    @Schema(description = "ac_1000")
    private Integer ac1000;
    @TableField(value = "re_1000")
    @Schema(description = "re_1000")
    private Integer re1000;


}
