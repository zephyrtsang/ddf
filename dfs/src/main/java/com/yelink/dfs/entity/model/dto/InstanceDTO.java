package com.yelink.dfs.entity.model.dto;

import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yejiarun
 * @description: 实例dto
 * @date 2021/8/22 20:38
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstanceDTO {

    /**
     * 实例id
     */
    @Schema(description = "实例id")
    private Integer instanceId;

    /**
     * 实例编号
     */
    @Schema(description = "实例编号")
    @OpLogField(name = "实例编号", isKey = true)
    private String instanceCode;

    /**
     * 实例名称
     */
    @Schema(description = "实例名称")
    @OpLogField(name = "实例名称")
    private String instanceName;

    /**
     * 模型id
     */
    @Schema(description = "模型id")
    private Integer modelId;

    /**
     * 模型类型
     */
    @Schema(description = "模型类型")
    @OpLogField(name = "模型类型", enumClass = ModelEnum.class)
    private String modelType;

    /**
     * 父id
     */
    @Schema(description = "父id")
    private Integer pid;

    @Schema(description = "父名")
    private String pname2;

    /**
     * 是否采集不合格品(质检)
     */
    @Schema(description = "是否采集不合格品")
    @OpLogField(name = "是否采集不合格品")
    private Boolean isDefective;
    /**
     * 是否采集产量（参与产量计算）
     */
    @Schema(description = "是否采集产量")
    @OpLogField(name = "是否采集产量")
    private Integer isCheck;
    /**
     * 是否为维修工位（维修）
     */
    @Schema(description = "是否为维修工位")
    @OpLogField(name = "是否为维修工位")
    private Boolean isMaintain;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    @OpLogField(name = "车间名称")
    private String gidName;

    /**
     * 负责人名称
     */
    @Schema(description = "负责人名称")
    @OpLogField(name = "负责人名称")
    private String magNickName;

    /**
     * 负责人电话
     */
    @Schema(description = "负责人电话")
    @OpLogField(name = "负责人电话")
    private String magPhone;

    /**
     * 投入数标记
     */
    @Schema(description = "投入数标记")
    @OpLogField(name = "投入数标记")
    private Boolean isInput;

    /**
     * 子级对象
     */
    @Schema(description = "子级对象")
    @OpLogField(name = "子级对象")
    private List<InstanceDTO> children;

    /**
     * 传感器类型(设备传感器，工位传感器)
     */
    @Schema(description = "传感器类型")
    @OpLogField(name = "传感器类型")
    private String sensorType;

    /**
     * 工序别名(产线下最新投产的工单，关联的工艺工序中的工序别名)
     */
    @Schema(description = "工序别名")
    @OpLogField(name = "工序别名")
    private String procedureAlias;

}
