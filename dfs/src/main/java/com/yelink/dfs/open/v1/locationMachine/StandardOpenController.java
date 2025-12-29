package com.yelink.dfs.open.v1.locationMachine;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.attendance.dto.AttendanceCheckDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceCheckExitTodayDTO;
import com.yelink.dfs.entity.attendance.dto.AttendanceDownDTO;
import com.yelink.dfs.entity.attendance.vo.AttendanceRecordVO;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.notice.LocationMachineWebSocketHistoryEntity;
import com.yelink.dfs.entity.notice.dto.SocketSelectDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.dto.CraftFileNewDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.code.dto.FlowCodeResultDTO;
import com.yelink.dfs.open.v1.code.dto.ScannerFlowCodeDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacResultDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppLineSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.CraftProcedureSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.FidNewestResultDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.FidNewestSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.WorkOrderSelectByProductionBasicUnitDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.WorkOrderSelectDTO;
import com.yelink.dfs.service.attendance.AttendanceService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.code.ScannerService;
import com.yelink.dfs.service.defect.DefectSchemeService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.notice.LocationMachineWebSocketHistoryService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.sys.AppFacService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeResultEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 标准工位机对外接口
 *
 * @author zhuang
 * @Date 2022/10/19 21:33
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/location/machine/standard")
@Tag(name = "工作中心/V1/标准工位机接口")
public class StandardOpenController extends BaseController {

    private AppFacService appFacService;
    private WorkOrderService workOrderService;
    private ProductFlowCodeService productFlowCodeService;
    private FacilitiesService facilitiesService;
    private ScannerService scannerService;
    private RedisTemplate redisTemplate;
    private CraftProcedureService craftProcedureService;
    private SysUserService sysUserService;
    private LocationMachineWebSocketHistoryService locationMachineWebSocketHistoryService;
    private AttendanceService attendanceService;
    private DefectSchemeService defectSchemeService;
    /**
     * 获取小程序对应的产线列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取小程序对应的产线列表")
    @PostMapping("/list/line/by/fac")
    public Result<List<ProductionLineEntity>> selectProductionLine(@RequestBody AppLineSelectDTO appLineSelectDTO) {
        return Result.success(appFacService.selectProductionLine(appLineSelectDTO));
    }

    /**
     * 获取小程序对应的产线下工位列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取小程序对应的产线下工位列表")
    @PostMapping("/list/fac")
    public Result<List<AppFacResultDTO>> listFac(@RequestBody AppFacSelectDTO appFacSelectDTO) {
        return Result.success(appFacService.listFac(appFacSelectDTO.getAppId(), appFacSelectDTO.getLineId(), appFacSelectDTO.getWorkOrderNumber()));
    }


    /**
     * 根据产线和多个状态查询工单列表
     *
     * @param lineId
     * @param stateList
     * @return
     */
    @Operation(summary = "根据产线和多个状态查询工单列表")
    @GetMapping("/by/line/state")
    public Result<List<WorkOrderEntity>> getWorkOrderListByLineAndState(@RequestParam(value = "lineId", required = false) Integer lineId,
                                                                        @RequestParam(value = "stateList") List<Integer> stateList) {
        List<WorkOrderEntity> list = workOrderService.getWorkOrderByLineAndState(lineId, stateList);
        return Result.success(list);
    }

    /**
     * 通过条码和工位获取工单
     *
     * @param workOrderSelectDTO
     * @return
     */
    @Operation(summary = "通过条码和工位获取工单")
    @PostMapping("/get/work/order/by/code")
    public Result<WorkOrderEntity> getWorkOrderByCode(@RequestBody WorkOrderSelectDTO workOrderSelectDTO) {
        Integer fid = this.getFid(workOrderSelectDTO.getFid(), workOrderSelectDTO.getFcode());
        if (fid == null) {
            throw new ResponseException("找不到" + workOrderSelectDTO.getFcode() + "对应工位");
        }
        WorkOrderEntity workOrderEntity = productFlowCodeService.getByProductFlowCodeAndFid(workOrderSelectDTO.getCode(), fid);
        if (workOrderEntity == null) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_NOT_FOUND);
        }
        return Result.success(workOrderEntity);
    }


    /**
     * 通过条码和工位获取工单
     *
     * @param workOrderSelectDTO
     * @return
     */
    @Operation(summary = "通过条码和生产基本单元获取工单")
    @PostMapping("/get/work/order/by/code/and/production/basic/unit")
    public Result<WorkOrderEntity> getWorkOrderByCodeAndProductionBasicUnit(@RequestBody WorkOrderSelectByProductionBasicUnitDTO workOrderSelectDTO) {
        Integer productionBasicUnitId = null;
        if(workOrderSelectDTO.getLineId()!=null){
            productionBasicUnitId=workOrderSelectDTO.getLineId();
         } else if (workOrderSelectDTO.getDeviceId()!=null) {
            productionBasicUnitId=workOrderSelectDTO.getDeviceId();
        } else if (workOrderSelectDTO.getTeamId()!=null) {
            productionBasicUnitId=workOrderSelectDTO.getTeamId();
        }
        WorkOrderEntity workOrderEntity = productFlowCodeService.getWorkOrderByCodeAndProductionBasicUnit(workOrderSelectDTO.getCode(), productionBasicUnitId);
        if (workOrderEntity == null) {
            throw new ResponseException(RespCodeEnum.WORK_ORDER_NOT_FOUND);
        }
        return Result.success(workOrderEntity);
    }

    /**
     * 根据工单和工位拿到对应工艺工序列表
     *
     * @param craftProcedureSelectDTO
     * @return
     */
    @Operation(summary = "根据工单和工位拿到对应工艺工序列表")
    @PostMapping("/craft/procedure/list/by/fid")
    public Result<List<CraftProcedureEntity>> getCraftProcedureListByFid(@RequestBody CraftProcedureSelectDTO craftProcedureSelectDTO) {
        Integer fid = this.getFid(craftProcedureSelectDTO.getFid(), craftProcedureSelectDTO.getFcode());
        if (fid == null) {
            throw new ResponseException("找不到" + craftProcedureSelectDTO.getFcode() + "对应工位");
        }
        return Result.success(craftProcedureService.getCraftProcedureEntitiesByMaterialFid(fid, craftProcedureSelectDTO.getWorkOrderNumber()));
    }

    /**
     * 获取扫码工单、工序、工位信息（未指定工单找产线上最新投产的工单）
     *
     * @param fidNewestSelectDTO 工位id
     * @return
     */
    @Operation(summary = "获取扫码工单、工序、工位信息（未指定工单找产线上最新投产的工单）")
    @PostMapping("/workOrder/information")
    public Result<FidNewestResultDTO> getWorkOrderInformation(@RequestBody FidNewestSelectDTO fidNewestSelectDTO) {
        Integer fid = this.getFid(fidNewestSelectDTO.getFid(), fidNewestSelectDTO.getFcode());
        if (fid == null) {
            throw new ResponseException("找不到" + fidNewestSelectDTO.getFcode() + "对应工位");
        }
        return Result.success(scannerService.getWorkOrderInformation(fidNewestSelectDTO.getFid(), fidNewestSelectDTO.getWorkOrderNumber(), fidNewestSelectDTO.getCraftProcedureId()));
    }


    /**
     * 查询作业工单下的附件
     *
     * @return
     */
    @Operation(summary = "查询作业工单下的附件")
    @GetMapping("/select/appendix/workorder")
    public Result<List<CraftFileNewDTO>> selectOperationFiles(@RequestParam(value = "workOrderNumber") String workOrderNumber,
                                                              @RequestParam(value = "name", required = false) String name,
                                                              @RequestParam(value = "procedureId", required = false) Integer procedureId,
                                                              @RequestParam(value = "type", required = false) String type) {
        List<CraftFileNewDTO> fileNewDTOS = workOrderService.getAllFiles(workOrderNumber, name, type, procedureId);
        return Result.success(fileNewDTOS);
    }

    /**
     * 添加过站记录（标准版-包含过站控制、生产追溯，支持指定状态、不选工艺工序）
     *
     * @param scannerFlowCodeDTO
     * @return
     */
    @Operation(summary = "添加过站记录", description = "添加过站记录")
    @PostMapping("/general/scanner")
    public Result<FlowCodeResultDTO> addProductFlowCode(@RequestBody ScannerFlowCodeDTO scannerFlowCodeDTO) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + scannerFlowCodeDTO.getProductFlowCode() + scannerFlowCodeDTO.getFid() + scannerFlowCodeDTO.getCraftProcedureId(), new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("当前方法已被占用，稍后再试");
        }
        try {
            if (StringUtils.isBlank(scannerFlowCodeDTO.getProductFlowCode())) {
                throw new ResponseException("请输入流水码");
            }
            Integer fid = this.getFid(scannerFlowCodeDTO.getFid(), scannerFlowCodeDTO.getFcode());

            Integer state = scannerFlowCodeDTO.getState();
            if (state == null) {
                state = ProductFlowCodeRecordStateEnum.COMPLETE.getCode();
            }
            AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO
                    .builder()
                    .productFlowCode(scannerFlowCodeDTO.getProductFlowCode())
                    .fid(fid)
                    .needFid(fid!=null)
                    .userName(StringUtils.isNotBlank(scannerFlowCodeDTO.getUserName()) ? scannerFlowCodeDTO.getUserName() : getUsername())
                    .state(state)
                    .craftProcedureId(scannerFlowCodeDTO.getCraftProcedureId()).isEndTime(true)
                    .remark(scannerFlowCodeDTO.getRemark()).build();
            ProductFlowCodeResultEntity map = scannerService.addCodeRecordGeneral(addFlowCodeDTO);
            return Result.success(map, FlowCodeResultDTO.class);
        } finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + scannerFlowCodeDTO.getProductFlowCode() + scannerFlowCodeDTO.getFid() + scannerFlowCodeDTO.getCraftProcedureId());
        }
    }

    /**
     * 根据工位id和code拿到id
     *
     * @param fid
     * @param fcode
     * @return
     */
    private Integer getFid(Integer fid, String fcode) {
        if (fid == null) {
            FacilitiesEntity facilitiesEntity = facilitiesService.getByCode(fcode);
            if (facilitiesEntity != null) {
                fid = facilitiesEntity.getFid();
            }
        }
        return fid;
    }

    /**
     * 查询当前登录用户的信息
     */
    @Operation(summary = "查询当前登录用户的信息", description = "查询当前登录用户的信息")
    @GetMapping("/user/info")
    public Result<SysUserEntity> info() {
        SysUserEntity sysUserEntity = sysUserService.selectRoleByUsername(getUsername());
        if (sysUserEntity == null) {
            throw new ResponseException("用户已被禁用或删除");
        }
        return Result.success(sysUserEntity);
    }

    /**
     * websocket消息历史列表
     *
     * @param socketSelectDTO
     * @return
     */
    @Operation(summary = "查询websocket消息历史列表", description = "查询websocket消息历史列表")
    @PostMapping("/web/socket/history/list")
    public Result<PageResult<LocationMachineWebSocketHistoryEntity>> getLocalMachineList(@RequestBody SocketSelectDTO socketSelectDTO) {
        Page<LocationMachineWebSocketHistoryEntity> page = locationMachineWebSocketHistoryService.listHistory(socketSelectDTO);
        return Result.success(page);
    }

    /**
     * 查询临时用户
     *
     * @return
     */
    @Operation(summary = "查询临时用户", description = "查询临时用户")
    @GetMapping("/temp/user/detail")
    public Result<SysUserEntity> selectTempUser(@RequestParam String userName) {
        if (StringUtils.isBlank(userName)) {
            throw new ResponseException("用户名不能为空");
        }
        SysUserEntity entity = sysUserService.selectTempUser(userName);
        return Result.success(entity);
    }

    /**
     * 对用户, 检查某个工单当日是否有未下机的记录
     * @param dto
     * @return
     */
    @Operation(summary = "对用户, 检查某个工单当日是否有未下机的记录", description = "对用户, 检查某个工单当日是否有未下机的记录")
    @PostMapping("/attendance/check/exit/today")
    public Result<Integer> checkExitToday(@RequestBody @Validated AttendanceCheckExitTodayDTO dto) {
        return Result.success(attendanceService.checkExitToday(dto));
    }

    /**
     * 当日上机打卡
     * @param dto
     * @return
     */
    @Operation(summary = " 当日上机打卡(打卡人取登录人)", description = " 当日上机打卡")
    @PostMapping("/attendance/submit/up")
    public Result<AttendanceRecordVO> submitUp(@RequestBody @Validated AttendanceCheckDTO dto) {
        return Result.success(attendanceService.submitUp(dto, false));
    }

    /**
     * 当日扫码上机打卡
     * @param dto
     * @return
     */
    @Operation(summary = " 当日扫码上机打卡", description = " 当日扫码上机打卡")
    @PostMapping("/scan/up")
    public ResponseData scanUp(@RequestBody @Validated AttendanceCheckDTO dto) {
        return ResponseData.success(attendanceService.submitUp(dto, true));
    }

    /**
     * 当日下机打卡
     * @param dto
     * @return
     */
    @Operation(summary = "当日下机打卡", description = "当日下机打卡")
    @PostMapping("/attendance/submit/down")
    public Result<AttendanceRecordVO> submitDown(@RequestBody @Validated AttendanceDownDTO dto) {
        return Result.success(attendanceService.submitDown(dto));
    }



    /**
     * 根据工位id查询质检方案
     *
     * @param craftProcedureId 工艺工序id，如果传了优先拿工序质检方案（质检工位机才会传工艺工序id，工位机只传工位拿工位关联的质检方案）
     *                         2.18.2 饶艳生变更：通过工位id、工艺工序id、工序id获取对应的质检方案，当三者都存在质检方案时由用户选择具体使用哪种方案，
     *                         只有其中一者关联质检方案时直接展示；
     *                         2.19.1  变更（通过工位id、工艺工序id、获取对应的质检方案，当两者都存在质检方案时工艺工序优先级最高，
     * @return
     */
    @Operation(summary = "根据工位id查询质检方案", description = "根据工位id查询质检方案")
    @GetMapping("/get/scheme/{fid}")
    public ResponseData getSchemeByFid(@PathVariable Integer fid, @RequestParam(required = false) Integer craftProcedureId) {
        if (Objects.isNull(craftProcedureId)) {
            Map<String, List<DefectDefineEntity>> map = defectSchemeService.getSchemeByFid(fid);
            return success(map);
        }else {
            Map<String ,Map<String, List<DefectDefineEntity>>> map = defectSchemeService.getDefects(fid, craftProcedureId);
            return success(map);
        }
    }


    /**
     * 流水码过站检查
     *
     * @return
     */
    @Operation(summary = "流水码过站检查", description = "流水码过站检查")
    @PostMapping("/scanner/check")
    public Result<ProductFlowCodeResultEntity> scannerCheck(@RequestBody ScannerFlowCodeDTO scannerFlowCodeDTO) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + scannerFlowCodeDTO.getProductFlowCode() + scannerFlowCodeDTO.getFid(), new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("并发占用，稍后再试");
        }
        try {
            if (StringUtils.isBlank(scannerFlowCodeDTO.getProductFlowCode())) {
                throw new ResponseException("请输入流水码");
            }
            AddFlowCodeDTO addFlowCodeDTO = AddFlowCodeDTO.builder()
                    .productFlowCode(scannerFlowCodeDTO.getProductFlowCode())
                    .fid(scannerFlowCodeDTO.getFid())
                    .needFid(scannerFlowCodeDTO.getFid()!=null)
                    .craftProcedureId(scannerFlowCodeDTO.getCraftProcedureId())
                    .state(ProductFlowCodeRecordStateEnum.COMPLETE.getCode())
                    .workOrderNumber(scannerFlowCodeDTO.getWorkOrderNumber())
                    .isEndTime(true)
                    .build();
            return Result.success(scannerService.checkAddCodeRecord(addFlowCodeDTO));
        }finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + scannerFlowCodeDTO.getProductFlowCode() + scannerFlowCodeDTO.getFid());
        }
    }

    /**
     * 根据用户查询工位的产线列表
     *
     * @param
     * @return
     */
    @Operation(summary = "根据用户查询工位的产线列表")
    @PostMapping("/list/line/by/user")
    public Result<List<ProductionLineEntity>> selectProductionLineByUser(@RequestBody AppLineSelectDTO appLineSelectDTO) {
        return Result.success(appFacService.selectProductionLineByUser(appLineSelectDTO));
    }

    /**
     * 根据用户查询工位列表
     *
     * @param
     * @return
     */
    @Operation(summary = "根据用户查询工位列表")
    @PostMapping("/list/fac/by/user")
    public Result<List<AppFacResultDTO>> listFacByUser(@RequestBody AppFacSelectDTO appFacSelectDTO) {
        return Result.success(appFacService.listFacByUser(appFacSelectDTO));
    }

}
