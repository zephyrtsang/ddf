package com.yelink.dfscommon.dto;

import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2022/11/10 9:22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProductionBasicUnitDTO {

    /**
     * 生产基本单元ID
     */
    @Schema(description = "生产基本单元ID")
    private Integer id;
    /**
     * 生产基本单元编号
     */
    @Schema(description = "生产基本单元编号")
    @OpLogField(name = "生产基本单元编号", isKey = true)
    private String code;
    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @OpLogField(name = "生产基本单元名称", isKey = true)
    private String name;

    /**
     * 生产基本单元类型
     */
    @Schema(description = "生产基本单元类型")
    @OpLogField(name = "生产基本单元类型", enumClass = WorkCenterTypeEnum.class)
    private String type;

    /**
     * 生产基本单元状态
     */
    @Schema(description = "生产基本单元状态")
    private Integer state;

    /**
     * 生产基本单元状态名称
     */
    @Schema(description = "生产基本单元状态名称")
    private String stateName;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterName;

    /**
     * 隔离ID(工作中心ID+“-”+生产基本单元id)
     */
    @Schema(description = "隔离ID(工作中心ID+“-”+生产基本单元id)")
    private String isolationId;

    /**
     * 工作中心
     */
    @Schema(description = "工作中心")
    private WorkCenterEntity workCenterEntity;

}
