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

import java.util.Date;

/**
 * @author yangyang
 * @Date 2021/10/19 16:20
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_quality_count_workorder_relation")
public class QualityCountWorkorderRelationEntity extends Model<QualityCountWorkorderRelationEntity> {
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工单号
     */
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 质检图片
     */
    @TableField(value = "quality_image")
    private String qualityImage;

    /**
     * 质检问题
     */
    @TableField(value = "quality_question")
    private String qualityQuestion;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;
}
