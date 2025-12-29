package com.yelink.dfs.entity.product;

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
 * @Date 2021-07-19 16:35
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_fac_type_procedure")
public class FacTypeProcedureEntity extends Model<FacTypeProcedureEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 工位类型id
     */
	@TableField(value = "model_id")
	private Integer modelId;

    /**
     * 工序id
     */
	@TableField(value = "procedure_id")
	private Integer procedureId;


	@Override
	public Serializable pkVal() {
		return this.id;
	}
}