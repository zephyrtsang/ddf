package com.yelink.dfs.entity.task.vo;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.task.dto.TaskConfigGroupDTO;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.sdk.task.constant.OrderCategoryEnum;
import com.yelink.sdk.task.constant.TaskGroupTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 任务配置: 新增
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskConfigVO {

    private Integer id;
    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderCategory;
    private String getOrderCategoryName() {
        return OrderCategoryEnum.getNameByCode(orderCategory);
    };

    /**
     * 任务组类型
     */
    @Schema(description = "任务组类型")
    private String taskGroupType;
    public String getTaskGroupTypeName() {
        return TaskGroupTypeEnum.getNameByCode(taskGroupType);
    }


    /**
     * 目标数量
     */
    @Schema(description = "目标数量字段")
    private String targetQuantityColumn;

    /**
     * 进展数量
     */
    @Schema(description = "进展数量字段")
    private String progressQuantityColumn;


    @Schema(description = "任务组人")
    private List<TaskConfigGroupDTO> groups;
    public String getTaskGroupNames() {
        if(CollUtil.isEmpty(groups)) {
            return null;
        }
        return groups.stream().map(TaskConfigGroupDTO::getTaskGroup).collect(Collectors.joining(Constants.SEP));
    }

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;
}
