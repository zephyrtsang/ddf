package com.yelink.dfs.entity.defect;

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
 * @author zhuangweiqin
 * @Date 2021-10-22 14:32
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_defect_record_pic")
public class DefectRecordPicEntity extends Model<DefectRecordPicEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 流水号
     */
    @TableField(value = "serial_number")
    private String serialNumber;

    /**
     * 条码号
     */
    @TableField(value = "bar_code")
    private String barCode;

    /**
     * 图片地址
     */
    @TableField(value = "url")
    private String url;


    /**
     * 不良类型
     */
    @TableField(value = "defect_type")
    private String defectType;

    /**
     * 不良名称
     */
    @TableField(value = "defect_name")
    private String defectName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
