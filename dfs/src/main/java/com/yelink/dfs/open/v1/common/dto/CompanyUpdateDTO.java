package com.yelink.dfs.open.v1.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CompanyUpdateDTO {

    /**
     * 公司id
     */
    @Schema(description = "公司id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "公司ID不能为空")
    private Integer cid;

    /**
     * 公司logo
     */
    @Schema(description = "公司logo")
    private String clogo;

    /**
     * 公司名称
     */
    @Schema(description = "公司名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "公司名称不能为空")
    private String cname;

    /**
     * 公司类型编码
     */
    @Schema(description = "公司类型编码")
    private String ctypeNumber;

    /**
     * 公司类型
     */
    @Schema(description = "公司类型")
    private String ctype;

    /**
     * 所属行政区
     */
    @Schema(description = "所属行政区")
    private String caddr;

    /**
     * 公司图片
     */
    @Schema(description = "公司图片")
    @Deprecated
    private String cimage;

    /**
     * 详细地址
     */
    @Schema(description = "详细地址")
    private String caddrDetail;

    /**
     * 经度
     */
    @Schema(description = "经度")
    private String lat;

    /**
     * 纬度
     */
    @Schema(description = "纬度")
    private String lng;

    /**
     * 管理员账号
     */
    @Schema(description = "管理员账号")
    private String magName;

    /**
     * 管理员手机号码
     */
    @Schema(description = "管理员手机号码")
    private String magPhone;

    /**
     * 管理员真实姓名
     */
    @Schema(description = "管理员真实姓名")
    private String magNickname;

    /**
     * 值班室电话
     */
    @Schema(description = "值班室电话")
    private String secPhone;

    /**
     * 监管等级
     */
    @Schema(description = "监管等级")
    private String regLevel;

    /**
     * 公司管理范围
     */
    @Schema(description = "公司管理范围")
    private String jusRange;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标（多个坐标组成一个闭环区域）")
    private String coordinate;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 公司英文名称
     */
    @Schema(description = "公司英文名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "公司英文名称不能为空")
    private String cshow;

    /**
     * 平台标题
     */
    @Schema(description = "平台标题")
    private String ctitle;

    /**
     * 职工总数
     */
    @Schema(description = "职工总数")
    private String workersCount;

    /**
     * 资产信息
     */
    @Schema(description = "资产信息")
    private String assets;

    /**
     * 行业性质id
     */
    @Schema(description = "行业性质id")
    private String industryId;

    /**
     * 行业性质
     */
    @Schema(description = "行业性质")
    private String industry;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 布局图url
     */
    @Schema(description = "布局图url")
    private String layoutUrl;

}
