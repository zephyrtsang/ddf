package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2021-03-02 14:17
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ModelEntity extends Model<ModelEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "id")
    @NotNull(message = "id不能为空", groups = {ModelEntity.Update.class})
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 类型:area、grid、line、sublime、faciliity
     */
    @Schema(description = "模型类型")
    @NotNull(message = "模型类型不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "type")
    private String type;

    /**
     * 模型名称
     */
    @Schema(description = "模型名称")
    @NotNull(message = "模型名称不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "name")
    private String name;

    /**
     * 模型图片
     */
    @Schema(description = "模型图片")
    @TableField(value = "model_img")
    private String modelImg;

    /**
     * 仿真图
     */
    @Schema(description = "仿真图")
    @TableField(value = "simulation_img")
    private String simulationImg;

    /**
     * 模型编号
     */
    @Schema(description = "模型编号")
    @NotNull(message = "模型编号不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "code")
    private String code;

    /**
     * 序号
     */
    @Schema(description = "序号")
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 父id
     */
    @Schema(description = "父id")
    @NotNull(message = "pid不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "pid")
    private Integer pid;

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    @TableField(value = "batch_number")
    private String batchNumber;

    /**
     * 理论工作效率
     */
    @Schema(description = "理论工作效率")
    @TableField(value = "theory_efficiency")
    private Double theoryEfficiency;

    /**
     * 标准工时
     */
    @Schema(description = "标准工时")
    @TableField(value = "working_hours")
    private Integer workingHours;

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
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 告警定义id
     */
    @Schema(description = "告警定义id")
    @TableField(exist = false)
    private List<String> alarmDefinitionCodes;

    /**
     *告警定义名称
     */
    @Schema(description = "告警定义名称")
    @TableField(exist = false)
    private List<String> alarmDefinitionNames;

    /**
     * 是否存在工序
     */
    @Schema(description = "是否存在工序")
    @TableField(exist = false)
    private Boolean isExistProcedure;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }
}
