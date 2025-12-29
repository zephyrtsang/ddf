package com.yelink.dfs.entity.alarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yelink.dfs.constant.alarm.AlarmDealStateEnum;
import com.yelink.dfs.constant.alarm.AlarmRecoveryTypeEnum;
import com.yelink.dfs.constant.alarm.AlarmTypesEnum;
import com.yelink.dfs.constant.target.OldTargetAlarmTypeEnum;
import com.yelink.dfs.entity.alarm.dto.AlarmDetailNameDTO;
import com.yelink.dfs.entity.alarm.dto.MaintenanceOrderDto;
import com.yelink.dfscommon.dto.AppMessageDataV2DTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.utils.NullableDouble;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY;

/**
 * @author zengzhengfu
 * @Date 2021-03-10 21:02
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_alarm")
public class AlarmEntity extends Model<AlarmEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 告警id
     */
    @TableId(value = "alarm_id", type = IdType.AUTO)
    @Schema(description = "告警ID")
    private Integer alarmId;

    /**
     * 告警聚合码：（设备的故障代码）
     */
    @TableField(value = "aggregate_code")
    @Schema(description = "告警聚合码")
    private String aggregateCode;

    /**
     * 告警编号ID
     */
    @TableField(value = "alarm_code_id")
    @Schema(description = "告警编号ID")
    @OpLogField(name = "告警编号ID", isKey = true)
    private String alarmCodeId;

    /**
     * 告警数据_json格式
     */
    @TableField(value = "alarm_value")
    @Schema(description = "告警数据_json格式")
    private String alarmValue;

    /**
     * 告警描述:设备具体告警信息描述
     */
    @TableField(value = "alarm_des")
    @Schema(description = "告警描述:设备具体告警信息描述")
    @OpLogField(name = "告警描述")
    private String alarmDes;

    /**
     * 告警时间
     */
    @TableField(value = "alarm_time")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "告警时间")
    @OpLogField(name = "告警时间")
    private Date alarmTime;

    /**
     * 告警真实时间（不显示）:可理解为告警上报到物联平台的时间
     */
    @TableField(value = "alarm_report_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "告警真实时间（不显示）:可理解为告警上报到物联平台的时间")
    private Date alarmReportTime;

    /**
     * 生产告警、安全告警、环境告警对应的码值
     */
    @TableField(value = "alarm_type_number")
    @Schema(description = "生产告警、安全告警、环境告警对应的码值")
    private String alarmTypeNumber;

    /**
     * 生产告警、安全告警、环境告警
     */
    @TableField(value = "alarm_type_name")
    @Schema(description = "生产告警、安全告警、环境告警")
    private String alarmTypeName;

    /**
     * 指标模型id（关联具体发生告警的指标）
     */
    @TableField(value = "target_model_id")
    @Schema(description = "指标模型id（关联具体发生告警的指标）")
    private Integer targetModelId;

    /**
     * 处理人姓名
     */
    @TableField(value = "deal_name")
    @Schema(description = "处理人账号")
    @OpLogField(name = "处理人账号")
    private String dealName;

    /**
     * 处理人电话
     */
    @TableField(value = "deal_phone")
    @Schema(description = "处理人电话")
    @OpLogField(name = "处理人电话")
    private String dealPhone;

    /**
     * 开始处理时间
     */
    @TableField(value = "start_deal_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "开始处理时间")
    @OpLogField(name = "开始处理时间", formatter = DateFormatter.class)
    private Date startDealTime;

    /**
     * 处理时间
     */
    @TableField(value = "deal_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "处理时间")
    @OpLogField(name = "处理时间", formatter = DateFormatter.class)
    private Date dealTime;

    /**
     * 处理描述
     */
    @TableField(value = "deal_des")
    @Schema(description = "处理描述")
    @OpLogField(name = "处理描述")
    private String dealDes;

    /**
     * 处理结果：是否误报：0 否 ，1 是误报
     */
    @TableField(value = "deal_result")
    @Schema(description = "处理结果：是否误报：0 否，1 是误报")
    @OpLogField(name = "处理结果")
    private String dealResult;

    /**
     * 处理图片
     */
    @TableField(value = "deal_img_url")
    @Schema(description = "处理图片")
    private String dealImgUrl;

    /**
     * 处理状态：0-未处理 1-处理中 2-已处理
     */
    @TableField(value = "deal_state")
    @Schema(description = "处理状态：0-未处理 1-处理中 2-已处理")
    @OpLogField(name = "处理状态", enumClass = AlarmDealStateEnum.class)
    private Integer dealState;

    /**
     * 公司id
     */
    @TableField(value = "cid")
    @Schema(description = "公司id")
    private Integer cid;

    /**
     * 公司名称
     */
    @TableField(value = "cname")
    @Schema(description = "公司名称")
    @OpLogField(name = "公司名称")
    private String cname;

    /**
     * 公司地址
     */
    @TableField(value = "caddr")
    @Schema(description = "公司地址")
    @OpLogField(name = "公司地址")
    private String caddr;

    /**
     * 公司负责人
     */
    @TableField(value = "cmag_name")
    @Schema(description = "公司负责人")
    @OpLogField(name = "公司负责人")
    private String cmagName;

    /**
     * 公司负责人真实姓名
     */
    @TableField(value = "cmag_nick_name")
    @Schema(description = "公司负责人真实姓名")
    @OpLogField(name = "公司负责人真实姓名")
    private String cmagNickName;

    /**
     * 公司负责人联系电话
     */
    @TableField(value = "cmag_phone")
    @Schema(description = "公司负责人联系电话")
    @OpLogField(name = "公司负责人联系电话")
    private String cmagPhone;

    /**
     * 厂区id
     */
    @TableField(value = "aid")
    @Schema(description = "厂区id")
    private Integer aid;

    /**
     * 厂区编号
     */
    @TableField(value = "acode")
    @Schema(description = "厂区编号")
    @OpLogField(name = "厂区编号")
    private String acode;

    /**
     * 厂区名称
     */
    @TableField(value = "aname")
    @Schema(description = "厂区名称")
    @OpLogField(name = "厂区名称")
    private String aname;

    /**
     * 厂区地址
     */
    @TableField(value = "aaddr")
    @Schema(description = "厂区地址")
    @OpLogField(name = "厂区地址")
    private String aaddr;

    /**
     * 厂区负责人
     */
    @TableField(value = "amag_name")
    @Schema(description = "厂区负责人")
    @OpLogField(name = "厂区负责人")
    private String amagName;

    /**
     * 厂区负责人真实姓名
     */
    @TableField(value = "amag_nick_name")
    @Schema(description = "厂区负责人真实姓名")
    @OpLogField(name = "厂区负责人真实姓名")
    private String amagNickName;

    /**
     * 厂区负责人联系方式
     */
    @TableField(value = "amag_phone")
    @Schema(description = "厂区负责人联系方式")
    @OpLogField(name = "厂区负责人联系方式")
    private String amagPhone;

    /**
     * 车间id
     */
    @TableField(value = "gid")
    @Schema(description = "车间id")
    private Integer gid;

    /**
     * 车间编码
     */
    @TableField(value = "gcode")
    @Schema(description = "车间编码")
    private String gcode;

    /**
     * 车间名称
     */
    @TableField(value = "gname")
    @Schema(description = "车间名称")
    @OpLogField(name = "车间名称")
    private String gname;

    /**
     * 车间地址
     */
    @TableField(value = "gaddr")
    @Schema(description = "车间地址")
    @OpLogField(name = "车间地址")
    private String gaddr;

    /**
     * 车间负责人员姓名
     */
    @TableField(value = "gmag_name")
    @Schema(description = "车间负责人员姓名")
    private String gmagName;

    /**
     * 车间负责人员真实姓名
     */
    @TableField(value = "gmag_nick_name")
    @Schema(description = "车间负责人员真实姓名")
    @OpLogField(name = "车间负责人员真实姓名")
    private String gmagNickName;

    /**
     * 车间负责人手机号码
     */
    @TableField(value = "gmag_phone")
    @Schema(description = "车间负责人手机号码")
    @OpLogField(name = "车间负责人手机号码")
    private String gmagPhone;

    /**
     * 产线id
     */
    @TableField(value = "production_line_id")
    @Schema(description = "产线id")
    private Integer productionLineId;

    /**
     * 产线编号
     */
    @TableField(value = "production_line_code")
    @Schema(description = "产线编号")
    @OpLogField(name = "产线编号")
    private String productionLineCode;

    /**
     * 产线名称
     */
    @TableField(value = "production_line_name")
    @Schema(description = "产线名称")
    @OpLogField(name = "产线名称")
    private String productionLineName;

    /**
     * 产线位置
     */
    @TableField(value = "production_line_place")
    @Schema(description = "产线位置")
    @OpLogField(name = "产线位置")
    private String productionLinePlace;

    /**
     * 产线负责人
     */
    @TableField(value = "production_line_mag_name")
    @Schema(description = "产线负责人")
    private String productionLineMagName;

    /**
     * 产线负责人姓名
     */
    @TableField(value = "production_line_mag_nick_name")
    @Schema(description = "产线负责人姓名")
    @OpLogField(name = "产线负责人姓名")
    private String productionLineMagNickName;

    /**
     * 产线负责人手机号码
     */
    @TableField(value = "production_line_mag_phone")
    @Schema(description = "产线负责人手机号码")
    @OpLogField(name = "产线负责人手机号码")
    private String productionLineMagPhone;

    /**
     * 产线分支id
     */
    @TableField(value = "subline_id")
    @Schema(description = "产线分支id")
    private Integer sublineId;

    /**
     * 产线分支名称
     */
    @TableField(value = "subline_name")
    @Schema(description = "产线分支名称")
    private String sublineName;

    /**
     * 设施id
     */
    @TableField(value = "fid")
    @Schema(description = "设施id")
    private Integer fid;

    /**
     * 设施编号
     */
    @TableField(value = "fcode")
    @Schema(description = "设施编号")
    @OpLogField(name = "设施编号")
    private String fcode;

    /**
     * 设施名称
     */
    @TableField(value = "fname")
    @Schema(description = "设施名称")
    @OpLogField(name = "设施名称")
    private String fname;

    /**
     * 设施纬度
     */
    @TableField(value = "flat")
    @Schema(description = "设施纬度")
    private String flat;

    /**
     * 设施经度
     */
    @TableField(value = "flng")
    @Schema(description = "设施经度")
    private String flng;

    /**
     * 设施地址
     */
    @TableField(value = "faddr")
    @Schema(description = "设施地址")
    private String faddr;

    /**
     * 设施图片
     */
    @TableField(value = "fimg_url")
    @Schema(description = "设施图片")
    private String fimgUrl;

    /**
     * 设施负责人账号
     */
    @TableField(value = "fmag_name")
    @Schema(description = "设施负责人账号")
    private String fmagName;

    /**
     * 设施负责人姓名
     */
    @TableField(value = "fmag_nick_name")
    @Schema(description = "设施负责人姓名")
    @OpLogField(name = "设施负责人姓名")
    private String fmagNickName;

    /**
     * 设施负责人手机号码
     */
    @TableField(value = "fmag_phone")
    @Schema(description = "设施负责人手机号码")
    @OpLogField(name = "设施负责人手机号码")
    private String fmagPhone;

    /**
     * 采集器eui
     */
    @TableField(value = "eui")
    @Schema(description = "采集器eui")
    @OpLogField(name = "采集器eui")
    private String eui;

    /**
     * 采集器类型
     */
    @TableField(value = "stype")
    @Schema(description = "采集器类型")
    @OpLogField(name = "采集器类型")
    private Integer stype;

    /**
     * 采集器类型名称
     */
    @TableField(value = "stype_name")
    @Schema(description = "采集器类型名称")
    @OpLogField(name = "采集器类型名称")
    private String stypeName;

    /**
     * 采集器名称
     */
    @TableField(value = "sname")
    @Schema(description = "采集器名称")
    @OpLogField(name = "采集器名称")
    private String sname;

    /**
     * 采集器纬度
     */
    @TableField(value = "slat")
    @Schema(description = "采集器纬度")
    private String slat;

    /**
     * 采集器经度
     */
    @TableField(value = "slng")
    @Schema(description = "采集器经度")
    private String slng;

    /**
     * 采集器海拔
     */
    @TableField(value = "salt")
    @Schema(description = "采集器海拔")
    private String salt;

    /**
     * 采集器告警时阈值
     */
    @TableField(value = "salarm_threshold")
    @Schema(description = "采集器告警时阈值")
    private String salarmThreshold;

    /**
     * 采集器位置
     */
    @TableField(value = "saddr")
    @Schema(description = "采集器位置")
    private String saddr;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 告警级别
     */
    @TableField(value = "alarm_level")
    @Schema(description = "告警级别")
    private String alarmLevel;

    /**
     * 告警级别名称
     */
    @TableField(value = "alarm_level_name")
    @Schema(description = "告警级别名称")
    @OpLogField(name = "告警级别名称")
    private String alarmLevelName;

    /**
     * 告警建议（id）
     */
    @TableField(value = "alarm_advice")
    @Schema(description = "告警建议（id）")
    private String alarmAdvice;

    /**
     * 告警建议描述
     */
    @TableField(value = "alarm_advice_des")
    @Schema(description = "告警建议描述")
    @OpLogField(name = "告警建议描述")
    private String alarmAdviceDes;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    @Schema(description = "指标名")
    @OpLogField(name = "指标名")
    private String targetName;

    /**
     * 指标中文名称
     */
    @TableField(value = "target_cnname")
    @Schema(description = "指标中文名称")
    @OpLogField(name = "指标中文名称")
    private String targetCnname;

    /**
     * 模型类型,标明是什么模型的实例发生告警.AREA,CENTER,LINE,SUBLINE,FACILITY,DEVICE,SENSOR
     */
    @TableField(value = "model_type")
    @Schema(description = "模型类型")
    @OpLogField(name = "模型类型")
    private String modelType;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    @Schema(description = "设备id")
    private Integer deviceId;

    /**
     * 设备编号
     */
    @TableField(value = "device_code")
    @Schema(description = "设备编号")
    @OpLogField(name = "设备编号")
    private String deviceCode;

    /**
     * 设备名称
     */
    @TableField(value = "device_name")
    @Schema(description = "设备名称")
    @OpLogField(name = "设备名称")
    private String deviceName;
    /**
     * 设备类型编号
     */
    @TableField(exist = false)
    @Schema(description = "设备类型编号")
    private String deviceTypeCode;

    /**
     * 设备地址
     */
    @TableField(value = "device_place")
    @Schema(description = "设备地址")
    private String devicePlace;

    /**
     * 设备负责人账号
     */
    @TableField(value = "device_mag_name")
    @Schema(description = "设备负责人账号")
    private String deviceMagName;

    /**
     * 设备负责人姓名
     */
    @TableField(value = "device_mag_nick_name")
    @Schema(description = "设备负责人姓名")
    @OpLogField(name = "设备负责人姓名")
    private String deviceMagNickName;

    /**
     * 设备负责人账号
     */
    @TableField(value = "device_mag_phone")
    @Schema(description = "设备负责人账号")
    @OpLogField(name = "设备负责人账号")
    private String deviceMagPhone;

    /**
     * 告警添加类型（auto-自动 manual-手动）
     */
    @TableField(value = "alarm_add_type")
    @Schema(description = "告警添加类型")
    private String alarmAddType;

    /**
     * 告警累计时间
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @Schema(description = "告警累计时间")
    private String totalTime;

    /**
     * 处理状态的名称
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @Schema(description = "处理状态名称")
    private String dealStateName;

    /**
     * 图片URL
     *
     * @param
     * @return
     */
    @TableField(value = "photo_url")
    @Schema(description = "图片URL")
    private String photoUrl;

    /**
     * 告警分类（deviceAlarm-设备告警， sysAlarm-系统告警）
     */
    @TableField(value = "alarm_classify_id")
    @Schema(description = "告警分类id")
    private Integer alarmClassifyId;

    /**
     * 告警分类编码
     *
     * @param
     * @return
     */
    @TableField(value = "alarm_classify_code")
    @Schema(description = "告警分类编码")
    @OpLogField(name = "告警分类编码")
    private String alarmClassifyCode;

    /**
     * 告警分类（deviceAlarm-设备告警， sysAlarm-系统告警）
     */
    @TableField(value = "alarm_classify_name")
    @Schema(description = "告警分类")
    @OpLogField(name = "告警分类")
    private String alarmClassifyName;
    /**
     * 告警详情
     */
    @TableField(value = "alarm_detail")
    @Schema(description = "告警详情")
    @OpLogField(name = "告警详情")
    private String alarmDetail;
    /**
     * 告警信息
     */
    @TableField(value = "alarm_info")
    @Schema(description = "告警信息")
    @OpLogField(name = "告警信息")
    private String alarmInfo;

    /**
     * 告警详情列表
     */
    @TableField(exist = false)
    @Schema(description = "告警详情列表")
    private List<AlarmDetailNameDTO> alarmDetailDTOList;
    /**
     * 详情页面相关信息
     */
    @TableField(exist = false)
    @Schema(description = "详情页面相关信息")
    private Map<String, String> alarmDetailMap;

    /**
     * 告警类型 faultAlarm-故障告警 recoveryAlarm-恢复告警
     */
    @TableField(value = "alarm_type")
    @Schema(description = "告警类型")
    @OpLogField(name = "告警类型", enumClass = AlarmTypesEnum.class)
    private String alarmType;
    /**
     * 告警恢复人
     */
    @TableField(value = "alarm_recovery_username")
    @Schema(description = "告警恢复人")
    @OpLogField(name = "告警恢复人")
    private String alarmRecoveryUsername;
    /**
     * 告警恢复人中文姓名
     */
    @TableField(exist = false)
    @Schema(description = "告警恢复人中文姓名")
    @OpLogField(name = "告警恢复人中文姓名")
    private String alarmRecoveryNickName;
    /**
     * 告警恢复时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "alarm_recovery_time")
    @Schema(description = "告警恢复时间")
    @OpLogField(name = "告警恢复时间", formatter = DateFormatter.class)
    private Date alarmRecoveryTime;
    /**
     * 告警恢复类型manualRecovery-手动恢复 autoRecovery-自动恢复
     */
    @TableField(value = "alarm_recovery_type")
    @Schema(description = "告警恢复类型")
    @OpLogField(name = "告警恢复类型", enumClass = AlarmRecoveryTypeEnum.class)
    private String alarmRecoveryType;

    /**
     * 告警恢复类型名称
     */
    @TableField(exist = false)
    @Schema(description = "告警恢复类型名称")
    @OpLogField(name = "告警恢复类型名称")
    private String alarmRecoveryTypeName;


    /**
     * 告警更改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "alarm_update_time")
    @Schema(description = "告警更改时间")
    @OpLogField(name = "告警更改时间", formatter = DateFormatter.class)
    private Date alarmUpdateTime;
    /**
     * 告警定义id
     */
    @TableField(value = "alarm_definition_code")
    @Schema(description = "告警定义id")
    private String alarmDefinitionCode;
    /**
     * 告警上报人员
     */
    @TableField(value = "alarm_report_personnel")
    @Schema(description = "告警上报人员")
    @OpLogField(name = "告警上报人员")
    private String alarmReportPersonnel;
    /**
     * 告警上报人员
     */
    @TableField(exist = false)
    @Schema(description = "告警上报人员名称")
    private String alarmReportPersonnelNickName;

    /**
     * 处理人中文姓名
     */
    @TableField(exist = false)
    @Schema(description = "处理人中文姓名")
    private String dealNickName;

    /**
     * 告警持续时长
     */
    @TableField(exist = false)
    @Schema(description = "告警持续时长")
    private String duration;
    /**
     * 工单id
     */
    @TableField(exist = false)
    @Schema(description = "工单id")
    private Integer workOrderId;
    /**
     * 工单编号
     */
    @TableField(value = "work_order_number")
    @Schema(description = "工单编号")
    private String workOrderNumber;
    /**
     * 上次告警升级时间
     */
    @TableField(value = "last_upgrade_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "上次告警升级时间")
    private Date lastUpgradeTime;
    /**
     * 备注
     */
    @TableField(exist = false)
    @Schema(description = "备注")
    private String remark;

    /**
     * 维修工单
     */
    @TableField(exist = false)
    @Schema(description = "维修工单")
    private MaintenanceOrderDto maintenanceOrder;

    /**
     * 告警类型 faultAlarm-故障告警 recoveryAlarm-恢复告警
     */
    @TableField(exist = false)
    @Schema(description = "告警类型编号")
    private String alarmTypeCode;

    /**
     * 告警添加类型（auto-自动 manual-手动）
     */
    @TableField(exist = false)
    @Schema(description = "告警添加类型（auto-自动 manual-手动）")
    private String alarmAddTypeName;

    @TableField(exist = false)
    @Schema(description = "自定义的异常信息", accessMode = READ_ONLY)
    private String abnormalInformation;

    /**
     * 告警定义
     */
    @Schema(description = "告警定义")
    @TableField(exist = false)
    private AlarmDefinitionEntity alarmDefinitionEntity;

    /**
     * 告警说明
     */
    @TableField(value = "alarm_explain")
    @Schema(description = "告警说明")
    private String alarmExplain;

    /**
     * 负责人
     */
    @TableField(value = "principal")
    @Schema(description = "负责人")
    private String principal;

    /**
     * 影响工时(unit: h)
     */
    @TableField(value = "influence_work_hour")
    @Schema(description = "影响工时(unit: h)")
    private Double influenceWorkHour;

    /**
     * 是否停线
     */
    @TableField(value = "is_stop_line")
    @Schema(description = "是否停线")
    private Boolean isStopLine;

    /**
     * 改善措施
     */
    @TableField(value = "improvement_measure")
    @Schema(description = "改善措施")
    private String improvementMeasure;

    /**
     * 附件
     */
    @TableField(exist = false)
    @Schema(description = "附件")
    private List<AppendixEntity> appendixEntities;

    @Schema(description = "生产订单号")
    @TableField(exist = false)
    private String productOrderNumber;

    @Schema(description = "工作中心id")
    @TableField(exist = false)
    private Integer workCenterId;

    @Schema(description = "工作中心")
    @TableField(exist = false)
    private String workCenterName;

    @Schema(description = "工序 (多个','分隔)")
    @TableField(exist = false)
    private String procedureName;

    @Schema(description = "班组id")
    @TableField(exist = false)
    private String teamId;

    @Schema(description = "班组")
    @TableField(exist = false)
    private String teamName;

    @Schema(description = "告警扩展字段1")
    @TableField(value = "alarm_extend_field_one")
    private String alarmExtendFieldOne;

    @Schema(description = "告警扩展字段2")
    @TableField(value = "alarm_extend_field_two")
    private String alarmExtendFieldTwo;

    @Schema(description = "告警扩展字段3")
    @TableField(value = "alarm_extend_field_three")
    private String alarmExtendFieldThree;

    @Schema(description = "告警扩展字段4")
    @TableField(value = "alarm_extend_field_four")
    private String alarmExtendFieldFour;

    @Schema(description = "上级通知人")
    @TableField(value = "higher_notification")
    private String higherNotification;
    @Schema(description = "上级通知人昵称")
    @TableField(exist = false)
    private String higherNotificationNick;

    /**
     * 消息的业务主体
     * <p>不填则按服务号对应的小程序为主体</p>
     */
    @Schema(description = "消息的业务主体，不填则默认告警列表")
    @TableField(exist = false)
    @JsonIgnore
    private AppMessageDataV2DTO businessPrincipal ;
    /**
     * 下方用于跳转其他小程序的链接
     */
    @Schema(description = "下方用于跳转其他小程序的链接")
    @TableField(exist = false)
    @JsonIgnore
    private List<AppMessageDataV2DTO> apps ;

    /**
     * 下方是否隐藏默认app跳转（告警处理、告警列表）
     */
    @Schema(description = "下方是否隐藏默认app跳转（告警处理、告警列表）")
    @TableField(exist = false)
    @JsonIgnore
    private Boolean hideDefaultApps ;

    @Override
    public Serializable pkVal() {
        return this.alarmId;
    }

    /**
     * 获取处理时长： 处理中 -> 处理完成（未完成按当前时间）
     * @return 时长（unit:h）
     */
    public Double getDealDurationH() {
        Date start = startDealTime;
        Date end = Optional.ofNullable(dealTime).orElse(new Date());
        return getDurationH(start, end);
    }
    public Double getDealDurationM() {
        Date start = startDealTime;
        Date end = Optional.ofNullable(dealTime).orElse(new Date());
        return getDurationM(start, end);
    }
    /**
     * 告警发生时长： 创建 -> 已恢复（未完成按当前时间）
     * @return 时长（unit:h）
     */
    public Double getOccurDurationH() {
        Date start = Optional.ofNullable(alarmTime).orElse(createTime);
        Date end = Optional.ofNullable(alarmRecoveryTime).orElse(new Date());
        return getDurationH(start, end);
    }
    public Double getOccurDurationM() {
        Date start = Optional.ofNullable(alarmTime).orElse(createTime);
        Date end = Optional.ofNullable(alarmRecoveryTime).orElse(new Date());
        return getDurationM(start, end);
    }
    /**
     * 告警响应时长： 创建 -> 处理中（未处理按当前时间）
     * @return 时长（unit:h）
     */
    public Double getResponseDurationH() {
        Date start = Optional.ofNullable(alarmTime).orElse(createTime);
        Date end = Optional.ofNullable(alarmRecoveryTime).orElse(new Date());
        return getDurationH(start, end);
    }

    private Double getDurationH(Date start, Date end) {
        if(start == null || end == null) {
            return null;
        }
        if(start.after(end)) {
            return 0d;
        }
        return NullableDouble.of(end.getTime() - start.getTime()).div(1000 * 60 * 60).scale(2).cal(0);
    }
    private Double getDurationM(Date start, Date end) {
        if(start == null || end == null) {
            return null;
        }
        if(start.after(end)) {
            return 0d;
        }
        return NullableDouble.of(end.getTime() - start.getTime()).div(1000 * 60).scale(2).cal(0);
    }

    public interface Insert {
    }

}
