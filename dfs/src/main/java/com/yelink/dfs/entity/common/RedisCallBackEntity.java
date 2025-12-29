package com.yelink.dfs.entity.common;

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


/**
 * @Description: 延迟队列可靠性
 * @Author: zengzhengfu
 * @Date: 2022/12/6
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_redis_call_back")
public class RedisCallBackEntity extends Model<RedisCallBackEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * redisKey
     */
    @TableField(value = "redis_key")
    private String redisKey;

    /**
     * redisValue
     */
    @TableField(value = "redis_value")
    private String redisValue;

    /**
     * 过期时间
     */
    @TableField(value = "time_out")
    private Integer timeOut;

    /**
     * 单位
     */
    @TableField(value = "unit")
    private String unit;

}
