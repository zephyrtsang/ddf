package com.yelink.dfscommon.entity.dfs.productFlowCode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2022-04-11 10:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_code_target_record")
public class CodeTargetRecordEntity extends Model<CodeTargetRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@Schema(description = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 扫码记录id
     */
	@Schema(description = "扫码记录id")
	@TableField(value = "code_record_id")
	private Integer codeRecordId;

	/**
	 * 条码号
	 */
	@Schema(description = "条码号")
	@TableField(value = "code")
	private String code;

	/**
	 * 类型
	 */
	@Schema(description = "类型")
	@TableField(value = "type")
	private Integer type;

	/**
	 * 路径地址
	 */
	@Schema(description = "路径地址")
	@TableField(value = "url")
	private String url;

	/**
	 * 工序检验配置id
	 */
	@Schema(description = "工序检验配置id")
	@TableField(value = "procedure_inspection_config_id")
	private Integer procedureInspectionConfigId;

    /**
     * 指标名
     */
	@Schema(description = "指标名")
	@TableField(value = "target_name")
	private String targetName;

    /**
     * 指标英文名
     */
	@Schema(description = "指标英文名")
	@TableField(value = "target_ename")
	private String targetEname;

    /**
     * 指标值
     */
	@Schema(description = "指标值")
	@TableField(value = "value")
	private String value;

	/**
	 * 单位
	 */
	@Schema(description = "单位")
	@TableField(value = "unit")
	private String unit;

	/**
	 * 比较符
	 */
	@Schema(description = "比较符")
	@TableField(exist = false)
	private String comparator;

	/**
	 * 标准值
	 */
	@Schema(description = "标准值")
	@TableField(exist = false)
	private String standardValue;

	/**
	 * 上限值
	 */
	@Schema(description = "上限值")
	@TableField(value = "upper_limit")
	private String upperLimit;

	/**
	 * 下限值
	 */
	@Schema(description = "下限值")
	@TableField(value = "down_limit")
	private String downLimit;

	/**
	 * 结果
	 */
	@Schema(description = "结果")
	@TableField(value = "result")
	private Boolean result;

	/**
	 * 开始时间
	 */
	@Schema(description = "开始时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@TableField(value = "report_time")
	private Date reportTime;

	/**
	 * 上报人
	 */
	@Schema(description = "上报人")
	@TableField(value = "report_by")
	private String reportBy;

	/**
	 * 检验仪器
	 */
	@Schema(description = "检验仪器")
	@TableField(value = "inspection_instrument")
	private String inspectionInstrument;

	/**
	 * 结果名字
	 */
	@Schema(description = "结果名字")
	@TableField(exist = false)
	private String resultName;


	/**
	 * 检验标准
	 */
	@Schema(description = "检验标准")
	@TableField(exist = false)
	private String inspectionStandard;

	/**
	 * 工位编号
	 */
	@Schema(description = "工位编号")
	@TableField(exist = false)
	private String station;

	/**
	 * 流水码
	 */
	@TableField(exist = false)
	private String productFlowCode;

	/**
	 * 工序互检
	 */
	@Schema(description = "工序互检")
	@TableField(value = "value_check")
	private Boolean valueCheck;

	/**
	 * 工序检验配置
	 */
	@TableField(exist = false)
	private ProcedureInspectionConfigEntity procedureInspectionConfigEntity;
}
