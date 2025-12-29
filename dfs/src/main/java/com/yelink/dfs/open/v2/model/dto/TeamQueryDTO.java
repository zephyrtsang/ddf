package com.yelink.dfs.open.v2.model.dto;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.domain.QueryDTO;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@ToString
@AllArgsConstructor
//@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class TeamQueryDTO extends QueryDTO<TeamQueryDTO.TeamQueryCriteriaDTO> {


    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TeamQueryCriteriaDTO extends QueryDTO.QueryCriteriaDTO {

        /**
         * 字段名
         */
        @Schema(description = """
                        team.id:班组ID
                        team.teamType:班组类型 1-仓管，2-生管，3-生产，4-质检，5-维修，6-设备维护
                        team.teamCode:班组编号
                        team.teamName:班组名称
                        team.remark:备注
                        team.createBy:创建人
                        team.updateBy:修改人
                        team.createTime:创建时间
                        team.updateTime:修改时间
                        team.leaderName:班组长账号
                        team.isScheme:是否支持维修
                        team.schemeId:维修方案id
                        """
                , extensions = @Extension(properties = {@ExtensionProperty(name = "modelName", value = QueryConstants.ModelNames.TEAM)}))
        private String field;
    }

}
















































































