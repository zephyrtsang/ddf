package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 17:52
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_team_user")
public class SysTeamUserEntity extends Model<SysTeamUserEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 班组id
     */
    @Schema(description = "班组id")
    @TableField(value = "team_id")
    @OpLogField(name = "班组id", isKey = true)
    private Integer teamId;

    /**
     * 用户id
     */
    @Schema(description = "用户id")
    @TableField(value = "user_id")
    private Integer userId;

    /**
     * 用户账号
     */
    @Schema(description = "用户账号")
    @TableField(value = "user_name")
    @OpLogField(name = "用户账号", isKey = true)
    private String userName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
