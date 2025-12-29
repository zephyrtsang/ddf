package com.yelink.dfs.open.v2.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.model.LineFileEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;


/**
 * 工单绑定的客户对象
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProductionLineListVO {

    @Schema(description = "制造单元id")
    private Integer productionLineId;

    @Schema(description = "制造单元编号")
    private String productionLineCode;

    @Schema(description = "制造单元名称")
    private String name;

    @Schema(description = "厂区id")
    private Integer aid;

    @Schema(description = "车间id")
    private Integer gid;

    @Schema(description = "车间名称")
    public String gname;

    @Schema(description = "工作中心id")
    private Integer workCenterId;

    @Schema(description = "工作中心名称")
    private String workCenterName;

    @Schema(description = "制造单元类型ID")
    private Integer modelId;

    @Schema(description = "制造单元类型名称")
    public String modelName;

    @Schema(description = "负责人账户")
    private String magName;

    @Schema(description = "负责人姓名")
    private String magNickname;

    @Schema(description = "负责人电话")
    private String magPhone;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createDate;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateDate;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "制造单元附件地址列表")
    private List<LineFileEntity> lineFileUrlList;

    @Schema(description = "绑定的员工账号")
    private List<ProductionLineEmployeeVO> employeeList;

    @Schema(description = "正在生产的工单列表")
    private List<String> producingWorkOrderList;

}
