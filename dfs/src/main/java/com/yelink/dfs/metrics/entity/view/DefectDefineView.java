package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import lombok.*;

import java.util.Date;

/**
 * 不良定义（视图）
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "不良定义", modelCode = "qualityTarget", hidden = true)
@MetricsView(sql ="""
        select
            dd.defect_id,
            dd.defect_code,
            dd.defect_name,
            dd.defect_type as defect_type_code,
            d.name as defect_type_name,
            COALESCE(
                    CASE state
                            WHEN 0 THEN '创建'
                            WHEN 1 THEN '生效'
                            END,
                    NULL
            ) AS state_name,
            dd.description,
            dd.involve_defects,
            dd.remark,
            dd.create_time
        from dfs.dfs_defect_define dd
        left join dfs.dfs_dict d on dd.defect_type = d.code
        where d.type = 'defectType'
""")
@TableName(value = "v_defect_define", schema = "dfs_metrics")
public class DefectDefineView {

    @MetricsColumn(comment = "不良定义id", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("defect_id")
    private Integer defectId;

    @MetricsColumn(comment = "不良定义编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("defect_code")
    private Integer defectCode;

    @MetricsColumn(comment = "不良定义名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("defect_name")
    private Integer defectName;

    @MetricsColumn(comment = "不良定义类型编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("defect_type_code")
    private String defectTypeCode;

    @MetricsColumn(comment = "不良定义类型名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("defect_type_name")
    private String defectTypeName;

    @MetricsColumn(comment = "状态", filedDefine = FieldDefine.DIMENSION)
    @TableField("state_name")
    private String stateName;

    @MetricsColumn(comment = "描述", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("description")
    private String description;

    @MetricsColumn(comment = "涉及缺陷", remark = "多个,分割", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("involve_defects")
    private String involveDefects;

    @MetricsColumn(comment = "备注", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("remark")
    private String remark;

    @MetricsColumn(comment = "创建时间", filedDefine = FieldDefine.ATTACHMENT)
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}