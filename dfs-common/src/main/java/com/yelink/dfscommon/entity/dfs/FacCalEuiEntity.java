package com.yelink.dfscommon.entity.dfs;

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
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_fac_cal_eui")
public class FacCalEuiEntity extends Model<FacCalEuiEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工位id
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 产线id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 计数采集设备eui
     */
    @TableField(value = "eui")
    private String eui;

    /**
     * 类型
     */
    @TableField(value = "type")
    private String type;

    /**
     * 指标名
     */
    @TableField(value = "target_name")
    private String targetName;

    /**
     * 设备id
     */
    @TableField(exist = false)
    private Integer deviceId;

    /**
     * 工单号（内存计算传递参数）
     */
    @TableField(exist = false)
    private List<OrderNumberDTO> orderNumberDTO;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    @Data
    @Builder
    public static class OrderNumberDTO {
        //单号
        private String orderNumber;
        //是否作业工单
        private Boolean isOperation;

    }
}
