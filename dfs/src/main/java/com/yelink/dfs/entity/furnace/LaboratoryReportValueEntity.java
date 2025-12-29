package com.yelink.dfs.entity.furnace;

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
 * @author huangxiaocheng
 * @Date 2021-08-03 19:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_laboratory_report_value")
public class LaboratoryReportValueEntity extends Model<LaboratoryReportValueEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 化验编号
     */
    @TableField(value = "number")
    private String number;

    /**
     * 元素名称
     */
    @TableField(value = "element_name")
    private String elementName;

    /**
     * 元素含量
     */
    @TableField(value = "value")
    private Double value;

    /**
     * 元素含量校正值
     */
    @TableField(value = "revise_value")
    private Double reviseValue;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
