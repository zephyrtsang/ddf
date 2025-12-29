package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.model.FacilitiesStateEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "facilitiesServiceImpl", method = "detail", param = "fid")
@TableName("dfs_facilities")
public class FacilitiesEntity extends Model<FacilitiesEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    @TableId(value = "fid", type = IdType.AUTO)
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @NotBlank(message = "工位名称不能为空")
    @TableField(value = "fname")
    @OpLogField(name = "工位名称", isKey = true)
    private String fname;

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
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    @TableField(value = "production_line_id")
    private Integer productionLineId;

    /**
     * 生产线分支id
     */
    @Schema(description = "生产线分支id")
    @TableField(value = "subline_id")
    private Integer sublineId;

    /**
     * 产线上顺序
     */
    @Schema(description = "产线上顺序")
    @TableField(value = "line_order")
    private Integer lineOrder;

    /**
     * 类型1编码
     */
    @Schema(description = "类型1编码")
    @TableField(value = "type_one_code")
    @OpLogField(name = "类型1编码")
    private Integer typeOneCode;

    /**
     * 类型1名称
     */
    @Schema(description = "类型1名称")
    @TableField(value = "type_one_name")
    @OpLogField(name = "类型1名称")
    private String typeOneName;

    /**
     * 类型2编码
     */
    @Schema(description = "类型2编码")
    @TableField(value = "type_two_code")
    @OpLogField(name = "类型2编码")
    private Integer typeTwoCode;

    /**
     * 类型2名称
     */
    @Schema(description = "类型2名称")
    @TableField(value = "type_two_name")
    @OpLogField(name = "类型2名称")
    private String typeTwoName;

    /**
     * 根据类型确定，生产工位状态 0-停机 1-运行中 2-暂停 3-故障
     */
    @Schema(description = "生产工位状态 0-停机 1-运行中 2-暂停 3-故障")
    @TableField(value = "state")
    @OpLogField(name = "生产工位状态", enumClass = FacilitiesStateEnum.class)
    private Integer state;

    /**
     * 是否带传感器  true false
     */
    /*@Schema(description = "是否带传感器")
    @TableField(value = "with_sensor")
    private Boolean withSensor;*/

    /**
     * 工位编号
     */
    @Schema(description = "工位编号")
    @TableField(value = "fcode")
    private String fcode;


    /**
     * 工位地址
     */
    @Schema(description = "工位地址")
    // @LogTag(name = "位置")
    @OpLogField(name = "位置")
    @TableField(value = "place")
    private String place;

    /**
     * 工位图片
     */
    @Schema(description = "工位图片")
    @TableField(value = "img")
    private String img;

    /**
     * 管理人真实姓名
     */
    @Schema(description = "管理人真实姓名")
    @TableField(value = "mag_nickname")
    @OpLogField(name = "管理人姓名")
    private String magNickname;

    /**
     * 管理人账号
     */
    @Schema(description = "管理人账号")
    @TableField(value = "mag_name")
    // @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "管理人账号")
    private String magName;

    /**
     * 管理人手机号码
     */
    @Schema(description = "管理人手机号码")
    @TableField(value = "mag_phone")
    @OpLogField(name = "管理人手机号码")
    private String magPhone;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 经纬度
     */
    @Schema(description = "经纬度")
    @TableField(value = "location")
    private Object location;

    /**
     * 工位类型id
     */
    @Schema(description = "工位类型id")
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 工位顺序(model表)
     */
    @Schema(description = "工位顺序")
    @TableField(value = "seq")
    @OpLogField(name = "工位顺序")
    private Integer seq;


    /**
     * 是否有告警
     */
    @Schema(description = "是否有告警")
    @TableField(value = "alarm")
    @OpLogField(name = "是否有告警")
    private boolean alarm;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 0-不参与产线计数
     * 1-采集器 * 1
     * 2-采集器 * 包装系数
     */
    @Schema(description = "0-不参与产线计数,1-采集器 * 1,2-采集器 * 包装系数")
    @TableField(value = "is_check")
    @OpLogField(name = "是否参与产线计数")
    private Integer isCheck;

    /**
     * 是否作为主计数工位
     */
    @Schema(description = "是否作为主计数工位")
    @TableField(value = "is_main")
    @OpLogField(name = "是否作为主计数工位")
    private Boolean isMain;

    /**
     * 是否作为不合格检测设备
     */
    @Schema(description = "是否作为不合格检测设备")
    @TableField(value = "is_defective")
    @OpLogField(name = "是否作为不合格检测设备")
    private Boolean isDefective;

    /**
     * 是否计算产线投入量
     */
    @Schema(description = "是否计算产线投入量")
    @TableField(value = "is_input")
    @OpLogField(name = "是否计算产线投入量")
    private Boolean isInput;

    /**
     * 是否支持同时采集多个工单
     *
     */
    @Schema(description = "是否支持同时采集多个工单")
    @TableField(value = "is_cal_concurrently")
    @OpLogField(name = "是否支持同时采集多个工单")
    private Boolean isCalConcurrently;


    /**
     * 条码合格状态校验
     */
    @Schema(description = "条码合格状态校验")
    @TableField(value="code_state_check")
    @OpLogField(name = "条码合格状态校验")
    private Boolean codeStateCheck;

    @Override
    public Serializable pkVal() {
        return this.fid;
    }

    /**
     * 设备列表
     */
    @Schema(description = "传感器列表")
    @TableField(exist = false)
    @OpLogField(name = "传感器列表")
    private List<SensorEntity> sensorEntities;

    /**
     * 设备列表
     */
    @Schema(description = "eui")
    @TableField(exist = false)
    private String eui;
    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称")
    @TableField(exist = false)
    private String aname;
    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    @TableField(exist = false)
    private String gname;
    /**
     * 产线编码
     */
    @Schema(description = "产线编码")
    @TableField(exist = false)
    private String productLineCode;
    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    @TableField(exist = false)
    private String linename;

    /**
     * 模型code
     */
    @Schema(description = "模型code")
    @TableField(exist = false)
    private String modelCode;

    /**
     * 并发，即同时创建同类型工位的数量
     */
    @Schema(description = "同时创建同类型工位的数量")
    @TableField(exist = false)
    private Integer count;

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
    private List<String> employeeNickname;

    /**
     * 运行时长
     */
    @Schema(description = "运行时长")
    @TableField(exist = false)
    private Long runningDuration;
    /**
     * 暂停时长
     */
    @Schema(description = "暂停时长")
    @TableField(exist = false)
    private Long pauseDuration;


    /**
     * 多个code逗号隔开
     */
    @Schema(description = "多个code逗号隔开")
    @TableField(exist = false)
    private String fcodes;

    /**
     * 质检工位选择的质检方案
     */
    @Schema(description = "质检工位选择的质检方案")
    @TableField(exist = false)
    private Integer defectSchemeId;

    /**
     * 是否为维修工位
     */
    @Schema(description = "是否为维修工位")
    @TableField(exist = false)
    private Boolean isMaintain;

    /**
     * 维修工位选择的维修方案
     */
    @Schema(description = "维修工位选择的维修方案")
    @TableField(exist = false)
    private Integer maintainSchemeId;

    /**
     * 设备列表
     */
    @Schema(description = "设备列表")
    @TableField(exist = false)
    private List<DeviceEntity> deviceList;

    /**
     * 工位员工
     */
    @Schema(description = "工位员工")
    @TableField(exist = false)
    private List<FacUserEntity> facUser;

    /**
     * 工位类型名称
     */
    @Schema(description = "工位类型名称")
    @TableField(exist = false)
    private String modelName;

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
    private String networkStatusName;

}
