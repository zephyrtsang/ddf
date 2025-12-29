package com.yelink.dfs.open.v1.production.dto;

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
 * 物料替代方案
 *
 * @author zhuangwq
 * @Date 2022-12-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ReplaceSchemeReturnDTO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * 方案编码
     */
    @Schema(description = "方案编码")
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    private String schemeName;

    /**
     * 替代策略（不限制：noLimit）
     */
    @Schema(description = "替代策略（不限制：noLimit）")
    private String replaceStrategy;

    /**
     * 主物料编码
     */
    @Schema(description = "主物料编码")
    private String mainMaterialCode;

    /**
     * 主bom子项类型（1001-标准件）
     */
    @Schema(description = "主bom子项类型（1001-标准件）")
    private Integer mainBomType;

    /**
     * 主用量：分子
     */
    @Schema(description = "主用量：分子")
    private Double mainMolecule;

    /**
     * 主用量：分母
     */
    @Schema(description = "主用量：分母")
    private Double mainDenominator;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 方案备注
     * @param
     * @return
     */
    @Schema(description = "方案备注")
    private String remark;

    public interface Insert {
    }

    public interface Update {
    }

}
