package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author yangyang
 * @Date 2022/1/6 16:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_line_file")
public class LineFileEntity extends Model<LineFileEntity> {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 产线id
     */
    @TableField(value = "production_line_id")
    @OpLogField(name = "产线id")
    private Integer productionLineId;

    /**
     * 产线附件
     */
    @TableField(value = "file")
    @OpLogField(name = "产线附件")
    private String file;

    /**
     * 附件上传时间
     */
    @TableField(value = "upload_file_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @OpLogField(name = "附件上传时间")
    private Date uploadFileTime;

    /**
     * 产线附件名称
     */
    @TableField(value = "file_name")
    @OpLogField(name = "产线附件名称", isKey = true)
    private String fileName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
