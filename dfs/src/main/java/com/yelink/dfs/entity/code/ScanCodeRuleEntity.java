package com.yelink.dfs.entity.code;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.code.dto.ScanCodeRuleFieldDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_scan_code_rule")
public class ScanCodeRuleEntity extends Model<ScanCodeRuleEntity> {

    @Schema(hidden = true)
	private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@Schema(description = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 标识code
     */
	@Schema(description = "标识code")
	@TableField(value = "code")
	private String code;

    /**
     * 转换脚本，类型为自定义脚本时必填
     */
	@Schema(description = "转换脚本，类型为自定义脚本时必填")
	@TableField(value = "value")
	private String value;

    /**
     * 备注
     */
	@Schema(description = "备注")
	@TableField(value = "remark")
	private String remark;

    /**
     * 创建人
     */
	@Schema(description = "创建人")
	@TableField(value = "create_by")
	private String createBy;

	/**
	 * 状态（1-启用2-停用）
	 */
	@Schema(description = "状态（1-启用2-停用）")
	@TableField(value = "state")
	private Integer state;

	/**
	 * 状态名称
	 */
	@Schema(description = "状态名称")
	@TableField(exist = false)
	private String stateName;

    /**
     * 创建时间
     */
	@Schema(description = "创建时间")
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 修改人
     */
	@Schema(description = "修改人")
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 修改时间
     */
	@Schema(description = "修改时间")
	@TableField(value = "update_time")
	private Date updateTime;

	/**
	 * 类型
	 */
	@Schema(description = "类型")
	@TableField(value = "type")
	private String type;

	/**
	 * 类型名称
	 */
	@Schema(description = "类型名称")
	@TableField(exist = false)
	private String typeName;

	/**
	 * 自定义解码字段列表
	 */
	@Schema(description = "自定义解码字段列表")
	@TableField(exist = false)
	private List<ScanCodeRuleFieldDTO> fieldList;

	/**
	 * 条码
	 */
	@Schema(description = "条码")
	@TableField(exist = false)
	private String productFlowCode;

	/**
	 * 是否可以删除
	 */
	@Schema(description = "是否可以删除")
	@TableField(value = "can_delete")
	private Boolean canDelete;

	/**
	 * 名称
	 */
	@Schema(description = "名称")
	@TableField(value = "name")
	private String name;

	/**
	 * 测试数据
	 */
	@Schema(description = "测试数据")
	@TableField(value = "test_code")
	private String testCode;

	/**
	 * 返回数据格式
	 */
	@Schema(description = "返回数据格式")
	@TableField(value = "data_format")
	private String dataFormat;

	/**
	 * 返回数据格式名称
	 */
	@Schema(description = "返回数据格式名称")
	@TableField(exist = false)
	private String dataFormatName;

	/**
	 * 测试结果
	 */
	@Schema(description = "测试结果")
	@TableField(value = "test_result")
	private String testResult;

}
