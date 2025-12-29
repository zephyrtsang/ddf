package com.yelink.dfs.entity.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Optional;

/**
 * @description: 级联选择器返回实体类
 * @author: zengfu
 * @create: 2020-07-02 14:21
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TargetGroupModelDTO {
    @Schema(description = "模型ID")
    private Integer modelId;
    @Schema(description = "类型")
    private String type;
    @Schema(description = "编码")
    private String code;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "频率")
    private Integer frequency;
    @Schema(description = "频率单位")
    private String frequencyUnit;
    @Schema(description = "数据来源类型")
    private String dataSourceTypeName;
    @Schema(description = "是否启用")
    private Boolean enable;

    @Schema(description = "指标组")
    private List<TargetGroupModelDTO> children;

    @Schema(description = "表名")
    private String tableName;

    @Schema(description = "表备注")
    private String tableRemark;
    @Schema(description = "表字段")
    private List<TableEntity> tableConfigs;

    @Schema(description = "是否有告警配置")
    private Boolean hasAlarmConfig;
    @Schema(description = "表字段集合")
    private List<TableEntity> columns;
    @Schema(description = "表字段名集合，用于过滤")
    private List<String> columnNames;
    @Schema(description = "表字段备注集合，用于过滤")
    private List<String> columnRemarks;
    @Schema(description = "查询的sql")
    private String selectSql;

    private Boolean isInstance;

    public Boolean getInstance() {
        return Optional.ofNullable(isInstance).orElse(false);
    }
}
