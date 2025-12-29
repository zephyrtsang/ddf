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

/**
 * @author xiong
 * @Date 2022-01-05 09:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_work_order_file")
public class WorkOrderFileEntity extends Model<WorkOrderFileEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工单id
     */
	@TableField(value = "work_order_id")
	private Integer workOrderId;

    /**
     * 工单附件
     */
	@TableField(value = "file")
	private String file;
    /**
     * 工单附件
     */
	@TableField(value = "file_name")
	private String fileName;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
