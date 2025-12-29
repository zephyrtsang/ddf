package com.yelink.dfs.metrics.entity.view;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.metrics.core.constant.annotations.MetricsColumn;
import com.yelink.metrics.core.constant.annotations.MetricsInfo;
import com.yelink.metrics.core.constant.annotations.MetricsView;
import com.yelink.metrics.core.constant.enums.FieldDefine;
import com.yelink.metrics.core.constant.enums.TimeDimension;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 质检记录（视图）
 * <p>{@link MetricsInfo} 指标表相关信息</p>
 * <p>{@link MetricsView} 视图相关信息</p>
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "质检记录", modelCode = "qualityTarget")
@MetricsView(sql =
        "SELECT \n" +
                "    ur.serial_number, -- 记录号\n" +
                "    ur.sequence_id,  -- 流水码\n" +
                "    ur.abnormal_name, -- 不良项目\n" +
                "    d.name AS defect_name, -- 不良类型\n" +
                "    COALESCE( \n" +
                "        CASE ur.state \n" +
                "            WHEN 0 THEN '已处理' \n" +
                "            WHEN 1 THEN '未处理' \n" +
                "        END, \n" +
                "        NULL \n" +
                "    ) AS state_name, -- 状态\n" +
                "    ur.work_order_number, -- 工单名称\n" +
                "    ur.work_order_name, -- 生产工单号\n" +
                "    wo.product_order_number, -- 关联生产订单\n" +
                "    wo.sale_order_number,  -- 关联销售订单\n" +
                "    wo.work_center_name,  -- 工作中心    \n" +
                "    ur.production_basic_unit_name, -- 生产基本单元\n" +
                "    ur.relevance_resource_name, -- 关联资源\n" +
                "    wop.craft_procedure_names,-- 工序\n" +
                "    wo.material_code, -- 物料编码\n" +
                "    m.name AS material_name,  -- 物料名称\n" +
                "    m.standard AS material_standard, -- 物料规格\t\n" +
                "    ur.fname,\n" +
                "    u.nick_name AS `operator`, -- 操作员\n" +
                "    ur.create_date AS create_time, -- 质检时间\n" +
                "    CASE \n" +
                "        WHEN JSON_UNQUOTE(JSON_EXTRACT(md_info.json_result, '$.names')) = 'null' \n" +
                "        THEN NULL\n" +
                "        ELSE JSON_UNQUOTE(JSON_EXTRACT(md_info.json_result, '$.names'))\n" +
                "    END AS maintain_names, -- 维修代号\n" +
                "    CASE \n" +
                "        WHEN JSON_UNQUOTE(JSON_EXTRACT(md_info.json_result, '$.codes')) = 'null' \n" +
                "        THEN NULL\n" +
                "        ELSE JSON_UNQUOTE(JSON_EXTRACT(md_info.json_result, '$.codes'))\n" +
                "    END AS maintain_codes, -- 维修名称\n" +
                "    ur.remark,  -- 备注信息\n" +
                "    ur.record_work_order_unqualified_extend_one,  -- 质检记录扩展字段1\n" +
                "    ur.record_work_order_unqualified_extend_two,  -- 质检记录扩展字段2\n" +
                "    ur.record_work_order_unqualified_extend_three, -- 质检记录扩展字段3\n" +
                "    ur.record_work_order_unqualified_extend_four, -- 质检记录扩展字段4\n" +
                "    ur.record_work_order_unqualified_extend_five -- 质检记录扩展字段5\n" +
                "    FROM dfs.dfs_record_work_order_unqualified ur\n" +
                "    LEFT JOIN dfs.dfs_dict d on d.type = 'defectType' and d.code = ur.defect_type\n" +
                "    LEFT JOIN dfs.dfs_work_order wo on wo.work_order_number = ur.work_order_number\n" +
                "    LEFT JOIN (\n" +
                "        SELECT \n" +
                "            work_order_number,\n" +
                "            GROUP_CONCAT(DISTINCT craft_procedure_name SEPARATOR ', ') AS craft_procedure_names\n" +
                "        FROM dfs_work_order_procedure_relation\n" +
                "        GROUP BY work_order_number\n" +
                "    ) wop ON wop.work_order_number = ur.work_order_number\t\n" +
                "    LEFT JOIN dfs.dfs_material m on m.`code` = wo.material_code\t\n" +
                "    LEFT JOIN dfs.sys_users u on u.user_name = ur.create_by\n" +
                "    LEFT JOIN LATERAL (\n" +
                "        SELECT \n" +
                "            JSON_OBJECT(\n" +
                "                'names', GROUP_CONCAT(md.maintain_name SEPARATOR ', '),\n" +
                "                'codes', GROUP_CONCAT(md.maintain_code SEPARATOR ', ')\n" +
                "            ) AS json_result\n" +
                "        FROM dfs_maintain_define md\n" +
                "        WHERE FIND_IN_SET(md.maintain_id, REPLACE(ur.maintain_ids, ' ', '')) > 0\n" +
                "    ) md_info ON 1=1")
@TableName(value = "v_dimension_unqualified_record", schema = "dfs_metrics")
public class UnqualifiedRecordView {

    @MetricsColumn(comment = "记录号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "serial_number")
    private String serialNumber;

    @MetricsColumn(comment = "流水码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "sequence_id")
    private String sequenceId;

    @MetricsColumn(comment = "不良项目", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "abnormal_name")
    private String abnormalName;

    @MetricsColumn(comment = "不良类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_name")
    private String defectName;

    @MetricsColumn(comment = "状态", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "state_name")
    private String stateName;

    @MetricsColumn(comment = "工单名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_name")
    private String workOrderName;

    @MetricsColumn(comment = "关联生产订单", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "关联销售订单", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @MetricsColumn(comment = "工作中心", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "生产基本单元", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @MetricsColumn(comment = "关联资源", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "relevance_resource_name")
    private String relevanceResourceName;

    @MetricsColumn(comment = "工序", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "craft_procedure_names")
    private String craftProcedureNames;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @MetricsColumn(comment = "物料规格", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_standard")
    private String materialStandard;

    @MetricsColumn(comment = "工位名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "fname")
    private String fname;

    @MetricsColumn(comment = "操作员", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "operator")
    private String operator;

    @MetricsColumn(comment = "质检时间", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "create_time")
    private Date createTime;

    @MetricsColumn(comment = "维修代号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "maintain_names")
    private String maintainNames;

    @MetricsColumn(comment = "维修名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "maintain_codes")
    private String maintainCodes;

    @MetricsColumn(comment = "备注信息", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "remark")
    private String remark;

    @MetricsColumn(comment = "质检记录扩展字段1", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "record_work_order_unqualified_extend_one")
    private String extendOne;

    @MetricsColumn(comment = "质检记录扩展字段2", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "record_work_order_unqualified_extend_two")
    private String extendTwo;

    @MetricsColumn(comment = "质检记录扩展字段3", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "record_work_order_unqualified_extend_three")
    private String extendThree;

    @MetricsColumn(comment = "质检记录扩展字段4", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "record_work_order_unqualified_extend_four")
    private String extendFour;

    @MetricsColumn(comment = "质检记录扩展字段5", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "record_work_order_unqualified_extend_five")
    private String extendFive;
}