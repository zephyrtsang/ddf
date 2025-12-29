package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "gridServiceImpl", method = "getDetailById", param = "gid")
@TableName("dfs_grid")
public class GridEntity extends Model<GridEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    @TableId(value = "gid", type = IdType.AUTO)
    private Integer gid;

    /**
     * 车间编码
     */
    @Schema(description = "车间编码")
    @TableField(value = "gcode")
    @OpLogField(name = "车间编码")
    private String gcode;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    @TableField(value = "cid")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    @NotNull(message = "厂区id不能为空")
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    @TableField(value = "img")
    private String img;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    @NotBlank(message = "车间名称不能为空")
    @TableField(value = "gname")
    @OpLogField(name = "车间名称", isKey = true)
    private String gname;

    /**
     * 车间地址
     */
    @Schema(description = "车间地址")
    @TableField(value = "addr")
    // @LogTag(name = "车间地址")
    @OpLogField(name = "车间地址")
    private String addr;

    /**
     * 管理范围
     */
    @Schema(description = "管理范围")
    @TableField(value = "jus_range")
    private String jusRange;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标")
    @TableField(value = "coordinate")
    private String coordinate;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    @TableField(value = "mag_nickname")
    @OpLogField(name = "负责人姓名")
    private String magNickname;

    /**
     * 负责人账号
     */
    @Schema(description = "负责人账号")
    @TableField(value = "mag_name")
    // @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "负责人账号")
    private String magName;

    /**
     * 负责人手机号码
     */
    @Schema(description = "负责人手机号码")
    @TableField(value = "mag_phone")
    @OpLogField(name = "负责人手机号码")
    private String magPhone;

    /**
     * 车间类型ID
     */
    @Schema(description = "车间类型ID")
    @TableField(value = "model_id")
    private Integer modelId;
    /**
     * 车间类型名称
     */
    @Schema(description = "车间类型名称")
    // @LogTag(name = "车间类型名称")
    @OpLogField(name = "车间类型名称")
    @TableField(exist = false)
    private Integer modelName;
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 绑定的员工id
     */
    @Schema(description = "绑定的员工id")
    @TableField(value = "employee_id")
    private String employeeId;
    /**
     * 所属厂区名字
     */
    @Schema(description = "所属厂区名字")
    @TableField(exist = false)
    private String aname;

    /**
     * 车间下产线的列表
     */
    @Schema(description = "车间下产线的列表")
    @TableField(exist = false)
    @OpLogField(name = "绑定的制造单元列表")
    private List<ProductionLineEntity> productionLines;


    /**
     * 新增关联的制造单元
     */
    @Schema(description = "新增关联的制造单元")
    @TableField(exist = false)
    private List<Integer> addLineIds;

    /**
     * 解除关联的制造单元
     */
    @Schema(description = "解除关联的制造单元")
    @TableField(exist = false)
    private List<Integer> deleteLineIds;

    @Override
    public Serializable pkVal() {
        return this.gid;
    }

}
