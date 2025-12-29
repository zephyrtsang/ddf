package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import lombok.*;

/**
 * 不良定义类型（视图）
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "不良定义类型", modelCode = "qualityTarget", hidden = true)
@MetricsView(sql ="""
        select
            code as defect_type_code,
            name as defect_type_name
        from dfs.dfs_dict
        where type = 'defectType'
""")
@TableName(value = "v_defect_define_type", schema = "dfs_metrics")
public class DefectDefineTypeView {

    @MetricsColumn(comment = "不良定义类型编码", filedDefine = FieldDefine.DIMENSION)
    @TableField("defect_type_code")
    private String defectTypeCode;

    @MetricsColumn(comment = "不良定义类型名称", filedDefine = FieldDefine.DIMENSION)
    @TableField("defect_type_name")
    private String defectTypeName;
}