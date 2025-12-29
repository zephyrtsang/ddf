package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GridEntity {

    /**
     * 车间id
     */
    private Integer gid;

    /**
     * 车间编码
     */
    private String gcode;

    /**
     * 单位id
     */
    private Integer cid;

    /**
     * 厂区id
     */
    private Integer aid;

    /**
     * 图片地址
     */
    private String img;

    /**
     * 车间名称
     */
    private String gname;

    /**
     * 车间地址
     */
    private String addr;

    /**
     * 管理范围
     */
    private String jusRange;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    private String coordinate;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 负责人真实姓名
     */
    private String magNickname;

    /**
     * 负责人账号
     */
    private String magName;

    /**
     * 负责人手机号码
     */
    private String magPhone;

    /**
     * 车间类型ID
     */
    private Integer modelId;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 绑定的员工id
     */
    private String employeeId;

}
