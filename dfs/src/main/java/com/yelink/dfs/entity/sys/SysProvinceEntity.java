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

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/1/4 9:19
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("sys_province")
public class SysProvinceEntity extends Model<SysProvinceEntity> {

    @TableId("id")
    private Integer id;
    /**
     * 省份名称
     */
    @TableField("name")
    private String name;

    @TableField(exist = false)
    private List<SysCityEntity> cityList;
}
