package com.yelink.dfs.open.v1.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.barcode.dto.RuleTypeDTO;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.dto.WorkCenterDeviceDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterEditDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterLineDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterSelectDTO;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.open.v1.model.dto.WorkCenterDetailDTO;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.IsolationService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.dto.IsolationDTO;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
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
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @description: 工作中心管理接口
 * @author: shuang
 * @time: 2020/12/9
 */
@Tag(name = "工作中心/V1/工作中心管理接口")
@Slf4j
@RestController
@RequestMapping("/v1/open/work/center")
@AllArgsConstructor
public class WorkCenterOpenController extends BaseController {

    private WorkCenterService workCenterService;
    private IsolationService isolationService;

    /**

     * 分页条件、模糊查询本厂区下的工作中心列表
     *
     * @return
     */
    @Operation(summary = "分页条件、模糊查询本厂区下的工作中心列表", description = "分页条件、模糊查询本厂区下的工作中心列表")
    @PostMapping("/list")
    public Result<PageResult<WorkCenterEntity>> list(@RequestBody WorkCenterSelectDTO dto) {
        if (StringUtils.isBlank(dto.getUsername())) {
            dto.setUsername(getUsername());
        }
        return Result.success(workCenterService.list(dto));
    }

    /**
     * 工作中心列表
     *
     * @return
     */
    @Operation(summary = "工作中心列表", description = "工作中心列表")
    @GetMapping("/lists")
    public Result<List<WorkCenterEntity>> getList() {
        List<WorkCenterEntity> list = workCenterService.list();
        return Result.success(list);
    }

    /**
     * 添加工作中心并绑定员工（员工为负责人）
     *
     * @param workCenterEntity
     * @return
     */
    @Operation(summary = "添加工作中心并绑定员工（员工为负责人）", description = "添加工作中心并绑定员工（员工为负责人）")
    @PostMapping("/add")
    // @OperLog(module = "工厂配置", type = OperationType.ADD, desc = "新增了工作中心名称为#{name}的工作中心信息")
    @OpLog(module = "工厂配置",
            opType = OperationType.ADD,
            objectType = "工作中心",
            detail = "新增了工作中心名称为#{name}的工作中心信息",
            serviceClass = WorkCenterService.class,
            queryMethod = "detail",
            idField = "#workCenterEntity.id"
    )
    public Result add(@RequestBody @Valid WorkCenterEntity workCenterEntity, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        MyAuthenticationUserDetail userInfo = getUserInfo();
        int compId = userInfo.getCompId();
        workCenterEntity.setCid(compId);
        workCenterEntity.setCreateBy(userInfo.getNickname());
        workCenterEntity.setUpdateTime(new Date());
        workCenterService.add(workCenterEntity);
        return Result.success(workCenterEntity);
    }

    /**
     * 修改工作中心信息
     *
     * @param workCenterEditDTO
     * @return
     */
    @Operation(summary = "修改工作中心信息", description = "修改工作中心信息")
    @PutMapping("/update")
    // @OperLog(module = "工厂配置", type = OperationType.UPDATE, desc = "修改了工作中心名称为#{name}的工作中心信息")
    @OpLog(module = "工厂配置",
            opType = OperationType.UPDATE,
            objectType = "工作中心",
            detail = "修改了工作中心名称为#{name}的工作中心信息",
            serviceClass = WorkCenterService.class,
            queryMethod = "detail",
            idField = "#workCenterEntity.id"
    )
    public Result update(@RequestBody WorkCenterEditDTO workCenterEditDTO) {
        workCenterEditDTO.getWorkCenterEntity().setCid(getUserInfo().getCompId());
        workCenterEditDTO.getWorkCenterEntity().setUpdateBy(getUsername());
        workCenterEditDTO.getWorkCenterEntity().setUpdateTime(new Date());
        workCenterService.edit(workCenterEditDTO);
        return Result.success(workCenterEditDTO.getWorkCenterEntity());
    }

    /**
     * 获取工作中心详情
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心详情", description = "获取工作中心详情")
    @GetMapping("/detail/{id}")
    public Result<WorkCenterEntity> detail(@PathVariable Integer id) {
        WorkCenterEntity workCenterEntity = workCenterService.detail(id);
        return Result.success(workCenterEntity);
    }

    /**
     * 获取工作中心详情
     *
     * @return
     */
    @Operation(summary = "获取工作中心详情", description = "获取工作中心详情")
    @PostMapping("/detail")
    public Result<WorkCenterEntity> detail(@RequestBody WorkCenterDetailDTO param) {
        WorkCenterEntity workCenterEntity = workCenterService.lambdaQuery().eq(WorkCenterEntity::getCode, param.getCode()).one();
        if (Objects.isNull(workCenterEntity)) {
            return Result.success();
        }
        return Result.success(workCenterService.detail(workCenterEntity.getId()));
    }

    /**
     * 删除工作中心
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "删除工作中心", description = "删除工作中心")
    // @OperLog(module = "工厂配置", type = OperationType.DELETE, desc = "删除了工作中心名称为#{name}的工作中心信息")
    @OpLog(module = "工厂配置",
            opType = OperationType.DELETE,
            objectType = "工作中心",
            detail = "删除了工作中心名称为#{name}的工作中心信息",
            serviceClass = WorkCenterService.class,
            queryMethod = "detail",
            idField = "#id"
    )
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        WorkCenterEntity one = workCenterService.getById(id);
        workCenterService.delete(id);
        return Result.success(one);
    }

    /**
     * 获取工作中心可选制造单元
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心可选制造单元", description = "获取工作中心可选制造单元")
    @GetMapping("/list/line")
    public Result<List<WorkCenterLineDTO>> listLine(@RequestParam(required = false) Integer id) {
        return Result.success(workCenterService.listProductLine(id));
    }

    /**
     * 获取工作中心关联资源设备
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "workCenterId", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心可选设备", description = "获取工作中心可选设备")
    @GetMapping("/list/device")
    public Result<List<WorkCenterDeviceDTO>> listRelevanceDevice(@RequestParam(required = false) Integer workCenterId) {
        return Result.success(workCenterService.listDevice(workCenterId));
    }

    /**
     * 获取工作中心类型列表
     *
     * @return
     */
    @Operation(summary = "获取工作中心类型列表", description = "获取工作中心类型列表")
    @GetMapping("/types")
    public Result<List<RuleTypeDTO>> getCodeTypeList() {
        List<RuleTypeDTO> list = Arrays.stream(WorkCenterTypeEnum.values())
                .map(workCenterTypeEnum -> RuleTypeDTO.builder()
                        .type(workCenterTypeEnum.getCode())
                        .name(workCenterTypeEnum.getName())
                        .build()).collect(Collectors.toList());
        return Result.success(list);
    }

    /**
     * 获取工作中心关联制造单元列表
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心关联制造单元列表", description = "获取工作中心关联制造单元列表")
    @GetMapping("/list/line/entity/{id}")
    public Result<List<ProductionLineEntity>> listLineEntity(@PathVariable Integer id, @RequestParam(value = "craftProcedureIds", required = false) String craftProcedureIds) {
        return Result.success(workCenterService.listLineByCenterId(id, null, null, craftProcedureIds));
    }

    /**
     * 获取工作中心关联班组列表
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心关联班组列表", description = "获取工作中心关联班组列表")
    @GetMapping("/list/team/entity/{id}")
    public Result<List<SysTeamEntity>> listTeamEntity(@PathVariable Integer id) {
        return Result.success(workCenterService.listTeamByCenterId(id, null, null));
    }

    /**
     * 获取工作中心关联设备列表
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心关联设备列表", description = "获取工作中心关联设备列表")
    @GetMapping("/list/device/entity/{id}")
    public Result<List<DeviceEntity>> listDeviceEntity(@PathVariable Integer id, @RequestParam(value = "craftProcedureIds", required = false) String craftProcedureIds) {
        return Result.success(workCenterService.listDeviceByCenterId(id, null, null, craftProcedureIds));
    }

    /**
     * 获取工作中心工单可选设备关联资源
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心工单可选设备关联资源", description = "获取工作中心工单可选设备关联资源")
    @GetMapping("/list/device/for/work/order/{id}")
    public Result<List<DeviceEntity>> listDeviceForWork(@PathVariable Integer id,
                                                        @RequestParam(required = false) String craftProcedureIds) {
        return Result.success(workCenterService.getRelevanceDeviceForWorkOrder(id, craftProcedureIds));
    }

    /**
     * 获取工作中心工单可选制造单元关联资源
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心工单可选制造单元关联资源", description = "获取工作中心工单可选制造单元关联资源")
    @GetMapping("/list/line/for/work/order/{id}")
    public Result<List<ProductionLineEntity>> listLineForWork(@PathVariable Integer id,
                                                              @RequestParam(required = false) String craftProcedureIds) {
        return Result.success(workCenterService.getRelevanceLineForWorkOrder(id, craftProcedureIds));
    }

    /**
     * 获取工作中心工单可选班组关联资源
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "工作中心ID")
    })
    @Operation(summary = "获取工作中心工单可选班组关联资源", description = "获取工作中心工单可选班组关联资源")
    @GetMapping("/list/team/for/work/order/{id}")
    public Result<List<SysTeamEntity>> listTeamForWork(@PathVariable Integer id) {
        return Result.success(workCenterService.getRelevanceTeamForWorkOrder(id));
    }

    /**
     * 根据工作中心id 获取生产基本单元列表
     *
     * @return
     */
    @Operation(summary = "根据工作中心id 获取生产基本单元列表", description = "根据工作中心id 获取生产基本单元列表")
    @GetMapping("/basic_list")
    public Result<WorkCenterEntity> getWithBasicUnits(@RequestParam(value = "workCenterId", required = false) Integer workCenterId,
                                                      @RequestParam(value = "craftProcedureIds", required = false) String craftProcedureIds) {
        return Result.success(workCenterService.getWithBasicUnits(workCenterId, craftProcedureIds));
    }

    /**
     * 数据隔离，根据用户名获取隔离信息
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "username", description = "用户名")
    })
    @Operation(summary = "数据隔离，根据用户名获取隔离信息", description = "数据隔离，根据用户名获取隔离信息")
    @GetMapping("/isolation")
    public Result<IsolationDTO> getIsolationByUsername(@RequestParam String username) {
        return Result.success(isolationService.getIsolationDTO(username));
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            workCenter.add：新增工作中心
            workCenter.update：更新工作中心
            workCenter.delete：删除工作中心""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增工作中心", description = "workCenter.add"),
                    @Parameter(name = "更新工作中心", description = "workCenter.update"),
                    @Parameter(name = "删除工作中心", description = "workCenter.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<WorkCenterEntity>> message() {
        return KafkaMessageResult.success();
    }

}
