package com.yelink.dfs.open.v2.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2025/4/28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class TeamVO {

    @Schema(description = "班组ID")
    private Integer id;

    @Schema(description = "班组类型 1-仓管，2-生管，3-生产，4-质检，5-维修，6-设备维护")
    private Integer teamType;

    @Schema(description = "班组编号")
    private String teamCode;

    @Schema(description = "班组名称")
    private String teamName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "修改人")
    private String updateBy;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "班组类型名称")
    private String teamTypeName;

    @Schema(description = "班组长真实姓名")
    private String leaderNickName;

    @Schema(description = "班组长联系电话")
    private String leaderPhone;

    @Schema(description = "班组长账号")
    private String leaderName;

    @Schema(description = "是否支持维修")
    private Boolean isScheme;

    @Schema(description = "维修方案id")
    private Integer schemeId;

    @Schema(description = "维修方案名称")
    private String schemeName;


}
