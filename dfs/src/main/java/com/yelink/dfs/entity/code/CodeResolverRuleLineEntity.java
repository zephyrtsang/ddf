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
 * @Date 2022-05-16 19:57
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_code_resolver_rule_line")
public class CodeResolverRuleLineEntity extends Model<CodeResolverRuleLineEntity> {

    @Schema(hidden = true)
	private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@Schema(description = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 扫码规则id
     */
	@Schema(description = "扫码规则id")
	@TableField(value = "rule_id")
	private Integer ruleId;

    /**
     * 产线id
     */
	@Schema(description = "产线id")
	@TableField(value = "line_id")
	private Integer lineId;



}
