package com.yelink.dfs.entity.pack;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @author sunwu
 * @Date 2023/3/5 17:04
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_package_box_mac_sn_relation")
public class PackageBoxMacSnRelationEntity extends Model<PackageBoxMacSnRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * sn码
     */
    @Schema(description = "sn码")
    @TableField(value = "nameplate_sn")
    private String nameplateSn;

    /**
     * 箱id
     */
    @Schema(description = "箱id")
    @TableField(value = "box_id")
    private Integer boxId;
    /**
     * 箱编号
     */
    @Schema(description = "箱编号")
    @TableField(value = "box_number")
    private String boxNumber;

    /**
     * 数量
     */
    @Schema(description = "数量")
    @TableField(value = "num")
    private Double num;


    /**
     * 创建时间,扫码时间
     */
    @Schema(description = "创建时间,扫码时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}
