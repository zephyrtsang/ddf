package com.yelink.dfs.entity.target.dto;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.sys.dto.TableCreateOrUpdateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 更新指标组
 * @author zengzhengfu
 * @Date 2021-03-08 09:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TargetGroupUpdateDTO extends Model<TargetGroupUpdateDTO> {

    /**
     * id
     */
    private Integer targetModelId;

    /**
     * 指标名
     */
    private String targetName;

    /**
     * 模型id
     */
    private Integer modelId;

    /**
     * 指标中文名
     */
    private String targetCnname;

    /**
     * 执行脚本
     */
    private String script;

    /**
     * 采集频率
     */
    private Integer frequency = 1;

    /**
     * 频率单位
     */
    private String frequencyUnit = "m";

    private String unit;

    /**
     * 操作用户
     */
    private String username;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 表
     */
    private TableCreateOrUpdateDTO tableDTO;

    /**
     * api转换名称
     */
    private Integer apiTransformId;

}
