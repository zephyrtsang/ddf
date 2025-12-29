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
 * 维修记录（视图）
 * <p>产品跟学武要这样设计的~</p>
 * <p>{@link MetricsInfo} 指标表相关信息</p>
 * <p>{@link MetricsView} 视图相关信息</p>
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@MetricsInfo(comment = "维修记录", modelCode = "maintainTarget")
@MetricsView(sql =
        "SELECT \n" +
                "    mr.serial_number, -- 记录号\n" +
                "    mr.bar_code,  -- 流水码\n" +
                "    mr.maintain_name, -- 维修项目\n" +
                "    d.name AS maintain_type, -- 维修类型\n" +
                "    dd.defect_code, -- 不良代号  \n" +
                "    dd.defect_name, -- 不良名称     \n" +
                "    mft.maintain_fault_name,-- 问题类别\n" +
                "    COALESCE(\n" +
                "        CASE mr.maintain_result_type\n" +
                "            WHEN 1 THEN '成品'\n" +
                "            WHEN 2 THEN '返修'\n" +
                "            WHEN 3 THEN '报废'\n" +
                "            WHEN 4 THEN '报废-条码复用'\n" +
                "            WHEN 5 THEN '冻结'\n" +
                "        END,\n" +
                "        NULL\n" +
                "    ) AS maintain_result_type_name, -- 维修结果\n" +
                "    mr.create_time, -- 维修时间\n" +
                "    (\n" +
                "     SELECT \n" +
                "        GROUP_CONCAT(f.fname SEPARATOR ', ') \n" +
                "     FROM dfs.dfs_maintain_record_facilities mrf \n" +
                "     JOIN dfs_facilities f ON mrf.fid = f.fid \n" +
                "     WHERE mrf.record_id = mr.record_id\n" +
                "    ) AS relate_facility_names, -- 关联故障工位\n" +
                "    wop.craft_procedure_names,-- 工序\n" +
                "    p.`name` AS back_procedure_name, -- 返回工序\n" +
                "    mr.work_order AS work_order_number, -- 生产工单号\n" +
                "    wo.work_order_name, -- 工单名称\n" +
                "    wo.product_order_number, -- 关联生产订单\n" +
                "    wo.sale_order_number,  -- 关联销售订单\n" +
                "    wo.material_code, -- 物料编码\n" +
                "    m.name AS material_name,  -- 物料名称\n" +
                "    m.standard AS material_standard, -- 物料规格\n" +
                "    rm.replace_material_names, -- 问题物料原始码\n" +
                "    rm.replace_material_codes, -- 问题物料名称\n" +
                "    wo.work_center_name,  -- 工作中心\n" +
                "    mr.fname AS report_fname, -- 上报位置\n" +
                "    t.team_name AS report_team_name, -- 上报班组\n" +
                "    mr.remark, -- 备注信息\n" +
                "    u.nick_name AS `operator` -- 操作员\n" +
                "FROM dfs.dfs_maintain_record mr\n" +
                "LEFT JOIN dfs.dfs_maintain_define md on md.maintain_id = mr.maintain_id\n" +
                "LEFT JOIN dfs.dfs_dict d on d.type = 'maintainType' and d.code = mr.maintain_type\n" +
                "LEFT JOIN dfs.dfs_maintain_fault_type_define mft on mft.maintain_fault_code = mr.fault_type\n" +
                "LEFT JOIN dfs.dfs_defect_define dd on dd.defect_id = mr.defect_id\n" +
                "LEFT JOIN dfs.dfs_procedure p on p.procedure_id = mr.back_procedure_id\n" +
                "LEFT JOIN dfs.dfs_work_order wo on wo.work_order_number = mr.work_order\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        work_order_number,\n" +
                "        GROUP_CONCAT(DISTINCT craft_procedure_name SEPARATOR ', ') AS craft_procedure_names\n" +
                "    FROM dfs_work_order_procedure_relation\n" +
                "    GROUP BY work_order_number\n" +
                ") wop ON wop.work_order_number = mr.work_order\n" +
                "LEFT JOIN dfs.dfs_material m on m.`code` = wo.material_code\n" +
                "LEFT JOIN (\n" +
                "    SELECT \n" +
                "        code_record_id,\n" +
                "        GROUP_CONCAT(DISTINCT replace_material_name SEPARATOR ', ') AS replace_material_names,\n" +
                "        GROUP_CONCAT(DISTINCT replace_material_code SEPARATOR ', ') AS replace_material_codes\n" +
                "    FROM dfs_material_replace\n" +
                "    GROUP BY code_record_id\n" +
                ") rm ON rm.code_record_id = mr.code_record_id\n" +
                "LEFT JOIN dfs.sys_team t on t.id = mr.team_id\n" +
                "LEFT JOIN dfs.sys_users u on u.user_name = mr.create_by")
@TableName(value = "v_dimension_maintain_record", schema = "dfs_metrics")
public class MaintainRecordView {

    @MetricsColumn(comment = "记录号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "serial_number")
    private String serialNumber;

    @MetricsColumn(comment = "流水码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "bar_code")
    private String barCode;

    @MetricsColumn(comment = "维修项目", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "maintain_name")
    private String maintainName;

    @MetricsColumn(comment = "维修类型", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "maintain_type")
    private String maintainType;

    @MetricsColumn(comment = "不良代号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_code")
    private String defectCode;

    @MetricsColumn(comment = "不良名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "defect_name")
    private String defectName;

    @MetricsColumn(comment = "问题类别", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "maintain_fault_name")
    private String maintainFaultName;

    @MetricsColumn(comment = "维修结果", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "maintain_result_type_name")
    private String maintainResultTypeName;

    @MetricsColumn(comment = "维修时间", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "create_time")
    private Date createTime;

    @MetricsColumn(comment = "关联故障工位", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "relate_facility_names")
    private String relateFacilityNames;

    @MetricsColumn(comment = "工序", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "craft_procedure_names")
    private String craftProcedureNames;

    @MetricsColumn(comment = "返回工序", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "back_procedure_name")
    private String backProcedureName;

    @MetricsColumn(comment = "生产工单号", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    @MetricsColumn(comment = "工单名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_order_name")
    private String workOrderName;

    @MetricsColumn(comment = "关联生产订单", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "product_order_number")
    private String productOrderNumber;

    @MetricsColumn(comment = "关联销售订单", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    @MetricsColumn(comment = "物料编码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_code")
    private String materialCode;

    @MetricsColumn(comment = "物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_name")
    private String materialName;

    @MetricsColumn(comment = "物料规格", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "material_standard")
    private String materialStandard;

    @MetricsColumn(comment = "问题物料原始码", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "replace_material_names")
    private String replaceMaterialNames;

    @MetricsColumn(comment = "问题物料名称", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "replace_material_codes")
    private String replaceMaterialCodes;

    @MetricsColumn(comment = "工作中心", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "work_center_name")
    private String workCenterName;

    @MetricsColumn(comment = "上报位置", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "report_fname")
    private String reportFname;

    @MetricsColumn(comment = "上报班组", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "report_team_name")
    private String reportTeamName;

    @MetricsColumn(comment = "备注信息", filedDefine = FieldDefine.ATTACHMENT)
    @TableField(value = "remark")
    private String remark;

    @MetricsColumn(comment = "操作员", filedDefine = FieldDefine.DIMENSION)
    @TableField(value = "operator")
    private String operator;
}