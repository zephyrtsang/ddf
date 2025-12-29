package com.yelink.dfs.open.v1.craft.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureRouteDTO {


    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID")
    private Integer craftId;

    /**
     * 工序ID
     */
    @Schema(description = "工序ID")
    private Integer procedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 上级工序ID
     */
    @Schema(description = "上级工序ID")
    private String supProcedureId;

    /**
     * 上级工序名称
     */
    @Schema(description = "上级工序名称")
    private String supProcedureName;

    /**
     * 是否为最后一道工序（0-否 1-是）
     */
    @Schema(description = "是否为最后一道工序（0-否 1-是）")
    private String isLastProcedure;

    /**
     * 工位类型
     */
    @Schema(description = "工位类型")
    private String facType;

    /**
     * 附件url（无用）
     */
    @Schema(description = "附件url（无用）")
    private String fileUrl;

    /**
     * 附件名称(无用)
     */
    @Schema(description = "附件名称(无用)")
    private String fileName;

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
     * 是否导入（false-否 true-是）
     *
     * @param
     * @return
     */
    @Schema(description = "是否导入（false-否 true-是）")
    private Boolean whetherImport;

    /**
     * 关联的制造单元模型ID
     */
    @Schema(description = "关联的制造单元模型ID")
    private Integer lineModelId;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
    private String lineModelName;

    /**
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否) 0：否、1：完全、2：部分")
    private Integer isSubContractingOperation;


    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     */
    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    /**
     * 工序组(使用UUID作为组标识)
     */
    @Schema(description = "工序组(使用UUID作为组标识)")
    private String craftProcedureGroup;

    /**
     * 下级工序ID
     */
    @Schema(description = "下级工序ID")
    private String nextProcedureId;

    /**
     * 下级工序名称
     */
    @Schema(description = "下级工序名称")
    private String nextProcedureName;

    /**
     * 是否维修工序(默认为否)
     */
    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    private String type;

    /**
     * 是工作中心ID
     */
    @Schema(description = "是工作中心ID")
    private Integer workCenterId;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 子节点
     *
     * @param
     * @return
     */
    @Schema(description = "子节点")
    private List<CraftProcedureEntity> children;

    /**
     * 工序编码
     */
    @Schema(description = "工序编码")
    private String procedureCode;

    /**
     * 扩展字段
     *
     * @param
     * @return
     */
    @Schema(description = "扩展字段")
    private String extend;

}
