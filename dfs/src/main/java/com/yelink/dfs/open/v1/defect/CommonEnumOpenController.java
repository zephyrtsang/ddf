package com.yelink.dfs.open.v1.defect;

import com.yelink.dfs.constant.defect.DefectDefineStateEnum;
import com.yelink.dfs.constant.defect.DefectRelatedTypeEnum;
import com.yelink.dfs.constant.defect.DefectSchemeStatusEnum;
import com.yelink.dfs.constant.defect.DefectSchemeTypeEnum;
import com.yelink.dfs.constant.maintain.MaintainDefineStateEnum;
import com.yelink.dfs.constant.maintain.MaintainRelatedTypeEnum;
import com.yelink.dfs.constant.maintain.MaintainSchemeStatusEnum;
import com.yelink.dfs.constant.maintain.MaintainSchemeTypeEnum;
import com.yelink.dfs.entity.defect.dto.StateEnumDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * @author shiqidi
 */
@Tag(name = "工作中心/V1/质检和维修状态枚举接口")
@Slf4j
@RequestMapping("/v1/open/enums")
public class CommonEnumOpenController {

    /**
     * #######################不良##########################
     */
    @Operation(summary = "查询不良定义状态列表")
    @GetMapping("/defect/define/state/list")
    public Result<List<StateEnumDTO>> getDefineStates() {
        DefectDefineStateEnum[] values = DefectDefineStateEnum.values();
        List<StateEnumDTO> list = new ArrayList<>(values.length);
        for (DefectDefineStateEnum typeEnum : values) {
            list.add(StateEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }


    @Operation(summary = "查询工位质检方案状态列表")
    @GetMapping("/defect/scheme/state/list")
    public Result<List<StateEnumDTO>> getDefectSchemeStates() {
        DefectSchemeStatusEnum[] values = DefectSchemeStatusEnum.values();
        List<StateEnumDTO> list = new ArrayList<>(values.length);
        for (DefectSchemeStatusEnum typeEnum : values) {
            list.add(StateEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }

    @Operation(summary = "查询工位质检方案类型列表")
    @GetMapping("/defect/scheme/type/list")
    public Result<List<TypeEnumDTO>> getSchemeTypes() {
        DefectSchemeTypeEnum[] values = DefectSchemeTypeEnum.values();
        List<TypeEnumDTO> list = new ArrayList<>(values.length);
        for (DefectSchemeTypeEnum typeEnum : values) {
            list.add(TypeEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }


    @Operation(summary = "查询工位质检方案关联类型列表")
    @GetMapping("defect/related/type/list")
    public Result<List<TypeEnumDTO>> getRelatedTypes() {
        DefectRelatedTypeEnum[] values = DefectRelatedTypeEnum.values();
        List<TypeEnumDTO> list = new ArrayList<>(values.length);
        for (DefectRelatedTypeEnum typeEnum : values) {
            list.add(TypeEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }


    /**
     * #######################维修##########################
     */
    @Operation(summary = "查询维修定义状态列表")
    @GetMapping("/maintain/define/state/list")
    public Result<List<StateEnumDTO>> getMaintainStates() {
        MaintainDefineStateEnum[] values = MaintainDefineStateEnum.values();
        List<StateEnumDTO> list = new ArrayList<>(values.length);
        for (MaintainDefineStateEnum typeEnum : values) {
            list.add(StateEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }


    @Operation(summary = "查询维修方案状态列表")
    @GetMapping("/maintain/scheme/state/list")
    public Result<List<StateEnumDTO>> getMaintainSchemeStates() {
        MaintainSchemeStatusEnum[] values = MaintainSchemeStatusEnum.values();
        List<StateEnumDTO> list = new ArrayList<>(values.length);
        for (MaintainSchemeStatusEnum typeEnum : values) {
            list.add(StateEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }

    @Operation(summary = "查询维修方案类型列表")
    @GetMapping("/maintain/scheme/type/list")
    public Result<List<TypeEnumDTO>> getMaintainSchemeTypes() {
        MaintainSchemeTypeEnum[] values = MaintainSchemeTypeEnum.values();
        List<TypeEnumDTO> list = new ArrayList<>(values.length);
        for (MaintainSchemeTypeEnum typeEnum : values) {
            list.add(TypeEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }


    @Operation(summary = "查询维修方案关联类型列表")
    @GetMapping("/maintain/related/type/list")
    public Result<List<TypeEnumDTO>> getMaintainRelatedTypes() {
        MaintainRelatedTypeEnum[] values = MaintainRelatedTypeEnum.values();
        List<TypeEnumDTO> list = new ArrayList<>(values.length);
        for (MaintainRelatedTypeEnum typeEnum : values) {
            list.add(TypeEnumDTO.builder().code(typeEnum.getCode()).name(typeEnum.getName()).build());
        }
        return Result.success(list);
    }
}
