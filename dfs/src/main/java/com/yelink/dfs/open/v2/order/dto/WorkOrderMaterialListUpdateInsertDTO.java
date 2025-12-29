package com.yelink.dfs.open.v2.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.unit.config.UnitFormatContainer;
import com.yelink.dfscommon.constant.ams.MaterialListStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单更新插入DTO
 *
 * 子物料处理逻辑（重要）：
 * - 支持混合操作：同一个用料清单可以同时包含更新和新增的子物料
 * - 有ID的子物料：进行更新操作，保留现有数据中未传入的字段
 * - 无ID的子物料：进行新增操作，作为新的子物料行处理
 * - 数据保护：现有子物料的未更新字段会被自动保留，避免数据丢失
 * - 重复编码：支持相同物料编码但不同SKU的子物料处理
 * - 智能匹配：通过ID或物料编码+SKU组合进行精确匹配
 *
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListUpdateInsertDTO {

    /**
     * 生产工单用料清单编号
     */
    @Schema(description = "生产工单用料清单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "生产工单用料清单编号不能为空")
    private String materialListCode;

    /**
     * 生产工单用料清单状态（1-创建 2-生效 3-完成 4-关闭 5-取消）
     */
    @Schema(description = "生产工单用料清单状态（1-创建 2-生效 3-完成 4-关闭 5-取消）")
    private Integer state;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型,不填则默认获取默认的单据类型")
    private String orderType;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型,不填则默认获取默认的业务类型")
    private String businessType;

    /**
     * 关联单据编号
     */
    @Schema(description = "关联生产工单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "关联生产工单编号不能为空")
    private String relateNumber;

    /**
     * 关联的BOM编码
     */
    @Schema(description = "关联的BOM编码")
    private String originNum;

    /**
     * 关联的BOM版本
     */
    @Schema(description = "关联的BOM版本，一定要和bom编码一起使用")
    private String bomVersion;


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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 用料清单扩展字段1
     */
    @Schema(description = "用料清单扩展字段1")
    private String materialListExtendFieldOne;

    /**
     * 用料清单扩展字段2
     */
    @Schema(description = "用料清单扩展字段2")
    private String materialListExtendFieldTwo;

    /**
     * 用料清单扩展字段3
     */
    @Schema(description = "用料清单扩展字段3")
    private String materialListExtendFieldThree;

    /**
     * 用料清单扩展字段4
     */
    @Schema(description = "用料清单扩展字段4")
    private String materialListExtendFieldFour;

    /**
     * 用料清单扩展字段5
     */
    @Schema(description = "用料清单扩展字段5")
    private String materialListExtendFieldFive;

    /**
     * 用料清单扩展字段6
     */
    @Schema(description = "用料清单扩展字段6")
    private String materialListExtendFieldSix;

    /**
     * 用料清单扩展字段7
     */
    @Schema(description = "用料清单扩展字段7")
    private String materialListExtendFieldSeven;

    /**
     * 用料清单扩展字段8
     */
    @Schema(description = "用料清单扩展字段8")
    private String materialListExtendFieldEight;

    /**
     * 用料清单扩展字段9
     */
    @Schema(description = "用料清单扩展字段9")
    private String materialListExtendFieldNine;

    /**
     * 用料清单扩展字段10
     */
    @Schema(description = "用料清单扩展字段10")
    private String materialListExtendFieldTen;

    /**
     * 关联的物料列表
     */
    @Schema(description = """
            关联的子物料列表，支持混合操作：
            - 有ID的子物料：更新现有物料，保留未传入的字段值
            - 无ID的子物料：新增物料行，生成新的物料记录
            - 支持重复物料编码：相同物料编码但不同SKU可以共存
            - 智能匹配：优先通过ID匹配，其次通过物料编码+SKU匹配
            - 数据保护：更新时自动保留现有数据中未传入的字段
            """)
    @UnitFormatContainer
    @NotEmpty(message = "子物料不能为空")
    @Valid
    private List<WorkOrderMaterialListMaterialDTO> relatedMaterialList;

}
