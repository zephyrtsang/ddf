package com.yelink.dfs.open.v1.production.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.product.MaterialReplaceStrategyEnum;
import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.entity.product.vo.ReplaceSchemeRelateBomVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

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
public class ReplaceSchemeUpdateDTO extends Model<ReplaceSchemeUpdateDTO> {

    /**
     * id
     */
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "id不能为空")
    private Integer id;

    /**
     * 方案编码
     */
    @Schema(description = "方案编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "方案编码不能为空")
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "方案名称不能为空")
    private String schemeName;

    /**
     * 状态（1-创建，2-生效，3- 完成 4-关闭 5-取消）
     */
    @Schema(description = "状态（1-创建，2-生效，3- 完成 4-关闭 5-取消）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer state;

    /**
     * 替代策略（不限制：noLimit）
     */
    @Schema(description = "替代策略（不限制：noLimit）")
//    @NotBlank(message = "替代策略不能为空")
    private String replaceStrategy = MaterialReplaceStrategyEnum.MIXED_AND_BATCH_REPLACE.getCode();

    /**
     * 主物料编码
     */
    @Schema(description = "主物料编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "主物料编码不能为空")
    private String mainMaterialCode;

    /**
     * 主bom子项类型（1001-标准件）
     */
    @Schema(description = "主bom子项类型（1001-标准件）")
    private Integer mainBomType;

    /**
     * 主用量：分子
     */
    @Schema(description = "主用量：分子", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "主用量：分子不能为空")
    private Double mainMolecule;

    /**
     * 主用量：分母
     */
    @Schema(description = "主用量：分母", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "主用量：分母不能为空")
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
     * 关联的替代物料
     */
    @Schema(description = "关联的替代物料")
    @NotNull(message = "关联的替代物料不能为空")
    private List<ReplaceSchemeMaterialEntity> schemeMaterialEntities;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 替代料关联的bom
     */
    @Schema(description = "替代料关联的bom")
    private List<ReplaceSchemeRelateBomVO> replaceSchemeRelateBomVOS;

}
