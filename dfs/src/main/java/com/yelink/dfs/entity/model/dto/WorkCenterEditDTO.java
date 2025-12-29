package com.yelink.dfs.entity.model.dto;

import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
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
public class WorkCenterEditDTO {
    /**
     * 工作中心实体
     */
    @Schema(description = "工作中心实体")
    private WorkCenterEntity workCenterEntity;

    /**
     * 新增关联的制造单元
     */
    @Schema(description = "新增关联的制造单元")
    private List<Integer> addLineIds;

    /**
     * 解除关联的制造单元
     */
    @Schema(description = "解除关联的制造单元")
    private List<Integer> deleteLineIds;

    /**
     * 新增关联的班组
     */
    @Schema(description = "新增关联的班组")
    private List<Integer> addTeamIds;

    /**
     * 删除关联的班组
     */
    @Schema(description = "删除关联的班组")
    private List<Integer> deleteTeamIds;



    /**
     * 新增关联的设备
     */
    @Schema(description = "新增关联的设备")
    private List<Integer> addDeviceIds;

    /**
     * 删除关联的设备
     */
    @Schema(description = "删除关联的设备")
    private List<Integer> deleteDeviceIds;

    /**
     * 新增关联资源的班组
     */
    @Schema(description = "新增关联资源的班组")
    private List<Integer> addRelevanceTeamIds;


    /**
     * 删除关联资源的班组
     */
    @Schema(description = "删除关联资源的班组")
    private List<Integer> deleteRelevanceTeamIds;

    /**
     * 新增关联资源的设备
     */
    @Schema(description = "新增关联资源的设备")
    private List<Integer> addRelevanceDeviceIds;


    /**
     * 删除关联资源的设备
     */
    @Schema(description = "删除关联资源的设备")
    private List<Integer> deleteRelevanceDeviceIds;

    /**
     * 新增关联资源的制造单元
     */
    @Schema(description = "新增关联资源的制造单元")
    private List<Integer> addRelevanceLineIds;


    /**
     * 删除关联资源的制造单元
     */
    @Schema(description = "删除关联资源的制造单元")
    private List<Integer> deleteRelevanceLineIds;
}
