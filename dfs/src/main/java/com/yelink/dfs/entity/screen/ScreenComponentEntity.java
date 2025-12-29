package com.yelink.dfs.entity.screen;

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
 * @author yijx
 * @Date 2021-10-19 20:43
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_screen_component")
public class ScreenComponentEntity extends Model<ScreenComponentEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 组件名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 颜色
     */
    @TableField(value = "color")
    private String color;

    /**
     * 是否展示在首页(1-是，0-否)
     */
    @TableField(value = "is_show_home")
    private Integer isShowHome;

    /**
     * 组件大屏标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 是否每日记录数据(1-是，0-否)
     */
    @TableField(value = "is_record_data")
    private Integer isRecordData;


    /**
     * 画布大小
     */
    @TableField(value = "cavas_size")
    private String cavasSize;
    
    /**
     * 置顶排序,默认为空
     */
    @TableField(value = "top_sort")
    private Integer topSort;



    /**
     * 关联的电视
     */
    @TableField(exist = false)
    private List<String> connectTvList;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
