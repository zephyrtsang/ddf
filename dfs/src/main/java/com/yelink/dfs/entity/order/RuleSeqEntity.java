package com.yelink.dfs.entity.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yijx
 * @Date 2021-09-26 15:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_rule_seq")
public class RuleSeqEntity extends Model<RuleSeqEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 规则类型
     */
	@TableField(value = "rule_type")
	private String ruleType;

    /**
     * 序号
     */
	@TableField(value = "seq")
	private Integer seq;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 更新时间
     */
	@TableField(value = "update_time")
	private Date updateTime;

    /**
     * 关联单号
     */
    @TableField(value = "relation_number")
    private String relationNumber;

    /**
     * 关联单号类型
     */
	@TableField(value = "relation_type")
	private String relationType;

    /**
     * 自动生成序号所需id，用于找到对应的自增序号
     */
    @TableField(value = "uuid")
	private String uuid;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
