package com.yelink.dfscommon.dto.wms;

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
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Author: fqx
 * @Date: 2023-10-19-15:45
 * @Description:
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("wms_stock_type")
public class StockTypeDTO extends Model<StockTypeDTO> {
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    @Schema(description = "单据类型")
    @TableField(value = "stock_type_code")
    private String stockTypeCode;
    @Schema(description = "单据类型名称")
    @TableField(value = "stock_type_name")
    private String stockTypeName;
    @Schema(description = "出入库类型")
    @TableField(value = "type_code")
    private String typeCode;
    @Schema(description = "出入库类型名称")
    @TableField(value = "type_name")
    private String typeName;
    @Schema(description = "0启用,1停用")
    @TableField(value = "state")
    private String state;
    @TableField(value = "create_by")
    private String createBy;
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @TableField(exist = false)
    private Integer current;
    @TableField(exist = false)
    private Integer size;
}
