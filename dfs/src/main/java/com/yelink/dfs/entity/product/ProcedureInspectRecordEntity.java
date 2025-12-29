package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 工序检验记录表
 *
 * @author zhuangweiqin
 * @Date 2024-01-10 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspect_record")
public class ProcedureInspectRecordEntity extends Model<ProcedureInspectRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录号
     */
    @Schema(description = "记录号")
    @TableField(value = "record_code")
    private String recordCode;

    /**
     * 流水号
     */
    @Schema(description = "流水号")
    @TableField(value = "flow_code")
    private String flowCode;

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 生产基本单元名称
     */
    @TableField(exist = false)
    private String productionBasicUnitName;

    /**
     * 工单对象
     */
    @TableField(exist = false)
    private WorkOrderEntity workOrderEntity;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工序名称
     */
    @TableField(exist = false)
    private String procedureName;

    /**
     * 检验代号
     */
    @Schema(description = "检验代号")
    @TableField(value = "inspect_code")
    private String inspectCode;

    /**
     * 检验项对象
     */
    @TableField(exist = false)
    private ProcedureInspectRecordInspectionEntity inspectionEntity;

    /**
     * 检验实际值
     */
    @Schema(description = "检验实际值")
    @TableField(value = "inspect_value")
    private String inspectValue;

    /**
     * 样次号
     */
    @Schema(description = "样次号")
    @TableField(value = "sample_number")
    private Integer sampleNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料对象
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    @TableField(value = "reporter")
    private String reporter;

    /**
     * 上报人名称
     */
    @Schema(description = "上报人名称")
    @TableField(exist = false)
    private String reporterName;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_time")
    private Date reportTime;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
