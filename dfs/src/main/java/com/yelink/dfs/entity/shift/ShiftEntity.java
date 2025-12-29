package com.yelink.dfs.entity.shift;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.dfs.entity.device.dto.DurationVo;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_shift")
// @LogTag(bean = "shiftServiceImpl", method = "selectById", param = "id")
public class ShiftEntity extends Model<ShiftEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 班次类型
     */
    @TableField(value = "shift_type")
    // @LogTag(name = "班次类型")
    @OpLogField(name = "班次类型")
    @NotBlank(groups = {ShiftEntity.Insert.class}, message = "班次类型不能为空")
    private String shiftType;

    /**
     * 上班时间
     */
    @TableField(value = "work_time")
    // @LogTag(name = "上班时间")
    @OpLogField(name = "上班时间")
    private String workTime;

    /**
     * 休息时间
     */
    @TableField(value = "break_time")
    // @LogTag(name = "休息时间")
    @OpLogField(name = "休息时间")
    private String breakTime;

    /**
     * 上班时长
     */
    @TableField(value = "work_duration")
    // @LogTag(name = "上班时长")
    @OpLogField(name = "上班时长")
    private Double workDuration;

    /**
     * 休息时长
     */
    @TableField(value = "break_duration")
    // @LogTag(name = "休息时长")
    @OpLogField(name = "休息时长")
    private Double breakDuration;

    /**
     * 上班时间list
     */
    @TableField(exist = false)
    private List<DurationVo> workTimeList;

    /**
     * 休息时间
     */
    @TableField(exist = false)
    private List<DurationVo> breakTimeList;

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
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    private String updateBy;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }
}
