package com.yelink.dfs.open.v1.model.dto;

// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:10
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AreaInsertDTO {

    /**
     * 厂区编码
     */
    @Schema(description = "厂区编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "厂区编码不能为空")
    private String acode;

    /**
     * 公司id
     */
    @Schema(description = "公司id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cid;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    private String img;

    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "厂区名称不能为空")
    private String aname;

    /**
     * 厂区管理范围
     */
    @Schema(description = "厂区管理范围")
    private String jusRange;

    /**
     * 厂区管理员真实姓名
     */
    @Schema(description = "厂区管理员真实姓名")
    private String magNickname;

    /**
     * 厂区管理员手机号码
     */
    @Schema(description = "厂区管理员手机号码")
    private String magPhone;

    /**
     * 厂区管理员账号
     */
    @Schema(description = "厂区管理员账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "厂区管理员账号不能为空")
    private String magName;

    /**
     * 厂区面积
     */
    @Schema(description = "厂区面积")
    private String area;

    /**
     * 厂区类型编码
     */
    @Schema(description = "厂区类型编码")
    private String areaNumber;

    /**
     * 厂区类型：居住建筑、公共建筑、工业建筑等等
     */
    @Schema(description = "厂区类型：居住建筑、公共建筑、工业建筑等等")
    private String areaType;

    /**
     * 网格坐标（多个坐标组成一个闭环区域）
     */
    @Schema(description = "网格坐标")
    private String coordinate;

    /**
     * 地址
     */
    @Schema(description = "地址")
    // @LogTag(name = "位置")
    @OpLogField(name = "位置")
    private String addr;

    /**
     * 纬度
     */
    @Schema(description = "纬度")
    private String lat;

    /**
     * 经度
     */
    @Schema(description = "经度")
    private String lng;

    /**
     * 备注
     */
    @Schema(description = "备注")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 厂区类型id
     */
    @Schema(description = "厂区类型id")
    private String modelId;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 绑定的员工id
     */
    @Schema(description = "绑定的员工id")
    private String employeeId;

}
