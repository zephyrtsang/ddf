package com.yelink.dfs.entity.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author xiong
 * @Date 2022-04-25 15:49
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_node_report_filed")
public class NodeReportFiledEntity extends Model<NodeReportFiledEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 上报子类型
     */
	@TableField(value = "type")
	private String type;

    /**
     * 上报子类型名称
     */
	@TableField(value = "type_name")
	private String typeName;

    /**
     * 字段名称
     */
	@TableField(value = "filed_name")
	private String filedName;

    /**
     * 字段值的数据源
     */
	@TableField(value = "data_source")
	private String dataSource;

    /**
     * 字段输入框的类型
     */
	@TableField(value = "input_type")
	private String inputType;

    /**
     * 创建人
     */
	@TableField(value = "create_by")
	private String createBy;

    /**
     * 修改人
     */
	@TableField(value = "update_by")
	private String updateBy;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

    /**
     * 修改时间
     */
	@TableField(value = "update_time")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date updateTime;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
