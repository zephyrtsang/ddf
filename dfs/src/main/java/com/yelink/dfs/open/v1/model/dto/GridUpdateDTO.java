package com.yelink.dfs.open.v1.model.dto;

// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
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
 * @Date 2020-12-03 11:14
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class GridUpdateDTO {

    /**
     * 车间id
     */
    @Schema(description = "车间id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "车间id不能为空")
    private Integer gid;

    /**
     * 车间编码
     */
    @Schema(description = "车间编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "车间编码不能为空")
    private String gcode;

    /**
     * 单位id
     */
    @Schema(description = "单位id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "单位ID不能为空")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "厂区id不能为空")
    private Integer aid;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    private String img;

    /**
     * 车间名称
     */
    @Schema(description = "车间名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "车间名称不能为空")
    private String gname;

    /**
     * 车间地址
     */
    @Schema(description = "车间地址")
    // @LogTag(name = "车间地址")
    @OpLogField(name = "车间地址")
    private String addr;

    /**
     * 管理范围
     */
    @Schema(description = "管理范围")
    private String jusRange;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标")
    private String coordinate;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 负责人真实姓名
     */
    @Schema(description = "负责人真实姓名")
    private String magNickname;

    /**
     * 负责人账号
     */
    @Schema(description = "负责人账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "负责人账号不能为空")
    private String magName;

    /**
     * 负责人手机号码
     */
    @Schema(description = "负责人手机号码")
    private String magPhone;

    /**
     * 车间类型ID
     */
    @Schema(description = "车间类型ID")
    private Integer modelId;
    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 绑定的员工id
     */
    @Schema(description = "绑定的员工id")
    private String employeeId;

}
