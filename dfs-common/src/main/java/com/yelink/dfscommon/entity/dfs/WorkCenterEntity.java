package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.ProductionBasicUnitDTO;
import com.yelink.oplog.annotation.OpLogField;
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
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_work_center")
public class WorkCenterEntity extends Model<WorkCenterEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产基本单元类型
     */
    @Schema(description = "生产基本单元类型")
    @TableField(value = "type")
    @OpLogField(name = "生产基本单元类型", enumClass = WorkCenterTypeEnum.class)
    private String type;

    /**
     * 生产基本单元类型名称
     */
    @Schema(hidden = true)
    @TableField(exist = false)
    private String typeName;

    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码")
    @TableField(value = "code")
    @OpLogField(name = "工作中心编码")
    private String code;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @NotBlank(message = "工作中心不能为空")
    @TableField(value = "name")
    @OpLogField(name = "工作中心名称", isKey = true)
    private String name;

    /**
     * 制造单元类型id
     */
    @Schema(description = "制造单元类型id")
    @TableField(value = "line_model_id")
    private String lineModelId;

    /**
     * 设备类型id
     */
    @Schema(description = "设备类型id")
    @TableField(value = "device_model_id")
    private String deviceModelId;

    /**
     * 制造单元类型名称
     */
    @Schema(description = "制造单元类型名称")
    @TableField(value = "line_model_name")
    @OpLogField(name = "制造单元类型名称")
    private String lineModelName;

    /**
     * 设备类型名称
     */
    @Schema(hidden = true)
    @TableField(exist = false)
    @OpLogField(name = "设备类型名称")
    private String deviceModelName;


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

    @Schema(description = "厂区名称")
    @TableField(exist = false)
    @OpLogField(name = "厂区名称")
    private String aname;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    @TableField(value = "remark")
    @OpLogField(name = "备注信息")
    private String remark;

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    @TableField(value = "mag_nickname")
    @OpLogField(name = "负责人真实姓名")
    private String magNickname;

    /**
     * 负责人账号
     */
    @Schema(description = "负责人账号")
    @TableField(value = "mag_name")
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
     * 工作中心下产线的列表
     */
    @Schema(description = "工作中心下产线的列表")
    @TableField(exist = false)
    private List<Integer> productionLineIds;

    /**
     * 工作中心下产线的类型列表
     */
    @Schema(description = "工作中心下产线的类型列表")
    @TableField(exist = false)
    private List<Integer> productionLineTypeIds;

    /**
     * 工作中心下班组的列表
     */
    @Schema(description = "工作中心下班组的列表")
    @TableField(exist = false)
    private List<Integer> sysTeamIds;

    /**
     * 工作中心下设备的列表
     */
    @Schema(description = "工作中心下设备的列表")
    @TableField(exist = false)
    private List<Integer> deviceIds;

    /**
     * 关联资源设备列表
     */
    @Schema(description = "关联资源设备列表")
    @TableField(exist = false)
    private List<Integer> deviceRelevanceIds;

    /**
     * 关联资源设备类型列表
     */
    @TableField(exist = false)
    private List<Integer> deviceRelevanceTypeIds;

    /**
     * 关联资源产线列表
     */
    @Schema(description = "关联资源产线列表")
    @TableField(exist = false)
    private List<Integer> lineRelevanceIds;

    /**
     * 关联资源产线类型列表
     */
    @TableField(exist = false)
    private List<Integer> lineRelevanceTypeIds;

    /**
     * 工关联资源班组列表
     */
    @Schema(description = "工关联资源班组列表")
    @TableField(exist = false)
    private List<Integer> teamRelevanceIds;


    /**
     * 生产基本单元(用于列表展示)
     */
    @Schema(description = "生产基本单元(用于列表展示)")
    @TableField(exist = false)
    private String productionBasicUnit;


    /**
     * 关联资源(用于列表展示)
     */
    @Schema(description = "关联资源(用于列表展示)")
    @TableField(exist = false)
    private String productionResources;

    /**
     * 是否有工序
     */
    @TableField(exist = false)
    private Boolean isExistProcedure;


    /**
     * 是否有开启作业工单
     */
    @Schema(description = "是否有开启作业工单")
    @TableField(value = "is_operation")
    private Boolean isOperation;


//    /**
//     * 是否开启首检防漏检
//     */
//    @Schema(description = "是否开启首检防漏检")
//    @TableField(value = "first_inspection")
//    private Boolean firstInspection;


    /**
     * 关联资源类型
     */
    @Schema(description = "关联资源类型")
    @TableField(value = "relevance_type")
    @OpLogField(name = "关联资源类型", enumClass = WorkCenterTypeEnum.class)
    private String relevanceType;

    /**
     * 生产基本单元列表
     */
    @Schema(description = "生产基本单元列表")
    @TableField(exist = false)
    @OpLogField(name = "绑定的生产基本单元")
    private List<ProductionBasicUnitDTO> productionBasicUnitDTOList;

    @TableField(exist = false)
    @OpLogField(name = "绑定的制造单元")
    private List<com.yelink.dfscommon.entity.dfs.ProductionLineEntity> productionLineEntityList;

    @TableField(exist = false)
    @OpLogField(name = "绑定的班组")
    private List<SysTeamEntity> sysTeamEntityList;

    @TableField(exist = false)
    @OpLogField(name = "绑定的设备")
    private List<com.yelink.dfscommon.entity.dfs.DeviceEntity> deviceEntityList;

    @TableField(exist = false)
    @OpLogField(name = "绑定的关联资源设备")
    private List<com.yelink.dfscommon.entity.dfs.DeviceEntity> relevanceDeviceEntityList;

     @TableField(exist = false)
    @OpLogField(name = "绑定的关联资源制造单元")
    private List<ProductionLineEntity> relevanceProductionLineEntityList;


    @TableField(exist = false)
    @OpLogField(name = "绑定的关联资源班组")
    private List<SysTeamEntity> relevanceSysTeamEntityList;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
