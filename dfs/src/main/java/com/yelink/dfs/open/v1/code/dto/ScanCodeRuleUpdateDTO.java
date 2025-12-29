package com.yelink.dfs.open.v1.code.dto;

import com.yelink.dfs.entity.code.dto.ScanCodeRuleFieldDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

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
public class ScanCodeRuleUpdateDTO {

	@Schema(hidden = true)
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
	private Integer id;

	/**
	 * 编码
	 */
	@Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "编码不能为空")
	private String code;

	/**
	 * 转换脚本，类型为自定义脚本时必填
	 */
	@Schema(description = "转换脚本，类型为自定义脚本时必填")
	private String value;

	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	/**
	 * 类型，rule：自定义规则；script：自定义脚本
	 */
	@Schema(description = "类型，rule：自定义规则；script：自定义脚本", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "类型不能为空")
	private String type;

	/**
	 * 自定义解码字段列表
	 */
	@Schema(description = "自定义解码字段列表")
	private List<ScanCodeRuleFieldDTO> fieldList;

	/**
	 * 名称
	 */
	@Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "名称不能为空")
	private String name;

	/**
	 * 返回数据格式，string：字符串；json：json
	 */
	@Schema(description = "返回数据格式，string：字符串；json：json", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotBlank(message = "返回数据格式不能为空")
	private String dataFormat;

}
