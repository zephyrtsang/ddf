package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AreaEntity extends Model<AreaEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    @TableId(value = "aid", type = IdType.AUTO)
    private Integer aid;

    /**
     * 厂区编码
     */
    @Schema(description = "厂区编码")
    @TableField(value = "acode")
    private String acode;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    @NotNull(message = "单位ID不能为空")
    @TableField(value = "cid")
    private Integer cid;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    @TableField(value = "img")
    private String img;

    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称")
    @NotBlank(message = "厂区名称不能为空")
    @TableField(value = "aname")
    private String aname;

    /**
     * 厂区管理范围
     */
    @Schema(description = "厂区管理范围")
    @TableField(value = "jus_range")
    private String jusRange;

    /**
     * 厂区管理员真实姓名
     */
    @Schema(description = "厂区管理员真实姓名")
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 厂区管理员手机号码
     */
    @Schema(description = "厂区管理员手机号码")
    @TableField(value = "mag_phone")
    private String magPhone;

    /**
     * 厂区管理员账号
     */
    @Schema(description = "厂区管理员账号")
    @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @TableField(value = "mag_name")
    private String magName;

    /**
     * 厂区面积
     */
    @Schema(description = "厂区面积")
    @TableField(value = "area")
    private String area;

    /**
     * 厂区类型编码
     */
    @Schema(description = "厂区类型编码")
    @TableField(value = "area_number")
    private String areaNumber;

    /**
     * 厂区类型：居住建筑、公共建筑、工业建筑等等
     */
    @Schema(description = "厂区类型：居住建筑、公共建筑、工业建筑等等")
    @TableField(value = "area_type")
    private String areaType;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标")
    @TableField(value = "coordinate")
    private String coordinate;

    /**
     * 地址
     */
    @Schema(description = "地址")
    @TableField(value = "addr")
    @LogTag(name = "位置")
    private String addr;

    /**
     * 纬度
     */
    @Schema(description = "纬度")
    @TableField(value = "lat")
    private String lat;

    /**
     * 经度
     */
    @Schema(description = "经度")
    @TableField(value = "lng")
    private String lng;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @LogTag(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 厂区类型id
     */
    @Schema(description = "厂区类型id")
    @TableField(value = "model_id")
    private String modelId;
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

    @Override
    public Serializable pkVal() {
        return this.aid;
    }

}
