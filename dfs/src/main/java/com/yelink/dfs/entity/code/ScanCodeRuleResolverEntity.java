package com.yelink.dfs.entity.code;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_scan_code_rule_resolver")
public class ScanCodeRuleResolverEntity extends Model<ScanCodeRuleResolverEntity> {

	@Schema(hidden = true)
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@Schema(description = "主键")
	@TableId(type = IdType.AUTO)
	private Integer id;

	/**
	 * 条码规则ID
	 */
	@Schema(description = "条码规则ID")
	@TableField(value = "code_rule_id")
	private Integer codeRuleId;

	/**
	 * 字段编码
	 */
	@Schema(description = "字段编码")
	@TableField(value = "field_code")
	private String fieldCode;

	/**
	 * 解码函数类型
	 */
	@Schema(description = "解码函数类型")
	@TableField(value = "resolver_type")
	private String resolverType;

	/**
	 * 解码函数类型名称
	 */
	@Schema(description = "解码函数类型名称")
	@TableField(exist = false)
	private String resolverTypeName;

	/**
	 * 解码配置1
	 */
	@Schema(description = "解码配置1")
	@TableField(value = "resolver_config_one")
	private String resolverConfigOne;

	/**
	 * 解码配置2
	 */
	@Schema(description = "解码配置2")
	@TableField(value = "resolver_config_two")
	private String resolverConfigTwo;

	/**
	 * 测试结果
	 */
	@Schema(description = "测试结果")
	@TableField(value = "test_result")
	private String testResult;

}
