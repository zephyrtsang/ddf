package com.yelink.dfscommon.entity.qmsProductInspection;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description: 检验单
 * @Author: shuang
 * @Date: 2024/5/28
 * @Version:
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("qms_inspect")
public class InspectEntity extends Model<InspectEntity> {

    /**
     * 检验单id
     */
    @TableId(value = "id")
    private Integer id;

    /**
     * 检验单编号
     */
    private String code;

    /**
     * InspectTypeEnum
     * 检验类型，来料检验、生产抽检、首检检验等
     */
    private String type;

    @TableField(exist = false)
    private String typeName;

    /**
     * DocumentTypeEnum
     * 关联单据类型
     */
    private String relateDocumentType;

    @TableField(exist = false)
    private String relateDocumentTypeName;

    /**
     * 送检人
     */
    private String inspectPerson;

    @TableField(exist = false)
    private String inspectPersonName;

    /**
     * 送检时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime inspectTime;

    /**
     * InspectStateEnum
     * 状态：创建、生效、完成、取消
     */
    private Integer status;

    @TableField(exist = false)
    private String statusName;

    /**
     * ApprovalStatusEnum
     * 审批状态,不满足审批条件 0 、待审批 1、已审批 2、驳回 3
     */
    private Integer approvalStatus;

    @TableField(exist = false)
    private String approvalStatusName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "finish_time", fill = FieldFill.INSERT)
    private LocalDateTime finishTime;

    /**
     * 创建人
     */
    @TableField(value = "create_By", fill = FieldFill.INSERT)
    private String createBy;

    @TableField(exist = false)
    private String createByName;

    /**
     * 修改人
     */
    @TableField(value = "update_By", fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @TableField(exist = false)
    private String updateByName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 无意义，
     * 列表接口，按物料查询时：resultMap标签中如果不定义类似主键之类的能够区分每一条结果集的字段的话，会引起后面一条数据覆盖前面一条数据
     */
    //@Schema(hidden = true)
    @TableField(exist = false)
    private Integer extId;

    @TableField(exist = false)
    private InspectMaterialEntity material;

    @TableField(exist = false)
    private List<InspectMaterialEntity> materials;
}
