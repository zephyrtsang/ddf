package com.yelink.dfscommon.entity.dfs.productFlowCode;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfscommon.annotation.LogTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author huangxiaocheng
 * @Date 2022-04-13 11:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@LogTag(bean = "codeRelevanceServiceImpl", method = "getById", param = "id")
@TableName("dfs_code_relevance")
public class CodeRelevanceEntity extends Model<CodeRelevanceEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 条码号
     */
	@TableField(value = "code")
	@Schema(description = "条码号")
	private String code;

    /**
     * 关联条码
     */
	@TableField(value = "relevance_code")
	@Schema(description = "关联条码")
	private String relevanceCode;

}
