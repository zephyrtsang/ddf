package com.yelink.dfs.open.v1.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.config.dto.BusinessUnitConfDTO;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.BusinessConfigEntity;
import com.yelink.dfscommon.entity.dfs.BusinessConfigValueEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@Tag(name = "配置中心/V1/业务配置接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/business/config")
public class BusinessConfigOpenController extends BaseController {

    private final BusinessConfigService businessConfigService;
    private final BusinessConfigValueService businessConfigValueService;

    /**
     * 查询某节点以下的配置树
     *
     * @param dto 某节点的全路径编码
     * @return List<BusinessConfigEntity> 配置树结构
     */
    @Operation(summary = "查询某节点以下的配置树", description = "查询某节点以下的配置树")
    @PostMapping("/tree")
    public Result<List<BusinessConfigEntity>> getTreeByFullPathCode(@RequestBody FullPathCodeDTO dto) {
        List<BusinessConfigEntity> options = businessConfigService.getTreeByFullPathCode(dto.getFullPathCode(), false);
        return Result.success(options);
    }

    /**
     * 查询某节点以下的配置树，包含配置值
     *
     * @param dto 某节点的全路径编码
     * @return List<BusinessConfigEntity> 配置树结构
     */
    @Operation(summary = "查询某节点以下的配置树，包含配置值", description = "查询某节点以下的配置树，包含配置值")
    @PostMapping("/value/tree")
    public Result<List<BusinessConfigEntity>> getValueTreeByFullPathCode(@RequestBody FullPathCodeDTO dto) {
        List<BusinessConfigEntity> options = businessConfigService.getTreeByFullPathCode(dto.getFullPathCode(), true);
        return Result.success(options);
    }

    /**
     * 根据ID查询配置详情
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "配置ID")
    })
    @Operation(summary = "根据ID查询配置详情", description = "根据ID查询配置详情")
    @GetMapping("/detail/{id}")
    public Result<BusinessConfigEntity> detail(@PathVariable(value = "id") Integer id) {
        return Result.success(businessConfigService.getEntityById(id));
    }

    /**
     * 根据编码查询配置详情
     *
     * @return
     */
    @Operation(summary = "根据编码查询配置详情", description = "根据编码查询配置详情")
    @PostMapping("/detail")
    public Result<BusinessConfigEntity> detailByFullPathCode(@RequestBody FullPathCodeDTO dto) {
        BusinessConfigEntity one = businessConfigService.lambdaQuery().select(BusinessConfigEntity::getId)
                .eq(BusinessConfigEntity::getFullPathCode, dto.getFullPathCode()).one();
        if (one != null) {
            return Result.success(businessConfigService.getEntityById(one.getId()));
        }
        return Result.success();
    }

    /**
     * 更新配置
     */
    @Operation(summary = "更新配置", description = "更新配置")
    @PutMapping("/update")
    @Transactional(rollbackFor = Exception.class)
    public Result update(@RequestBody BusinessConfigEntity configEntity) {
        configEntity.setUpdateTime(new Date());
        List<BusinessConfigValueEntity> valueList = configEntity.getValueList();
        // 校验数据必须为json格式
        businessConfigService.verifyData(valueList);
        businessConfigService.updateById(configEntity);
        // 删除旧配置值
        businessConfigValueService.lambdaUpdate().eq(BusinessConfigValueEntity::getConfigFullPathCode, configEntity.getFullPathCode()).remove();
        // 保存新配置值
        valueList.forEach(o -> o.setId(null));
        businessConfigValueService.saveBatch(valueList);
        return Result.success(configEntity);
    }

    /**
     * 新增配置
     */
    @Operation(summary = "新增配置", description = "新增配置")
    @PostMapping("/insert")
    public Result add(@RequestBody BusinessConfigEntity configEntity) {
        configEntity.setCreateTime(new Date());
        configEntity.setUpdateTime(new Date());
        businessConfigService.saveEntity(configEntity);
        return Result.success(configEntity.getId());
    }

    /**
     * 根据ID删除配置
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "配置ID")
    })
    @Operation(summary = "根据ID删除配置", description = "根据ID删除配置")
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable(value = "id") Integer id) {
        businessConfigService.deleteById(id);
        return Result.success();
    }

    /**
     * 根据code先删除再保存配置值
     */
    @Operation(summary = "根据code先删除再保存配置值", description = "根据code先删除再保存配置值")
    @PostMapping("/delete/after/add/by/code")
    public Result deleteAfterAddByCode(@RequestBody BusinessConfigEntity configEntity) {
        BusinessConfigEntity businessConfigEntity = businessConfigService.lambdaQuery()
                .eq(BusinessConfigEntity::getFullPathCode, configEntity.getFullPathCode())
                .last("limit 1")
                .one();
        if (businessConfigEntity != null) {
            businessConfigService.deleteById(businessConfigEntity.getId());
        }
        configEntity.setCreateTime(new Date());
        configEntity.setUpdateTime(new Date());
        businessConfigService.saveEntity(configEntity);
        return Result.success(configEntity.getId());
    }

    /**
     * 查询某节点下的配置值，并包装成map返回，value是json格式数据
     *
     * @return
     */
    @Operation(summary = "查询某节点下的配置值，并包装成map返回，value是json格式数据", description = "查询某节点下的配置值，并包装成map返回，value是json格式数据")
    @PostMapping("/value/map")
    public Result<Map<String, String>> getValueMap(@RequestBody FullPathCodeDTO dto) {
        return Result.success(businessConfigService.getValueMap(dto));
    }

    /**
     * 查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值
     *
     * @return
     */
    @Operation(summary = "查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值", description = "查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值")
    @PostMapping("/get/all/value/list")
    public Result<List<BusinessConfigValueEntity>> getAllValueList(@RequestBody FullPathCodeDTO dto) {
        return Result.success(businessConfigValueService.getAllValueList(dto.getFullPathCode()));
    }

    /**
     * 根据全路径查询配置值
     *
     * @return
     */
    @Operation(summary = "根据全路径查询配置值")
    @PostMapping("/value")
    public Result<String> getValue(@RequestBody FullPathCodeDTO dto) {
        return Result.success(businessConfigValueService.getValue(dto.getFullPathCode()));
    }
    @Operation(summary = "根据全路径查询配置值")
    @PostMapping("/value2")
    public Result<String> getValue2(@RequestBody FullPathCodeDTO dto) {
        return Result.success(businessConfigValueService.getValue(dto.getFullPathCode()), String.class);
    }

    /**
     * 业务配置-获取业务单元配置
     *
     * @param
     * @return
     */
    @Operation(summary = "查询业务单元配置", description = "查询业务单元配置")
    @GetMapping("/business/unit/conf")
    public Result<BusinessUnitConfDTO> getBusinessUnitConf() {
        FullPathCodeDTO dto = FullPathCodeDTO.builder()
                .fullPathCode(ConfigConstant.BUSINESS_UNIT_CONF).build();
        BusinessUnitConfDTO config = businessConfigService.getValueDto(dto, BusinessUnitConfDTO.class);
        return Result.success(config);
    }

}
