package com.yelink.dfs.open.v1.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.constant.model.FacilitiesCountTypeEnum;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacSelectDTO;
import com.yelink.dfs.open.v1.model.dto.FacilitiesBindDTO;
import com.yelink.dfs.open.v1.model.dto.FacilitiesInsertDTO;
import com.yelink.dfs.open.v1.model.dto.FacilitiesPageDTO;
import com.yelink.dfs.open.v1.model.dto.FacilitiesResDTO;
import com.yelink.dfs.open.v1.model.dto.FacilitiesSensorPageDTO;
import com.yelink.dfs.open.v1.model.dto.FacilitiesUpdateDTO;
import com.yelink.dfs.open.v1.model.dto.FacilityDetailDTO;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.sys.AppFacService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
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
import java.util.Objects;


/**
 * @Description: 设施接口 ，采集器的绑定操作
 * @Author: zhengfu ，shuang
 * @Date: 2020/12/3
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/facilities")
@Tag(name = "工作中心/V1/工位信息接口")
public class FacilitiesOpenController extends BaseController {

    private FacilitiesService facilitiesService;
    private AppFacService appFacService;

    /**
     * 添加工位
     *
     * @return
     */
    @Operation(summary = "添加工位", description = "返回状态码说明：\n" +
            "5113：所填写工位名称已存在")
    @PostMapping("/insert")
    @OpLog(module = "工厂配置",
            opType = OperationType.ADD,
            objectType = "工位",
            detail = "新增了工位编码为#{fcodes}的工位信息",
            serviceClass = FacilitiesService.class
    )
    public Result addFacilities(@RequestBody @Valid FacilitiesInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        String type = FacilitiesTypeEnum.CUBICLE.getInterfaceType();
        FacilitiesEntity entity = JacksonUtil.convertObject(dto, FacilitiesEntity.class);
        if (entity.getIsCheck().equals(FacilitiesCountTypeEnum.NONE.getCode())) {
            entity.setIsMain(false);
        }
        facilitiesService.addFacilities(entity, type);
        return Result.success(entity.getFid());
    }

    /**
     * 更新生产设备、工作站、安全设施
     *
     * @return
     */
    @Operation(summary = "更新工位", description = "返回状态码说明：\n" +
            "1208：操作此条数据失败")
    @PutMapping("/update")
    // @OperLog(module = "工厂配置", type = OperationType.UPDATE, desc = "更新了工位编码为#{fcode}的工位信息")
    @OpLog(module = "工厂配置",
            opType = OperationType.UPDATE,
            objectType = "工位",
            detail = "修改了工位编码为#{fcode}的工位信息",
            serviceClass = FacilitiesService.class,
            idField = "#entity.fid"
    )
    public Result update(@RequestBody @Valid FacilitiesUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        FacilitiesEntity entity = JacksonUtil.convertObject(dto, FacilitiesEntity.class);
        entity.setUpdateTime(new Date());
        if (entity.getIsCheck().equals(FacilitiesCountTypeEnum.NONE.getCode())) {
            entity.setIsMain(false);
        }
        entity.setTypeOneCode(FacilitiesTypeEnum.CUBICLE.getCode());
        facilitiesService.updateFacilities(entity);
        return Result.success();
    }

    /**
     * 工位绑定采集器
     *
     * @param dto
     * @return
     */
    @Operation(summary = "工位绑定采集器")
    @PostMapping("/bind")
    @OpLog(module = "工厂配置",
            opType = OperationType.UPDATE,
            objectType = "工位",
            detail = "绑定了fid为#{fid}的传感器"
    )
    public Result bind(@RequestBody @Valid FacilitiesBindDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        facilitiesService.bind(dto.getFid(), dto.getEuis());
        return Result.success();
    }

    /**
     * 查询生产设备、工作站、安全设施
     *
     * @param dto
     * @return
     */
    @Operation(summary = "分页条件查询工位列表")
    @PostMapping("/list")
    public Result<PageResult<FacilitiesResDTO>> list(@RequestBody FacilitiesPageDTO dto) {
        Page page = facilitiesService.getList(dto.getCurrent(), dto.getSize(), dto.getName(), dto.getType(), dto.getFcode(),
                dto.getLineId(), dto.getOrderBy(), dto.getModelName(), dto.getFullModelName());
        return Result.success(page, FacilitiesResDTO.class);
    }

    /**
     * 根据ID查询工位
     *
     * @return
     */
    @Operation(summary = "根据ID查询工位")
    @Parameter(name = "fid", description = "工位ID")
    @GetMapping("/select/{fid}")
    public Result<FacilitiesEntity> detail(@PathVariable("fid") Integer id) {
        FacilitiesEntity detail = facilitiesService.detail(id);
        return Result.success(detail);
    }

    /**
     * 根据ID查询工位
     *
     * @return
     */
    @Operation(summary = "根据编码查询工位")
    @PostMapping("/select")
    public Result<FacilitiesEntity> detail(@RequestBody FacilityDetailDTO param) {
        FacilitiesEntity facilitiesEntity = facilitiesService.lambdaQuery().eq(FacilitiesEntity::getFcode, param.getCode()).one();
        if (Objects.isNull(facilitiesEntity)) {
            return Result.success();
        }
        return Result.success(facilitiesService.detail(facilitiesEntity.getFid()));
    }

    /**
     * 删除工位
     *
     * @param fid
     * @return
     */
    @Operation(summary = "删除工位", description = """
            返回状态码说明：
            5108：所填写厂区名称已存在
            5106：所填写厂区编号已存在
            1208：操作此条数据失败""")
    @Parameter(name = "fid", description = "工位ID")
    @DeleteMapping("/delete/{fid}")
    public Result delete(@PathVariable("fid") Integer fid) {
        facilitiesService.deleteFac(fid);
        return Result.success();
    }

    /**
     * 查询工位下的采集器
     *
     * @return
     */
    @Operation(summary = "查询工位下的采集器")
    @PostMapping("/sensor/list/{fid}")
    public Result<PageResult<SensorEntity>> list(@RequestBody FacilitiesSensorPageDTO dto) {
        return Result.success(facilitiesService.sensorlistByPage(dto.getFid(), dto.getSize(), dto.getCurrent()));
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            facilities.add：新增工位
            facilities.update：更新工位
            facilities.delete：删除工位""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增工位", description = "facilities.add"),
                    @Parameter(name = "更新工位", description = "facilities.update"),
                    @Parameter(name = "删除工位", description = "facilities.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<FacilitiesEntity>> message() {
        return KafkaMessageResult.success();
    }


    /**
     * 获取小程序对应的产线下工位列表
     *
     * @param
     * @return
     */
    @Operation(summary = "获取小程序对应的产线下工位列表")
    @PostMapping("/list/by/fac")
    public Result selectProductionLine(@RequestBody AppFacSelectDTO appFacSelectDTO) {
        return Result.success(appFacService.listFac(appFacSelectDTO.getAppId(), appFacSelectDTO.getLineId(), appFacSelectDTO.getWorkOrderNumber()));
    }

    /**
     * 查询所有工位
     * @param
     * @return
     */
    @Operation(summary = "查询所有工位")
    @GetMapping("/list/all")
    public Result<List<FacilitiesEntity>> listAll() {
        return Result.success(facilitiesService.list());
    }

}

