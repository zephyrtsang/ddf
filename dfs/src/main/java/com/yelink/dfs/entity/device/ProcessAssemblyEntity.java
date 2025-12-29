package com.yelink.dfs.entity.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.AppendixEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author shenzm
 * @Date 2022-09-16 09:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_process_assembly")
public class ProcessAssemblyEntity extends Model<ProcessAssemblyEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 工装表id
     */
    @Schema(description = "工装表id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工装编号
     */
    @Schema(description = "工装编号")
    @NotEmpty(message = "工装编码不能为空")
    @TableField(value = "code")
    private String code;

    /**
     * 工装名称
     */
    @Schema(description = "工装名称")
    @NotEmpty(message = "工装名称不能为空")
    @TableField(value = "name")
    private String name;

    /**
     * 工装类型id
     */
    @Schema(description = "工装类型id")
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 工装类型
     */
    @Schema(description = "工装类型")
    @NotEmpty(message = "工装类型不能为空")
    @TableField(value = "type")
    private String type;

    /**
     * 工装单位
     */
    @Schema(description = "工装单位")
    @TableField(value = "unit")
    private String unit;

    /**
     * 工装分类
     */
    @Schema(description = "工装分类")
    @TableField(value = "classification")
    private String classification;

    /**
     * 状态
     */
    @Schema(description = "状态")
    @TableField(value = "state")
    private Integer state;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;


    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    protected String createByName;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    @TableField(exist = false)
    protected String updateByName;

    /**
     * 位置
     */
    @Schema(description = "位置")
    @TableField(value = "position")
    private String position;

    /**
     * 附件集合
     */
    @Schema(description = "附件集合")
    @TableField(exist = false)
    protected List<AppendixEntity> appendixEntities;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    @Schema
    public class Insert {
    }

    @Schema
    public class Update {
    }

}
