package com.yelink.dfs.entity.node;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2022-04-24 16:58
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_node_process_report_record")
public class NodeProcessReportRecordEntity extends Model<NodeProcessReportRecordEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 订单编号
     */
    @TableField(value = "sale_order_number")
    private String saleOrderNumber;

    /**
     * 物料编码
     */
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    //@TableField(value = "material_name")
    //private String materialName;

    /**
     * 节点定义配置代号
     */
    @TableField(value = "node_configure_code")
    private String nodeConfigureCode;

    /**
     * 节点编号
     */
    @TableField(value = "node_definition_code")
    private String nodeDefinitionCode;

    /**
     * 节点名称
     */
    @TableField(value = "node_definition_name")
    private String nodeDefinitionName;

    /**
     * 上报子类型
     */
    @TableField(value = "report_sub_type")
    private String reportSubType;

    /**
     * 状态
     */
    @TableField(value = "state")
    private Integer state;
    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String stateName;

    /**
     * 进度
     */
    @TableField(value = "process")
    private Double process;

    /**
     * 数据json
     */
    @TableField(value = "data_json")
    private String dataJson;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    private String createBy;
    /**
     * 创建人
     */
    @TableField(exist = false)
    private String createByName;

    /**
     * 修改人
     */
    @TableField(value = "update_by")
    private String updateBy;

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

    /**
     * 字段信息
     */
    @TableField(exist = false)
    private List<FieldValueDTO> fields;

    /**
     * 完成日期(大屏使用)
     */
    @TableField(exist = false)
    private String finishDate;

    /**
     * 物料字段
     */
    @TableField(exist = false)
    private MaterialEntity materialFields;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
