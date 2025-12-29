package com.yelink.dfs.entity.target;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.common.ApiTransFormVO;
import com.yelink.dfs.entity.sys.dto.TableCreateOrUpdateDTO;
import com.yelink.dfs.open.v1.device.dto.IotDeviceFunctionDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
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
import java.util.Map;


/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "targetModelServiceImpl", method = "getEntityById", param = "id")
@TableName("dfs_target_model")
public class TargetModelEntity extends Model<TargetModelEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 指标名
     */
    @NotBlank(message = "未指定指标")
    @TableField(value = "target_name")
    @OpLogField(name = "指标名")
    private String targetName;

    /**
     * 指标中文名
     */
    @TableField(value = "target_cnname")
    @OpLogField(name = "指标中文名")
    private String targetCnname;

    /**
     * 模型id
     */
    @NotNull(message = "未指定类型")
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 方法名
     */
    @NotBlank(message = "未指定方法")
    @TableField(value = "method_name")
    private String methodName;

    /**
     * 方法中文名
     */
    @NotBlank(message = "未指定方法")
    @TableField(value = "method_cname")
    // @LogTag(name = "方法名")
    @OpLogField(name = "方法名")
    private String methodCname;

    /**
     * 单选：0，多选：1
     */
    @TableField(value = "multiple_choice")
    private Integer multipleChoice;

    /**
     * 采集频率
     */
    @TableField(value = "frequency")
    // @LogTag(name = "采集周期")
    @OpLogField(name = "采集周期")
    private Integer frequency;

    /**
     * 频率单位
     */
    @TableField(value = "unit")
    @OpLogField(name = "频率单位")
    private String unit;

    /**
     * 告警级别
     */
    @TableField(value = "alarm_level")
    @OpLogField(name = "告警级别")
    private String alarmLevel;

    /**
     * 告警类型
     */
    @TableField(value = "alarm_type")
    @OpLogField(name = "告警类型")
    private String alarmType;

    /**
     * 告警描述
     */
    @TableField(value = "alarm_des")
    // @LogTag(name = "告警描述")
    @OpLogField(name = "告警描述")
    private String alarmDes;

    /**
     * 告警建议
     */
    @TableField(value = "alarm_advice")
    @OpLogField(name = "告警建议")
    private String alarmAdvice;

    /**
     * 告警配置
     */
    @TableField(value = "alarm_config")
    @OpLogField(name = "告警配置")
    private String alarmConfig;

    /**
     * 告警条件
     */
    @TableField(exist = false)
    private String alarmCondition;


    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;
    /**
     * 是否需要阈值设置
     */
    @TableField(value = "is_threshold_setting")
    private String isThresholdSetting;

    /**
     * 显示类型（1-APP 2-Web 3-APP和Web）
     */
    @TableField(value = "show_type")
    private Integer showType;

//    /**
//     * 告警定义id
//     */
//    @TableField(value = "alarm_definition_code")
//    private String alarmDefinitionCode;

    /**
     * 是否参与产线计数(3.19.2废弃)
     */
    @TableField(value = "is_count_target")
    private Boolean isCountTarget;

    /**
     * 指标值
     */
    @TableField(exist = false)
    private String targetValue;

    /**
     * 告警类型名称
     */
    @TableField(exist = false)
    // @LogTag(name = "告警类型")
    @OpLogField(name = "告警类型")
    private String alarmTypeName;

    /**
     * 告警级别名称
     */
    @TableField(exist = false)
    // @LogTag(name = "告警级别")
    @OpLogField(name = "告警级别")
    private String alarmLevelName;

    /**
     * 指标采集类型（manual-手动采集   auto-自动采集）
     */
    @TableField(exist = false)
    private String targetCollectionType;

    /**
     * 阈值上限
     */
    @TableField(exist = false)
    private Double upperLimit;

    /**
     * 阈值下限
     */
    @TableField(exist = false)
    private Double lowerLimit;

    /**
     * 指标值
     */
    @TableField(exist = false)
    private Map<String, Object> targetVal;

    /**
     * 采集频率单位(秒-s 分钟-m 小时-h)
     */
    @TableField(value = "frequency_unit")
    private String frequencyUnit;

    /**
     * 采集频率单位(秒-s 分钟-m 小时-h)
     */
    @TableField(exist = false)
    private String frequencyUnitName;

    /**
     * 是否为添加指标(1-添加手动指标 2-添加自动指标 3-添加现有指标 4-添加组合指标)
     */
    @TableField(exist = false)
    private String isAddTarget;

    /**
     * 指标类型 1-生产数据指标 2-设备管理指标 3-两者都包含
     */
    @TableField(exist = false)
    private String targetType;

    /**
     * 关联指标名
     */
    @TableField(exist = false)
    private String relatedTarget;

    /**
     * 关联指标中文名
     */
    @TableField(exist = false)
    private String relatedTargetName;

    /**
     * 主key位置(前后)
     */
    @TableField(exist = false)
    private Boolean first;

    /**
     * 时间范围 开始
     */
    @TableField(exist = false)
    private Integer start;

    /**
     * 时间范围 结束
     */
    @TableField(exist = false)
    private Integer end;

    /**
     * 取值规则
     */
    @TableField(exist = false)
    private String strategy;

    /**
     * 主key重复上报规则
     */
    @TableField(exist = false)
    private String repeatDataDealMethod;

    /**
     * 组合指标名
     */
    @TableField(exist = false)
    private String combineTarget;

    /**
     * 组合指标中文名
     */
    @TableField(exist = false)
    private String combineTargetName;


    /**
     * 告警定义名称
     */
    @TableField(exist = false)
    private String alarmDefinitionName;


    /**
     * 指标字典码值
     */
    @TableField(exist = false)
    private String dictCode;

    /**
     * 指标字典名称
     */
    @TableField(exist = false)
    private String dictName;

    /**
     * 指标字典描述
     */
    @TableField(exist = false)
    private String dictDes;

    /**
     * 指标的设备状态名称
     */
    @TableField(exist = false)
    private String statusName;

    /**
     * 运行状态公式配置
     */
    @TableField(value = "run_target_status_formula")
    private String runTargetStatusFormula;

    /**
     * 待机状态公式配置
     */
    @TableField(value = "not_run_target_status_formula")
    private String notRunTargetStatusFormula;

    /**
     * 停机状态公式配置
     */
    @TableField(value = "stop_target_status_formula")
    private String stopTargetStatusFormula;

    /**
     * 运行状态公式配置与状态的map：key 指标的设备状态，value指标的设备状态公式配置
     */
    @TableField(exist = false)
    private Map<String, String> targetRunStatusFormulaMap;

    /**
     * 待机状态公式配置与状态的map：key 指标的设备状态，value指标的设备状态公式配置
     */
    @TableField(exist = false)
    private Map<String, String> targetNotRunStatusFormulaMap;


    /**
     * 停机状态公式配置与状态的map：key 指标的设备状态，value指标的设备状态公式配置
     */
    @TableField(exist = false)
    private Map<String, String> targetStopStatusFormulaMap;

    /**
     * 运行状态公式配置的list
     */
    @TableField(exist = false)
    private List<TargetStatusFormulaEntity> targetRunStatusFormulaList;

    /**
     * 待机状态公式配置的list
     */
    @TableField(exist = false)
    private List<TargetStatusFormulaEntity> targetNotRunStatusFormulaList;


    /**
     * 停机状态公式配置的list
     */
    @TableField(exist = false)
    private List<TargetStatusFormulaEntity> targetStopStatusFormulaList;

    /**
     * 数据类型：number, string, date
     * DEFAULT 'number'
     */
    @TableField(value = "data_type")
    private String dataType;

    /**
     * 小数位数
     * DEFAULT '1'
     */
    @TableField(value = "data_decimal_point")
    private Integer dataDecimalPoint;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 来源
     */
    @TableField(value = "source")
    private String source;

    /**
     * 执行脚本
     */
    @TableField(value = "script")
    @OpLogField(name = "执行脚本")
    private String script;

    /**
     * 是否为内置指标
     */
    @TableField(exist = false)
    private Boolean isInnerTarget;

    /**
     * 模型类型（取值为model表的type字段）
     */
    @TableField(exist = false)
    private String modelType;

    /**
     * 计数指标
     */
    @TableField(exist = false)
    private Integer countTargetModelId;

    /**
     * 能耗指标
     */
    @TableField(exist = false)
    private Integer energyTargetModelId;

    /**
     * iot指标列表
     */
    @TableField(exist = false)
    private List<IotDeviceFunctionDTO> functionDTOList;
    @TableField(exist = false)
    private List<TargetTagEntity> targetTags;

    /**
     * 关联的表结构
     */
    @TableField(exist = false)
    private TableCreateOrUpdateDTO tableDTO;

    @TableField("api_transform_id")
    private Integer apiTransformId;
    @TableField(exist = false)
    private ApiTransFormVO apiTransform;

    /**
     * 数据失效时间
     * 该字段用于判断设备状态
     * 如配置1h，则生成指标时，如果超过5分钟没有上报记录则认为是停机
     */
    @TableField(exist = false)
    private String expireTime;

    /**
     * 数据失效时间单位(秒-s 分钟-m 小时-h)
     */
    @TableField(exist = false)
    private String expireTimeUnit;

    /**
     * 数据来源类型
     */
    @TableField(value = "data_source_type")
    private String dataSourceType;

    /**
     * 是否启用
     */
    @TableField(value = "enable")
    @OpLogField(name = "是否启用")
    private Boolean enable;


    /**
     * 最近一次触发时间
     */
    @TableField(value = "last_time")
    private Date lastTime;

    /**
     * 启动限制器
     */
    @TableField(value = "enable_limit")
    private Boolean enableLimit;

    /**
     * sdk所属模块
     */
    @TableField(value = "sdk_module")
    private String sdkModule;

    /**
     * 是否因此
     */
    @TableField(value = "hidden")
    private Boolean hidden;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public String buildTargetUniCode() {
        return this.targetName + "_" + this.modelId;
    }
}
