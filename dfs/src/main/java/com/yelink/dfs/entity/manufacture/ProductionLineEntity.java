package com.yelink.dfs.entity.manufacture;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.model.ProductionLineStateEnum;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.LineFileEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
// @LogTag(bean = "productionLineServiceImpl", method = "detail", param = "productionLineId")
@TableName("dfs_production_line")
public class ProductionLineEntity extends Model<ProductionLineEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    @TableId(value = "production_line_id", type = IdType.AUTO)
    private Integer productionLineId;

    /**
     * 生产线编号
     */
    @Schema(description = "生产线编号")
    @TableField(value = "production_line_code")
    @OpLogField(name = "制造单元编码")
    private String productionLineCode;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 工作中心id
     */
    @Schema(description = "工作中心id")
    @TableField(value = "work_center_id")
    private Integer workCenterId;


    /**
     * 产线类型ID
     */
    @Schema(description = "产线类型ID")
    @TableField(value = "model_id")
    private Integer modelId;
    /**
     * 默认设施id
     */
    @Schema(description = "默认设施id")
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @NotBlank(message = "产线名称不能为空")
    @TableField(value = "name")
    @OpLogField(name = "制造单元名称", isKey = true)
    private String name;

    /**
     * 位置
     */
    @Schema(description = "位置")
    // @LogTag(name = "位置")
    @OpLogField(name = "位置")
    @TableField(value = "place")
    private String place;

    /**
     * 计划id，表示当前执行的计划
     */
    @Schema(description = "计划id")
    @TableField(value = "schedule_id")
    private Integer scheduleId;

    /**
     * 状态 1-生产中 2-暂停生产 3-闲置
     */
    @Schema(description = "状态 1-生产中 2-暂停生产 3-闲置")
    @TableField(value = "state")
    @OpLogField(name = "状态", enumClass = ProductionLineStateEnum.class)
    private Integer state;

    /**
     * 负责人账户
     */
    @Schema(description = "负责人账户")
    @TableField(value = "mag_name")
    // @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "负责人")
    private String magName;

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    @TableField(value = "mag_nickname")
    @OpLogField(name = "负责人姓名")
    private String magNickname;

    /**
     * 负责人电话
     */
    @Schema(description = "负责人电话")
    @TableField(value = "mag_phone")
    @OpLogField(name = "负责人电话")
    private String magPhone;

    /**
     * 是否有效
     */
    @Schema(description = "是否有效")
    @TableField(value = "active")
    @OpLogField(name = "是否有效")
    private Boolean active;

    /**
     * 绑定的员工账号
     */
    @Schema(description = "绑定的员工账号")
    @TableField(exist = false)
    private List<String> employeeName;

    /**
     * 绑定的员工中文名
     */
    @Schema(description = "绑定的员工中文名")
    @TableField(exist = false)
    // @LogTag(name = "员工")
    @OpLogField(name = "绑定的员工")
    private List<String> employeeNickname;

    /**
     * 出勤人数
     */
    @Schema(description = "出勤人数")
    @TableField(value = "attendance")
    @OpLogField(name = "出勤人数")
    private Integer attendance;

    /**
     * 是否计算oee
     */
    @Schema(description = "是否计算oee")
    @TableField(value = "is_cal_oee")
    @OpLogField(name = "是否计算oee")
    private Boolean isCalOee;

    @Schema(description = "是否计算节拍")
    @TableField(value = "is_cal_beat")
    @OpLogField(name = "是否计算节拍")
    private Boolean isCalBeat;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 工位列表
     */
    @Schema(description = "工位列表")
    @TableField(exist = false)
    @OpLogField(name = "工位列表")
    private List<FacilitiesEntity> facilities = new ArrayList<>();

    /**
     * 产线附件地址列表
     */
    @Schema(description = "产线附件地址列表")
    @TableField(exist = false)
    @OpLogField(name = "附件地址列表")
    private List<LineFileEntity> lineFileUrlList;

    /**
     * 正在投产工单
     */
    @Schema(description = "正在投产工单")
    @TableField(exist = false)
    @OpLogField(name = "正在投产工单")
    private List<String> producingWorkOrderList;

    @Override
    public Serializable pkVal() {
        return this.productionLineId;
    }

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    @TableField(exist = false)
    @OpLogField(name = "车间名称")
    public String gname;
    /**
     * 制造单元类型名称
     */
    @Schema(description = "制造单元类型名称")
    @TableField(exist = false)
    @OpLogField(name = "制造单元类型")
    public String modelName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(exist = false)
    @OpLogField(name = "工作中心名称")
    private String workCenterName;

    /**
     * 是否自动完工
     */
    @Schema(description = "是否自动完工")
    @TableField(value = "is_auto_completed")
    @OpLogField(name = "是否自动完工")
    private Boolean isAutoCompleted;


    /**
     * 排程时间
     */
    @Schema(description = "排程时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "schedule_date")
    @OpLogField(name = "排程时间")
    private Date scheduleDate;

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
     * 是否为权限隔离的生产基本单元
     */
    @Schema(description = "是否为权限隔离的生产基本单元")
    @TableField(exist = false)
    private Boolean isIsolateProductBasicUnit;

}
