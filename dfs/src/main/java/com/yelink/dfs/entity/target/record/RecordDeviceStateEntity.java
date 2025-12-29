package com.yelink.dfs.entity.target.record;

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
 * @author zengzhengfu
 * @Date 2021-03-13 16:33
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_device_state")
public class RecordDeviceStateEntity extends Model<RecordDeviceStateEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 记录id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设施id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 设备类型
     */
    @TableField(value = "type_code")
    private Integer typeCode;

    /**
     * 设备状态，0-停机 1-运行中 2-待机 3-故障
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * IOT设备状态
     */
    private String dataVal;

    /**
     * 将IOT采集上来的数据转换为dfs识别的状态
     */
    public Integer getState() {
        try {
            return Integer.valueOf(dataVal);
        } catch (Exception e) {
            state = 0;
        }
        return 0;
    }

    /**
     * 时间
     */
    @TableField(value = "time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;

    /**
     * 维修态
     */
    @TableField(value = "maintenance_state")
    private Boolean maintenanceState;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String stateName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
