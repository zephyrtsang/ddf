package com.yelink.dfs.entity.terminal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * @description: Pad实体类
 * @author: Chensn
 * @time: 2021/12/21
 */
@EqualsAndHashCode(callSuper = false)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("sys_pads")
// @LogTag(bean = "sysPadServiceImpl", method = "selectById", param = "id")
public class SysPadEntity extends Model<SysPadEntity> implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * Pad id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    /**
     * Pad MAC地址 == 设备eui
     */
    // @LogTag(name = "MAC地址")
    @OpLogField(name = "设备编码", isKey = true)
    @NotBlank(message = "MAC地址不能为空")
    private String mac;

    /**
     * Pad描述
     */
    // @LogTag(name = "Pad描述")
    @OpLogField(name = "Pad描述")
    private String description;

    /**
     * Pad名称
     */
    // @LogTag(name = "Pad名称")
    @OpLogField(name = "设备名称", isKey = true)
    private String name;

    /**
     * 是否启免密登录 0否 1是
     */
    @OpLogField(name = "是否免密登录")
    private Integer freeLogin;

    /**
     * 权限列表
     */
    @TableField(exist = false)
    private List<String> permissionList;

}
