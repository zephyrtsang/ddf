package com.yelink.dfs.entity.task.dto;

import com.yelink.dfscommon.common.sort.BasePageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 任务配置: 新增
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TaskRoleConfigSelectDTO extends BasePageDTO {


    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderCategory;

    /**
     * 角色ids
     */
    @Schema(description = "任务组类型")
    private List<Integer> roleIds;


}
