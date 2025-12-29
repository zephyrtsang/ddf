package com.yelink.dfs.entity.model.dto;

import com.yelink.dfs.entity.capacity.dto.ProductionBasicUnitTypeDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description: 工作中心修改实体类
 * @Author: zhuang
 * @Date: 2022/3/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkCenterSelectDTO {

    /**
     * 厂区ID
     */
    @Schema(description = "厂区ID")
    private Integer id;

    /**
     * 厂区ID
     */
    @Schema(description = "厂区ID")
    private List<Integer> aids;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    private List<Integer> workCenterIds;
    /**
     * 工作中心编码
     */
    @Schema(description = "工作中心编码")
    private String code;
    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String name;
    /**
     * 生产基本单元类型
     */
    @Schema(description = "生产基本单元类型")
    private String type;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnit;

    /**
     * 制造单元类型id
     */
    @Schema(description = "制造单元类型id")
    private String lineModelId;
    /**
     * 是否有开启作业工单
     */
    @Schema(description = "是否有开启作业工单")
    private Boolean isOperation;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer currentPage;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer pageSize;
    /**
     * 是否进行数据隔离
     */
    @Schema(description = "是否进行数据隔离")
    private Boolean isIsolation;
    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 工作中心编码列表
     */
    @Schema(description = "工作中心编码列表")
    private List<String> workCenterCodes;

    @Schema(description = "生产资源类型")
    private List<ProductionBasicUnitTypeDTO> productionBasicUnitTypeDTOS;

}
