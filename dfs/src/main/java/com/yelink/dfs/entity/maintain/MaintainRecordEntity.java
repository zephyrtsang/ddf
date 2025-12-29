package com.yelink.dfs.entity.maintain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_maintain_record")
public class MaintainRecordEntity extends Model<MaintainRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Integer recordId;

    /**
     * 记录号 (旧: 流水号)
     */
    @TableField(value = "serial_number")
    private String serialNumber;

    /**
     * 流水码 (旧: 条码号)
     */
    @TableField(value = "bar_code")
    private String barCode;

    /**
     * 维修方案id
     */
    @TableField(value = "scheme_id")
    private Integer schemeId;

    /**
     * 维修定义id
     */
    @TableField(value = "maintain_id")
    private Integer maintainId;

    /**
     * 维修定义名称
     */
    @TableField(value = "maintain_name")
    private String maintainName;

    /**
     * 维修定义类型
     */
    @TableField(value = "maintain_type")
    private String maintainType;

    /**
     * 故障类型
     */
    @TableField(value = "fault_type")
    private String faultType;

    /**
     * 工单号
     */
    @TableField(value = "work_order")
    private String workOrder;

    /**
     * 关联上报位置id
     */
    @TableField(value = "fid")
    private Integer fid;

    /**
     * 关联上报位置
     */
    @TableField(value = "fname")
    private String fname;

    /**
     * 关联上报班组id
     */
    @TableField(value = "team_id")
    private Integer teamId;

    /**
     * 关联上报班组名称
     */
    @TableField(exist = false)
    private String teamName;

    /**
     * 备注说明
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 图片地址
     */
    @TableField(value = "pic_url")
    private String picUrl;

    /**
     * 扫码记录id
     */
    @TableField(value = "code_record_id")
    private Integer codeRecordId;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;


    /**
     * 不良ID
     */
    @TableField(value = "defect_id")
    private Integer defectId;

    /**
     * 不良代号
     */
    @TableField(exist = false)
    private String defectCode;

    /**
     * 不良名称
     */
    @TableField(exist = false)
    private String defectName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    @TableField(value = "maintain_result_type")
    private Integer maintainResultType;

    @TableField(exist = false)
    private String maintainResultTypeName;

    @TableField(value = "back_craft_procedure_id")
    private Integer backCraftProcedureId;

    @TableField(value = "back_procedure_id")
    private Integer backProcedureId;

    @TableField(exist = false)
    private String backCraftProcedureName;

    /**
     * 维修定义类型
     */
    @TableField(exist = false)
    private String maintainTypeName;

    /**
     * 故障类型
     */
    @TableField(exist = false)
    private String faultTypeName;

    /**
     * 创建人
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * 修改人
     */
    @TableField(exist = false)
    private String updateByName;

    /**
     * 故障工位
     */
    @TableField(exist = false)
    private List<Integer> faultFids;

    /**
     * 故障工位名称
     */
    @TableField(exist = false)
    private List<String> faultFnames;

    /**
     * 故障工位名称
     */
    @TableField(exist = false)
    private String faultFname;

    /**
     * 图片
     */
    @TableField(exist = false)
    private List<String> picUrls;

    /**
     * 是否有来料反馈
     */
    @TableField(exist = false)
    private Boolean isFeedback;

    /**
     * 物料名称
     */
    @TableField(exist = false)
    private String materialName;
    /**
     * 物料编码
     */
    @TableField(exist = false)
    private String materialCode;
    /**
     * 工单号名称
     */
    @TableField(exist = false)
    private String workOrderName;
    /**
     * 工厂型号
     */
    @TableField(exist = false)
    private String factoryModel;
    /**
     * 生产订单号
     */
    @TableField(exist = false)
    private String productOrderNumber;
    /**
     * 销售订单号
     */
    @TableField(exist = false)
    private String saleOrderNumber;

    /**
     * 物料规格
     */
    @TableField(exist = false)
    private String standard;

    @Schema(description = "工作中心id")
    @TableField(exist = false)
    private Integer workCenterId;

    @Schema(description = "工作中心")
    @TableField(exist = false)
    private String workCenterName;

    @Schema(description = "工序 (多个','分隔)")
    @TableField(exist = false)
    private String procedureName;

    @Schema(description = "问题物料原始码(多个','分隔)")
    @TableField(exist = false)
    private String replaceMaterials;

    @Schema(description = "问题物料名称(多个','分隔)")
    @TableField(exist = false)
    private String replaceMaterialNames;
    @Override
    public Serializable pkVal() {
        return this.recordId;
    }

}
