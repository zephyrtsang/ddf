package com.yelink.dfs.entity.product.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.constant.Constant;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;
import java.util.Optional;

/**
 * @author xuxinyu
 * @date 2025/11/4 15:05
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftUpdateAllDTO {

    @Schema(description = "工艺id")
    private Integer craftId;

    @Schema(description = "工艺编号")
    @NotBlank
    private String originCode;

    @Schema(description = "工艺版本号")
    @NotBlank
    private String craftVersion;

    @Schema(description = "类型; normal-正常，rework-返工")
    private String type;

    @Schema(description = "工艺名称")
    @NotBlank
    private String name;

    @Schema(description = "工艺描述")
    private String craftDesc;

    @Schema(description = "工艺状态; 1-创建 4-生效 5-停用 6-废弃")
    private Integer state;

    @Schema(description = "生产状态; testProduction-试产,massProduction-量产")
    private String productionState;

    @Schema(description = "物料编码。非模板必填, 为模板时无效")
    private String materialCode;

    @Schema(description = "工序控制检查")
    private Boolean procedureControllerCheck;

    @Schema(description = "编制人")
    private String editor;

    @Schema(description = "是否是模板; 默认否")
    private Boolean isTemplate;

    @Schema(description = "工艺扩展字段")
    private String extend;

    @Schema(description = "审核人")
    private String approver;

    @Schema(description = "审核人名字")
    private String approverName;

    @Schema(description = "保存为新版本")
    private Boolean saveToCopy;

    @Schema(description = "工艺路线")
    private List<CraftProcedureUpdateDTO> craftRoute;


    /**
     * 工艺模板关联的物料列表
     */
    @Schema(description = "工艺模板关联的物料列表")
    private List<String> craftTempMaterialCodes;


    public Boolean getIsTemplate() {
        return Optional.ofNullable(isTemplate).orElse(false);
    }


    public String buildUniCode() {
        return originCode + Constant.SEP
                + craftVersion + Constant.SEP
                + isTemplate;
    }

}
