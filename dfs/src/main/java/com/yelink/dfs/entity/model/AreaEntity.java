package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
// @LogTag(bean = "areaServiceImpl", method = "detail", param = "aid")
@TableName("dfs_area")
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
    @OpLogField(name = "厂区编码")
    private String acode;

    /**
     * 公司id
     */
    @Schema(description = "公司id")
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
    @OpLogField(name = "厂区名称", isKey = true)
    private String aname;

    /**
     * 厂区管理范围
     */
    @Schema(description = "厂区管理范围")
    @TableField(value = "jus_range")
    @OpLogField(name = "厂区管理范围")
    private String jusRange;

    /**
     * 厂区管理员真实姓名
     */
    @Schema(description = "厂区管理员真实姓名")
    @TableField(value = "mag_nickname")
    @OpLogField(name = "管理员姓名")
    private String magNickname;

    /**
     * 厂区管理员手机号码
     */
    @Schema(description = "厂区管理员手机号码")
    @TableField(value = "mag_phone")
    @OpLogField(name = "负责人手机号")
    private String magPhone;

    /**
     * 厂区管理员账号
     */
    @Schema(description = "厂区管理员账号")
    // @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "负责人")
    @TableField(value = "mag_name")
    private String magName;

    /**
     * 厂区面积
     */
    @Schema(description = "厂区面积")
    @TableField(value = "area")
    @OpLogField(name = "厂区面积")
    private String area;

    /**
     * 厂区类型编码
     */
    @Schema(description = "厂区类型编码")
    @TableField(value = "area_number")
    @OpLogField(name = "厂区类型编码")
    private String areaNumber;

    /**
     * 厂区类型：居住建筑、公共建筑、工业建筑等等
     */
    @Schema(description = "厂区类型：居住建筑、公共建筑、工业建筑等等")
    @TableField(value = "area_type")
    @OpLogField(name = "厂区类型")
    private String areaType;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标")
    @TableField(value = "coordinate")
    @OpLogField(name = "网格坐标")
    private String coordinate;

    /**
     * 地址
     */
    @Schema(description = "地址")
    @TableField(value = "addr")
    // @LogTag(name = "位置")
    @OpLogField(name = "位置")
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
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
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

    /**
     * 控制校验级别：1-强、2-弱
     */
    @Schema(description = "控制校验级别：1-强、2-弱")
    @TableField(value = "network_status")
    private Integer networkStatus;

    /**
     * 控制校验级别名称
     */
    @Schema(description = "控制校验级别：1-强、2-弱")
    @TableField(exist = false)
    @OpLogField(name = "控制校验级别")
    private String networkStatusName;

    /**
     * 上料防错类型
     */
    @Schema(description = "上料防错类型")
    @TableField(value = "material_check_type")
    private String materialCheckType;

    /**
     * 上料防错类型名称
     */
    @Schema(description = "上料防错类型名称")
    @TableField(exist = false)
    @OpLogField(name = "上料防错类型")
    private String materialCheckTypeName;

    /**
     * 是否更新产线上料防错类型
     */
    @Schema(description = "是否更新产线上料防错类型")
    @TableField(exist = false)
    @OpLogField(name = "是否更新产线上料防错类型")
    private Boolean updateLineCheckType;

    @Override
    public Serializable pkVal() {
        return this.aid;
    }

}
