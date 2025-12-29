package com.yelink.dfs.entity.sensor;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zengzhengfu
 * @Date 2020-12-15 19:30
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_command_record")
public class CommandRecordEntity extends Model<CommandRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 调用物联平台接口回调的命令记录id
     */
    @TableField(value = "command_id")
    private String commandId;

    /**
     * 实际下发成功时间
     */
    @TableField(value = "timestamp")
    private Date timestamp;

    /**
     * 下发结果
     */
    @TableField(value = "result")
    private String result;

    /**
     * 下发结果描述
     */
    @TableField(value = "result_detail")
    private String resultDetail;

    /**
     * 设备编码
     */
    @TableField(value = "eui")
    private String eui;

    /**
     * 本次下发命令描述
     */
    @TableField(value = "command_detail")
    private String commandDetail;

    /**
     * 创建人
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * CreateTime
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * UpdateTime
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 本次下发的具体数据
     */
    @TableField(exist = false)
    private List<JSONObject> setData;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
