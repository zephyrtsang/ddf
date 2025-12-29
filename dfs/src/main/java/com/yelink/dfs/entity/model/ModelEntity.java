package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.oplog.annotation.OpLogField;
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
// @LogTag(bean = "modelServiceImpl", method = "getById", param = "id")
@TableName("dfs_model")
public class ModelEntity extends Model<ModelEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "id")
    @NotNull(message = "id不能为空", groups = {ModelEntity.Update.class})
    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "id", isKey = true)
    private Integer id;

    /**
     * 类型:area、grid、line、sublime、faciliity
     */
    @Schema(description = "模型类型")
    @NotNull(message = "模型类型不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "type")
    @OpLogField(name = "模型类型", enumClass = ModelEnum.class)
    private String type;

    /**
     * 模型名称
     */
    @Schema(description = "模型名称")
    @NotNull(message = "模型名称不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "name")
    @OpLogField(name = "模型名称")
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
    @TableField(value = "code")
    @OpLogField(name = "模型编号")
    private String code;

    /**
     * 序号
     */
    @Schema(description = "序号")
    @TableField(value = "seq")
    @OpLogField(name = "序号")
    private Integer seq;

    /**
     * 父id
     */
    @Schema(description = "父id")
    @NotNull(message = "pid不能为空", groups = {ModelEntity.Insert.class})
    @TableField(value = "pid")
    private Integer pid;

    /**
     * 父节点名称
     */
    @Schema(hidden = true)
    @TableField(exist = false)
    private String pname;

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
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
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

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }
}
