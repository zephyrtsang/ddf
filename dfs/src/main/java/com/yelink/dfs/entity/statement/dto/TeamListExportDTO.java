package com.yelink.dfs.entity.statement.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/6/20 14:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamListExportDTO {
    //班组类型	班组编号	班组名称	工作中心	班组长	组员	创建时间	备注

    @ExcelProperty(value = "班组类型")
    private String teamTypeName;

    @ExcelProperty(value = "班组编号")
    private String teamCode;

    @ExcelProperty(value = "班组名称")
    private String teamName;

    @ExcelProperty(value = "工作中心")
    private String workCenterNames;

    @ExcelProperty(value = "班组长")
    private String leaderNickName;

    @ExcelProperty(value = "组员")
    private String teamMemberNames;

    @ExcelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ExcelProperty(value = "备注")
    private String remark;


    public static TeamListExportDTO convertToExportDTO(SysTeamEntity teamEntity) {
        return TeamListExportDTO.builder()
                .teamTypeName(teamEntity.getTeamTypeName())
                .teamCode(teamEntity.getTeamCode())
                .teamName(teamEntity.getTeamName())
                .workCenterNames(teamEntity.getWorkCenterNames())
                .leaderNickName(teamEntity.getLeaderNickName())
                .teamMemberNames(teamEntity.getTeamMemberNames())
                .createTime(teamEntity.getCreateTime())
                .remark(teamEntity.getRemark())
                .build();
    }
}
