package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_company")
public class CompanyEntity extends Model<CompanyEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 公司id
     */
    @Schema(description = "公司id")
    @TableId(value = "cid", type = IdType.AUTO)
    private Integer cid;

    /**
     * 公司logo
     */
    @Schema(description = "公司logo")
    @TableField(value = "clogo")
    // @LogTag(name = "公司logo")
    @OpLogField(name = "公司logo")
    private String clogo;

    /**
     * 公司名称
     */
    @Schema(description = "公司名称")
    @TableField(value = "cname")
    // @LogTag(name = "公司名称")
    @OpLogField(name = "公司中文名")
    private String cname;

    /**
     * 公司类型编码
     */
    @Schema(description = "公司类型编码")
    @TableField(value = "ctype_number")
    private String ctypeNumber;

    /**
     * 公司类型
     */
    @Schema(description = "公司类型")
    @TableField(value = "ctype")
    private String ctype;

    /**
     * 所属行政区
     */
    @Schema(description = "所属行政区")
    @TableField(value = "caddr")
    private String caddr;

    /**
     * 公司图片
     */
    @Schema(description = "公司图片")
    @Deprecated
    @TableField(value = "cimage")
    private String cimage;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    @TableField(value = "caddr_detail")
    private String caddrDetail;

    /**
     * 经度
     */
    @Schema(description = "经度")
    @TableField(value = "lat")
    private String lat;

    /**
     * 纬度
     */
    @Schema(description = "纬度")
    @TableField(value = "lng")
    private String lng;

    /**
     * 管理员账号
     */
    @Schema(description = "管理员账号")
    @TableField(value = "mag_name")
    private String magName;

    /**
     * 管理员手机号码
     */
    @Schema(description = "管理员手机号码")
    @TableField(value = "mag_phone")
    private String magPhone;

    /**
     * 管理员真实姓名
     */
    @Schema(description = "管理员真实姓名")
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 值班室电话
     */
    @Schema(description = "值班室电话")
    @TableField(value = "sec_phone")
    private String secPhone;

    /**
     * 监管等级
     */
    @Schema(description = "监管等级")
    @TableField(value = "reg_level")
    private String regLevel;

    /**
     * 公司管理范围
     */
    @Schema(description = "公司管理范围")
    @TableField(value = "jus_range")
    private String jusRange;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标（多个坐标组成一个闭环区域）")
    @TableField(value = "coordinate")
    private String coordinate;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 公司英文名称
     */
    @Schema(description = "公司英文名称")
    @TableField(value = "cshow")
    // @LogTag(name = "公司英文名称")
    @OpLogField(name = "公司英文名")
    private String cshow;

    /**
     * 平台标题
     */
    @Schema(description = "平台标题")
    @TableField(value = "ctitle")
    private String ctitle;

    /**
     * 职工总数
     */
    @Schema(description = "职工总数")
    @TableField(value = "workers_count")
    private String workersCount;

    /**
     * 资产信息
     */
    @Schema(description = "资产信息")
    @TableField(value = "assets")
    private String assets;

    /**
     * 行业性质id
     */
    @Schema(description = "行业性质id")
    @TableField(value = "industry_id")
    private String industryId;

    /**
     * 行业性质
     */
    @Schema(description = "行业性质")
    @TableField(value = "industry")
    private String industry;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 布局图url
     */
    @Schema(description = "布局图url")
    @TableField(value = "layout_url")
    // @LogTag(name = "布局图")
    @OpLogField(name = "布局图")
    private String layoutUrl;


    @Override
    public Serializable pkVal() {
        return this.cid;
    }

}
