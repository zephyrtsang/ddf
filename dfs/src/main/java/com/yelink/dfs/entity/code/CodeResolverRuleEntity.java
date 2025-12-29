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

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_code_resolver_rule")
public class CodeResolverRuleEntity extends Model<CodeResolverRuleEntity> {

    @Schema(hidden = true)
	private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@Schema(description = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 条码code
     */
	@Schema(description = "条码code")
	@TableField(value = "code")
	private String code;

    /**
     * 条码名字
     */
	@Schema(description = "条码名字")
	@TableField(value = "name")
	private String name;

    /**
     * 条码前缀
     */
	@Schema(description = "条码前缀")
	@TableField(value = "code_prefix")
	private String codePrefix;

	/**
	 * 条码长度
	 */
	@Schema(description = "条码长度")
	@TableField(value = "code_length")
	private Integer codeLength;

    /**
     * 创建人
     */
	@Schema(description = "创建人")
	@TableField(value = "create_by")
	private String createBy;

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
	 * 产线iD，逗号分割
	 */
	@Schema(description = "产线iD，逗号分割")
	@TableField(exist = false)
	private String lineIds;


	/**
	 * 产线name，逗号分割
	 */
	@Schema(description = "产线name，逗号分割")
	@TableField(exist = false)
	private String lineNames;

}
