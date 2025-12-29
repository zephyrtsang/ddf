package com.yelink.dfs.entity.sys;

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
 * @author sunwu
 * @Date 2024/1/4 9:21
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("sys_area")
public class SysAreaEntity extends Model<SysAreaEntity> {

    @TableId("id")
    private Integer id;
    /**
     * 区域名称
     */
    @TableField("name")
    private String name;
    /**
     * 城市id
     */
    @TableField("pid")
    private Integer pid;

}
