package com.yelink.dfs.entity.sys;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author yangyang
 * @Description 工厂、小程序、工位关联表
 * @Date 2022/4/11 15:09
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "AppFacServiceImpl", method = "getByAppFacId", param = "id")
@TableName("dfs_app_fac")
public class AppFacEntity {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    /**
     * 小程序id
     */
    @TableField(value = "app_id")
    private String appId;


    /**
     * 小程序名称
     */
    @TableField(exist = false)
    private String appName;

    /**
     * 小程序下的多个工位
     */
    @TableField(value = "fac_ids")
    private String facIds;

    /**
     * 小程序下的工位名称
     */
    @TableField(exist = false)
    private List<FacilitiesEntity> facilitiesEntities;

    /**
     * 产线、工位模型、工位拼接后的二维数组格式
     */
    @TableField(exist = false)
    private List<Integer> arr;


    /**
     * 产线模型下的多个工位模型
     */
    @TableField(value = "fac_model_ids")
    private String facModelIds;

    /**
     * 工位模型列表
     */
    @TableField(exist = false)
    private List<ModelEntity> facModelEntities;

    /**
     * 小程序下的多个产线模型
     */
    @TableField(value = "line_model_ids")
    private String lineModelIds;

    /**
     * 产线模型列表
     */
    @TableField(exist = false)
    private List<ModelEntity> lineModelEntities;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @TableField(exist = false)
    private String createName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 修改人名称
     */
    @TableField(exist = false)
    private String updateName;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


}
