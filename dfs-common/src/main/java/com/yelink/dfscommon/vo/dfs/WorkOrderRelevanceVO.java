package com.yelink.dfscommon.vo.dfs;

import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * 工单绑定的关联资源列表
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderRelevanceVO {

    /**
     * 关联资源类型
     */
    @Schema(description = "工作中心的关联资源类型, line为制造单元,device为设备,team为班组")
    @OpLogField(name = "关联资源类型", isKey = true, enumClass = WorkCenterTypeEnum.class)
    private String relevanceType;
    /**
     * 关联资源id
     */
    @Schema(description = "关联资源id")
    private Integer relevanceId;
    /**
     * 关联资源名称
     */
    @Schema(description = "关联资源名称")
    @OpLogField(name = "关联资源名称", isKey = true)
    private String relevanceName;
}
