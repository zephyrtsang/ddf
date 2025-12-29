package com.yelink.dfs.open.v1.craft;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.product.CraftStateEnum;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.CraftCopyDTO;
import com.yelink.dfs.entity.product.dto.CraftProcedureByWorkCenterDTO;
import com.yelink.dfs.entity.product.dto.CraftSelectDTO;
import com.yelink.dfs.entity.product.vo.CraftRouteVO;
import com.yelink.dfs.open.v1.craft.dto.CraftCopyOpenDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftInsertDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftMaterialDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftProcedureRouteDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftRouteOpenDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftTemplatePushDownDTO;
import com.yelink.dfs.open.v1.craft.dto.CraftUpdateDTO;
import com.yelink.dfs.open.v1.craft.dto.DefaultCraftMaterialDTO;
import com.yelink.dfs.open.v1.craft.vo.CraftRouteOpenVO;
import com.yelink.dfs.open.v1.craft.vo.DefaultCraftVO;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.product.CraftService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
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

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @Description: 工艺对外接口
 * @Author: shenzm
 * @Date: 2022/10/9
 */
@Tag(name = "工艺中心/V1/工艺接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/crafts")
public class CraftOpenController extends BaseController {

    private CraftService craftService;
    private CraftProcedureService craftProcedureService;
    private MaterialService materialService;

    /**
     * 分页查询工艺列表
     */
    @Operation(summary = "分页查询工艺列表", description = "分页查询工艺列表")
    @PostMapping("/list")
    public Result<PageResult<CraftEntity>> list(@RequestBody CraftSelectDTO selectDTO) {
        Page<CraftEntity> list = craftService.getList(selectDTO);
        return Result.success(list);
    }


    /**
     * 新增工艺
     *
     * @param craftInsertDTO
     * @return
     */
    @Operation(summary = "新增工艺", description = "返回状态码说明: \n" +
            "1501: 工艺编号及版本号重复")
    @PostMapping("/insert")
    public Result add(@RequestBody @Validated CraftInsertDTO craftInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        craftInsertDTO.setCreateTime(new Date());
        craftInsertDTO.setUpdateTime(craftInsertDTO.getCreateTime());
        CraftEntity craftEntity = JacksonUtil.convertObject(craftInsertDTO, CraftEntity.class);
        craftEntity.setOriginCode(craftInsertDTO.getCraftCode());
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(craftInsertDTO.getMaterialCode());
        if (materialEntity != null) {
            craftEntity.setMaterialId(materialEntity.getId());
        }
        craftEntity = craftService.saveEntity(craftEntity);
        return Result.success(craftEntity.getCraftId());
    }

    /**
     * 新增生效工艺
     *
     * @param craftInsertDTO
     * @return
     */
    @Operation(summary = "新增生效工艺", description = "返回状态码说明: \n" +
            "9550: 单据未经审批")
    @PostMapping("/insert/released")
    public Result saveReleasedEntity(@RequestBody @Validated CraftInsertDTO craftInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        craftInsertDTO.setCreateTime(new Date());
        craftInsertDTO.setUpdateTime(craftInsertDTO.getCreateTime());
        craftService.saveReleasedEntity(JacksonUtil.convertObject(craftInsertDTO, CraftEntity.class));
        return Result.success();
    }

    /**
     * 通过id查询工艺详情
     *
     * @return
     */
    @Operation(summary = "通过id查询工艺详情", description = "通过id查询工艺详情")
    @Parameter(name = "id", description = "工艺id", required = true)
    @GetMapping("/detail/{id}")
    public Result<CraftEntity> detailById(@PathVariable(value = "id") Integer id) {
        return Result.success(craftService.getEntityById(id));
    }

    /**
     * 通过Code查询工艺详情
     *
     * @return
     */
    @Operation(summary = "通过工艺编号查询创建时间最新的生效工艺详情", description = "通过工艺编号查询创建时间最新的生效工艺详情")
    @Parameters({
            @Parameter(name = "code", description = "工艺code", required = true),
            @Parameter(name = "isTemplate", description = "是否是模板，默认否")
    })
    @GetMapping("/detail/by/code")
    public Result<CraftEntity> detailByCode(@RequestParam(value = "code") String code, @RequestParam(required = false) Boolean isTemplate) {
        if (isTemplate == null) {
            isTemplate = false;
        }
        CraftEntity craftEntity = null;
        CraftEntity one = craftService.lambdaQuery().eq(CraftEntity::getCraftCode, code).eq(CraftEntity::getIsTemplate, isTemplate).one();
        if (one != null) {
            craftEntity = craftService.getEntityById(one.getCraftId());
        }
        return Result.success(craftEntity);
    }

    /**
     * 获取默认工艺列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取默认工艺", description = "获取默认工艺")
    @PostMapping("/default/by/code")
    public Result<List<CraftEntity>> defaultByMaterialCode(@RequestBody CraftMaterialDTO materialDTO) {
        List<CraftEntity> craftEntities = craftService.getDefaultCraftListByMaterialCode(materialDTO.getMaterialCode());
        return Result.success(craftEntities);
    }

    /**
     * 获取默认工艺列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取默认工艺", description = "获取默认工艺")
    @PostMapping("/default_craft/list")
    public Result<List<DefaultCraftVO>> getDefaultCraftList(@RequestBody DefaultCraftMaterialDTO materialDTO) {
        return Result.success(craftService.getDefaultCraftList(materialDTO));
    }

    /**
     * 修改工艺
     *
     * @param craftUpdateDTO
     * @return
     */
    @Operation(summary = "修改工艺", description = "返回状态码说明: \n" +
            "1501: 工艺编号及版本号重复")
    @PutMapping("/update")
    public Result update(@RequestBody @Validated CraftUpdateDTO craftUpdateDTO) {
        craftUpdateDTO.setUpdateTime(new Date());
        craftService.updateEntityById(JacksonUtil.convertObject(craftUpdateDTO, CraftEntity.class));
        return Result.success();
    }


    /**
     * 查询工艺路线图
     *
     * @param
     * @return
     */
    @Operation(summary = "查询工艺路线图", description = "查询工艺路线图")
    @PostMapping("/route")
    public Result<CraftRouteOpenDTO> getCraftRoute(@RequestBody CraftMaterialDTO craftMaterialDTO) {
        if (Objects.isNull(craftMaterialDTO.getCraftId())) {
            CraftEntity craftEntity = craftService.lambdaQuery().select(CraftEntity::getCraftId)
                    .eq(CraftEntity::getMaterialCode, craftMaterialDTO.getMaterialCode()).orderByDesc(CraftEntity::getCreateTime).last("limit 1").one();
            if (craftEntity == null) {
                return null;
            }
            craftMaterialDTO.setCraftId(craftEntity.getCraftId());
        }
        Collection<CraftRouteVO> craftRouteData = craftProcedureService.getCraftRoute(craftMaterialDTO.getCraftId());
        List<CraftProcedureEntity> craftRouteTree = craftProcedureService.getCraftTree(craftMaterialDTO);
        CraftRouteOpenDTO dto = CraftRouteOpenDTO.builder().data(JacksonUtil.convertArray(craftRouteData, CraftRouteOpenVO.class))
                .tree(JacksonUtil.convertArray(craftRouteTree, CraftProcedureRouteDTO.class)).build();
        return Result.success(dto);
    }


    /**
     * 删除工艺，同时删除关联的工序
     *
     * @param id
     * @return
     */
    @Operation(summary = "删除工艺，同时删除关联的工序", description = "删除工艺，同时删除关联的工序")
    @Parameter(name = "id", description = "工艺id", required = true)
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        CraftEntity entity = craftService.removeEntityById(id);
        if (entity == null) {
            return Result.fail(RespCodeEnum.CRAFT_FAIL2DEL);
        }
        return Result.success();
    }

    /**
     * 复制工艺
     *
     * @param
     * @return
     */
    @Operation(summary = "复制工艺", description = "复制工艺")
    @PostMapping("/copy")
    public Result<CraftEntity> copyCraft(@RequestBody CraftCopyOpenDTO craftCopyOpenDTO) {
        CraftEntity entity = craftService.copyCraftForOpenApi(craftCopyOpenDTO);
        return Result.success(entity);
    }

    /**
     * 工艺kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "工艺kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            工艺kafka消息method参数说明：
            craft.add：新增工艺
            craft.update：修改工艺
            craft.delete：删除工艺
            craft.approvalStatusChange：审批工艺""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增工艺", description = "craft.add"),
                    @Parameter(name = "修改工艺", description = "craft.update"),
                    @Parameter(name = "删除工艺", description = "craft.delete"),
                    @Parameter(name = "审批工艺", description = "craft.approvalStatusChange")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<CraftEntity>> message() {
        return KafkaMessageResult.success();
    }

    /**
     * 工艺模板kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "工艺模板kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            工艺模板kafka消息method参数说明：
            craftTemplate.add：新增工艺模板
            craftTemplate.update：修改工艺模板
            craftTemplate.delete：删除工艺模板
            craftTemplate.approvalStatusChange：审批工艺模板""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增工艺模板", description = "craftTemplate.add"),
                    @Parameter(name = "修改工艺模板", description = "craftTemplate.update"),
                    @Parameter(name = "删除工艺模板", description = "craftTemplate.delete"),
                    @Parameter(name = "审批工艺模板", description = "craftTemplate.approvalStatusChange")
            })
    @GetMapping("/kafka/message2")
    public KafkaMessageResult<NewMessageEntity<CraftEntity>> message2() {
        return KafkaMessageResult.success();
    }

    /**
     * 工艺模板下推工艺
     *
     * @param
     * @return
     */
    @Operation(summary = "工艺模板下推工艺", description = "工艺模板下推工艺")
    @PostMapping("/template/push/down")
    public Result pushDown(@RequestBody CraftTemplatePushDownDTO dto) {
        CraftEntity one = craftService.lambdaQuery().eq(CraftEntity::getCraftCode, dto.getTemplateCode())
                .eq(CraftEntity::getIsTemplate, Constants.TRUE)
                .eq(CraftEntity::getState, CraftStateEnum.RELEASED.getCode())
                .one();
        if (one == null) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
        CraftCopyDTO build = CraftCopyDTO.builder().id(one.getCraftId()).
                craftCode(dto.getCraftCode()).isPushDown(Constants.TRUE).build();
        Integer newCraftId = craftService.copyCraft(build, dto.getCreateBy());
        return Result.success(newCraftId);
    }

    /**
     * 工艺详情预览（含工艺工序信息）
     *
     * @return
     */
    @Operation(summary = "工艺详情预览（含工艺工序信息）", description = "工艺详情预览（含工艺工序信息）")
    @Parameters({
            @Parameter(name = "craftCode", description = "工艺code", required = true)
    })
    @GetMapping("/detail/preview")
    public Result<CraftEntity> detailPreview(@RequestParam String craftCode, @RequestParam(required = false) Boolean isTemplate) {
        if (isTemplate == null) {
            isTemplate = false;
        }
        CraftEntity entity = craftService.lambdaQuery().select(CraftEntity::getCraftId)
                .eq(CraftEntity::getCraftCode, craftCode).eq(CraftEntity::getIsTemplate, isTemplate).one();
        if (entity != null) {
            entity = craftService.detailPreview(entity.getCraftId());
        }
        return Result.success(entity);
    }

    /**
     * 通过工艺ID查询工艺工序排产列表
     *
     * @return
     */
    @Operation(summary = "通过工艺ID查询工艺工序排产列表", description = "通过工艺ID查询工艺工序排产列表")
    @Parameters({
            @Parameter(name = "craftId", description = "工艺id", required = true)
    })
    @GetMapping("/get/craft/procedure/id")
    public Result<List<CraftProcedureByWorkCenterDTO>> getCraftProcedureByCraftId(@RequestParam(value = "craftId") Integer craftId) {
        return Result.success(craftService.getCraftProcedureByCraftId(craftId));
    }

}
