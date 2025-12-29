package com.yelink.dfs.open.v1.defect;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.maintain.MaintainTypeDictEnum;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainRecordQueryDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainDefineDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainDefineDetailDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainDefineInsertDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainDefineSelectDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainDefineUpdateDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainRecordDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainRecordInsertDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainRecordSelectDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainSchemeDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainSchemeInsertDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainSchemeSelectDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainSchemeUpdateDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainStatementDTO;
import com.yelink.dfs.open.v1.defect.dto.MaintainStatementSelectDTO;
import com.yelink.dfs.open.v1.defect.dto.TypeEnumInsertDTO;
import com.yelink.dfs.open.v1.defect.dto.TypeEnumUpdateDTO;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.maintain.MaintainDefineService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.maintain.MaintainSchemeService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author shiqidi
 */
@Tag(name = "工作中心/V1/维修接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/maintain")
public class MaintainOpenController extends BaseController {

    private BaseTypeService baseTypeService;
    private MaintainDefineService defineService;
    private MaintainSchemeService schemeService;
    private MaintainRecordService recordService;


    /**
     * #####################维修类型#####################
     */
    @Parameters({
            @Parameter(name = "name", description = "维修类型名称")
    })
    @Operation(summary = "查询维修类型列表")
    @GetMapping("/type/list")
    public Result<List<TypeEnumDTO>> getMaintainTypes(@RequestParam(value = "name", required = false) String name) {
        List<TypeEnumDTO> list = baseTypeService.getTypeList(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), name);
        return Result.success(list);
    }

    @Operation(summary = "添加维修类型")
    @PostMapping("/type/add")
    public Result<?> addMaintainType(@RequestBody @Validated TypeEnumInsertDTO dto) {
        baseTypeService.addType(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), dto.convertToEntity(), dto.getCreateByName());
        return Result.success();
    }

    @Operation(summary = "修改维修类型")
    @PutMapping("/type/update")
    public Result<?> updateMaintainType(@RequestBody @Validated TypeEnumUpdateDTO dto) {
        baseTypeService.updateType(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), dto.convertToEntity(), dto.getUpdateByName());
        return Result.success();
    }

    @Operation(summary = "删除维修类型")
    @DeleteMapping("/type/remove/{code}")
    public Result<?> removeMaintainType(@PathVariable String code) {
        defineService.removeMaintainTypeByCode(code);
        return Result.success();
    }


    /**
     * #####################维修定义#####################
     */
    @Operation(summary = "分页查询维修定义列表")
    @PostMapping("/define/page")
    public Result<PageResult<MaintainDefineDTO>> getDefineList(@RequestBody MaintainDefineSelectDTO dto) {
        String maintainName = dto.getMaintainName();
        String maintainType = dto.getMaintainType();
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        Page<MaintainDefineEntity> page = defineService.getList(maintainName, maintainType, current, size, dto.getStates(), dto.getDescription());
        return Result.covertPageSuccess(page, MaintainDefineDTO::convertToDto);
    }


    @Parameter(name = "id", description = "维修定义id")
    @Operation(summary = "查询维修定义详情")
    @GetMapping("/define/detail/{id}")
    public Result<MaintainDefineDTO> getDefineDetail(@PathVariable Integer id) {
        MaintainDefineEntity entity = defineService.getDetailById(id);
        MaintainDefineDTO dto = MaintainDefineDTO.convertToDto(entity);
        return Result.success(dto);
    }

    @Operation(summary = "查询维修定义详情")
    @PostMapping("/define/detail")
    public Result<MaintainDefineDTO> getDefineDetail(@RequestBody MaintainDefineDetailDTO param) {
        MaintainDefineEntity defineEntity = defineService.lambdaQuery().eq(MaintainDefineEntity::getMaintainCode, param.getMaintainCode()).one();
        if (Objects.isNull(defineEntity)) {
            return Result.success();
        }
        MaintainDefineEntity entity = defineService.getDetailById(defineEntity.getMaintainId());
        MaintainDefineDTO dto = MaintainDefineDTO.convertToDto(entity);
        return Result.success(dto);
    }


    @Operation(summary = "新增维修定义")
    @PostMapping("/define/add")
    public Result<?> addDefine(@RequestBody @Validated MaintainDefineInsertDTO dto) {
        MaintainDefineEntity entity = MaintainDefineInsertDTO.convertToEntity(dto);
        entity.setCreateTime(new Date());
        defineService.addDefine(entity);
        return Result.success();
    }


    @Operation(summary = "更新维修定义")
    @PutMapping("/define/update")
    public Result<?> updateDefine(@RequestBody @Validated MaintainDefineUpdateDTO dto) {
        MaintainDefineEntity entity = MaintainDefineUpdateDTO.convertToEntity(dto);
        entity.setUpdateTime(new Date());
        defineService.updateByMaintainId(entity);
        return Result.success();
    }


    @Parameters({
            @Parameter(name = "id", description = "维修定义id")
    })
    @Operation(summary = "删除维修定义")
    @DeleteMapping("/define/remove/{id}")
    public Result<?> removeDefine(@PathVariable Integer id) {
        defineService.removeDefineById(id);
        return Result.success();
    }


    /**
     * #####################维修方案#####################
     */
    @Operation(summary = "分页查询维修方案列表")
    @PostMapping("/scheme/page")
    public Result<PageResult<MaintainSchemeDTO>> getSchemeList(@RequestBody MaintainSchemeSelectDTO dto) {
        String schemeName = dto.getSchemeName();
        String schemeType = dto.getSchemeType();
        Integer status = dto.getStatus();
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        Page<MaintainSchemeEntity> page = schemeService.getList(schemeName, schemeType, status, current, size);
        return Result.covertPageSuccess(page, MaintainSchemeDTO::convertToDto);
    }


    @Parameters({
            @Parameter(name = "id", description = "维修方案id")
    })
    @Operation(summary = "查询维修方案详情")
    @GetMapping("/scheme/detail/{id}")
    public Result<MaintainSchemeDTO> getSchemeDetail(@PathVariable Integer id) {
        MaintainSchemeEntity entity = schemeService.getSchemeDetail(id);
        MaintainSchemeDTO dto = MaintainSchemeDTO.convertToDto(entity);
        return Result.success(dto);
    }


    @Operation(summary = "新增维修方案")
    @PostMapping("/scheme/add")
    public Result<?> addScheme(@RequestBody @Validated MaintainSchemeInsertDTO dto) {
        MaintainSchemeEntity entity = dto.convertToEntity();
        entity.setCreateTime(new Date());
        schemeService.addScheme(entity);
        return Result.success();
    }


    @Operation(summary = "更新维修方案")
    @PutMapping("/scheme/update")
    public Result<?> updateScheme(@RequestBody @Validated MaintainSchemeUpdateDTO dto) {
        MaintainSchemeEntity entity = dto.convertToEntity();
        entity.setUpdateTime(new Date());
        schemeService.updateScheme(entity);
        return Result.success();
    }


    @Operation(summary = "删除维修方案")
    @DeleteMapping("/scheme/remove/{schemeId}")
    public Result<?> removeScheme(@PathVariable Integer schemeId) {
        schemeService.removeSchemeById(schemeId);
        return Result.success();
    }

    /**
     * #####################维修记录#####################
     */
    @Operation(summary = "分页查询维修记录列表")
    @PostMapping("/record/page")
    public Result<PageResult<MaintainRecordDTO>> getRecordList(@RequestBody MaintainRecordSelectDTO dto) {
        MaintainRecordQueryDTO queryDTO = BeanUtil.copyProperties(dto, MaintainRecordQueryDTO.class);

        Page<MaintainRecordEntity> page = recordService.getList(queryDTO);
        return Result.covertPageSuccess(page, MaintainRecordDTO::convertToDto);
    }

    /**
     * #####################维修记录#####################
     */
    @Operation(summary = "分页查询维修记录列表")
    @PostMapping("/record/list")
    public Result<PageResult<MaintainRecordEntity>> getList(@RequestBody MaintainRecordQueryDTO dto) {
        Page<MaintainRecordEntity> page = recordService.getList(dto);
        return Result.success(page);
    }


    @Parameters({
            @Parameter(name = "id", description = "维修记录id")
    })
    @Operation(summary = "查询维修记录详情")
    @GetMapping("/record/detail/{id}")
    public Result<MaintainRecordDTO> getRecordDetail(@PathVariable Integer id) {
        MaintainRecordEntity entity = recordService.getDetail(id);
        MaintainRecordDTO dto = MaintainRecordDTO.convertToDto(entity);
        return Result.success(dto);
    }


    @Operation(summary = "新增维修记录")
    @PostMapping("/record/add")
    public Result<?> updateScheme(@RequestBody @Validated MaintainRecordInsertDTO dto) {
        MaintainRecordEntity entity = dto.convertToEntity();
        entity.setUpdateTime(new Date());
        recordService.save(entity);
        return Result.success();
    }


    /**
     * #####################维修报表#####################
     */
    @Operation(summary = "分页查询获取维修报表")
    @PostMapping("/statement/page")
    public Result<PageResult<MaintainStatementDTO>> getStatement(@RequestBody MaintainStatementSelectDTO dto) {
        String workOrder = dto.getWorkOrder();
        Integer fid = dto.getFid();
        String materialCode = dto.getMaterialCode();
        String factoryModel = dto.getFactoryModel();
        String start = dto.getStart();
        String end = dto.getEnd();
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        return Result.covertPageSuccess(
                recordService.getStatement(workOrder, materialCode, factoryModel, fid, start, end, current, size),
                MaintainStatementDTO::convertToOpen
        );
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            maintainDefine.add：新增维修定义
            maintainDefine.update：更新维修定义
            maintainDefine.delete：删除维修定义""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增维修定义", description = "maintainDefine.add"),
                    @Parameter(name = "更新维修定义", description = "maintainDefine.update"),
                    @Parameter(name = "删除维修定义", description = "maintainDefine.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<MaintainDefineEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            maintainScheme.add：新增维修方案
            maintainScheme.update：更新维修方案
            maintainScheme.delete：删除维修方案""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增维修方案", description = "maintainScheme.add"),
                    @Parameter(name = "更新维修方案", description = "maintainScheme.update"),
                    @Parameter(name = "删除维修方案", description = "maintainScheme.delete")
            })
    @GetMapping("/kafka/message2")
    public KafkaMessageResult<NewMessageEntity<MaintainSchemeEntity>> message2() {
        return KafkaMessageResult.success();
    }
}
