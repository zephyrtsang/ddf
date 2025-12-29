package com.yelink.dfs.entity.target.record;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.dto.RecordManualCollectionDTO;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.oplog.formatter.DateFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author xiong
 * @Date 2021-05-21 19:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_record_manual_collection")
public class RecordManualCollectionEntity extends Model<RecordManualCollectionEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设备id
     */
    @TableField(value = "device_id")
    private Integer deviceId;

    /**
     * 操作人
     */
    @TableField(value = "operator")
    @OpLogField(name = "操作人")
    private String operator;
    /**
     * 操作人中文名
     */
    @TableField(exist = false)
    private String operatorName;

    /**
     * 批次号
     */
    @TableField(value = "batch")
    @OpLogField(name = "批次号")
    private String batch;
    /**
     * 批次名称
     */
    @TableField(exist = false)
    private String batchName;


    /**
     * 上报内容
     */
    @TableField(value = "report_content")
    @OpLogField(name = "上报内容")
    private String reportContent;

    /**
     * 上报内容(自动采集指标)
     */
    @TableField(exist = false)
    private List<RecordManualCollectionDTO> report;
    /**
     * 自动采集指标
     */
    @TableField(exist = false)
    private List<TargetModelEntity> automaticTarget;
    /**
     * 批次时间
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @OpLogField(name = "批次时间")
    private Date batchTime;
    /**
     * 上报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @TableField(value = "report_time")
    @OpLogField(name = "上报时间", formatter = DateFormatter.class)
    private Date reportTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "upadte_time")
    private Date upadteTime;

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

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public class Insert {
    }

    public class Update {
    }
}
