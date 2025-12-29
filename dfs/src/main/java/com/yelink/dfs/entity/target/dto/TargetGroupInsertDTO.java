package com.yelink.dfs.entity.target.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.sys.dto.TableCreateOrUpdateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;


/**
 * 新增指标组
 * @author zengzhengfu
 * @Date 2021-03-08 09:44
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TargetGroupInsertDTO {

    /**
     * 指标模型id
     */
    private String targetModelId;
    /**
     * 指标名
     */
    private String targetName;

    /**
     * 指标中文名
     */
    private String targetCnname;

    /**
     * 模型id
     */
    private Integer modelId;

    /**
     * 方法名
     */
    private String methodName;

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

    /**
     * 来源
     */
    private String source = "自动";

    /**
     * 是否为添加指标(1-添加手动指标 2-添加自动指标 3-添加现有指标 4-添加组合指标)
     */
    private String isAddTarget = "2";

    /**
     * 操作用户
     */
    private String username = getUsername();

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 数据来源类型
     */
    private String dataSourceType;

    /**
     * 表
     */
    private TableCreateOrUpdateDTO tableDTO;

    /**
     * api转换名称
     */
    private Integer apiTransformId;

}
