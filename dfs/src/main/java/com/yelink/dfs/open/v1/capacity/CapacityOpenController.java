package com.yelink.dfs.open.v1.capacity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.capacity.CapacityEntity;
import com.yelink.dfs.entity.capacity.dto.CapacityGetDTO;
import com.yelink.dfs.entity.capacity.dto.CapacitySelectDTO;
import com.yelink.dfs.entity.capacity.dto.ProductionResourceDTO;
import com.yelink.dfs.open.v1.capacity.dto.CapacityInsertDTO;
import com.yelink.dfs.open.v1.capacity.vo.CapacityVO;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 产能列表 - 对外开放接口
 *
 * @author liangyurong
 * @date 2022-09-19
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/capacity")
@Tag(name = "配置中心/V1/产能列表接口")
public class CapacityOpenController extends BaseController {

    @Autowired
    private CapacityService capacityService;
    @Resource
    private MaterialService materialService;

    /**
     * 产能配置列表
     *
     * @return
     */
    @Operation(summary = "查询产能列表", description = "查询产能列表")
    @PostMapping("/list")
    public ResponseData getList(@RequestBody CapacitySelectDTO dto) {
        Page<CapacityEntity> page = capacityService.getList(dto);
        Page<CapacityVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<CapacityVO> voList = getCapacityVoList(page.getRecords());
        voPage.setRecords(voList);
        return ResponseData.success(voPage);
    }

    private List<CapacityVO> getCapacityVoList(List<CapacityEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(CapacityVO::convertToVo).collect(Collectors.toList());
    }


    @GetMapping("/detail/{capacityId}")
    @Operation(summary = "查询产能详情", description = "查询产能详情")
    @Parameters({
            @Parameter(name = "capacityId", description = "产能id")
    })
    public Result<CapacityVO> getSchemeDetail(@PathVariable Integer capacityId) {
        CapacityEntity entity = capacityService.getById(capacityId);
        CapacityVO vo = CapacityVO.convertToVo(entity);
        return Result.success(vo);
    }


    @PostMapping("/add")
    @Operation(summary = "添加产能", description = "添加产能")
    public Result addCapacity(@RequestBody @Validated CapacityInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        CapacityEntity entity = CapacityInsertDTO.convertToEntity(dto);
        entity.setCreateTime(new Date());
        if (capacityService.addCapacity(entity)) {
            return Result.success(entity);
        } else {
            return Result.fail();
        }
    }

    @Operation(summary = "修改产能", description = "修改产能")
    @PutMapping("/edit")
    public Result editCapacity(@RequestBody CapacityInsertDTO dto) {
        CapacityEntity entity = CapacityInsertDTO.convertToEntity(dto);
        entity.setCreateTime(new Date());
        if (capacityService.editCapacity(entity)) {
            return Result.success();
        } else {
            return Result.fail();
        }
    }

    @Parameters({
            @Parameter(name = "capacityId", description = "产能id")
    })
    @Operation(summary = "删除产能", description = "删除产能")
    @DeleteMapping("/remove/{capacityId}")
    public Result removeDefine(@PathVariable Integer capacityId) {
        capacityService.removeCapacityById(capacityId);
        return Result.success();
    }


    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            capacity.add：新增产能
            capacity.update：修改产能
            capacity.delete：删除产能
            capacity.analyse：产能利用率分析
            capacity.addStandard：新增产能标准
            capacity.updateStandard：修改产能标准""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增产能", description = "capacity.add"),
                    @Parameter(name = "修改产能", description = "capacity.update"),
                    @Parameter(name = "删除产能", description = "pcapacity.delete"),
                    @Parameter(name = "产能利用率分析", description = "capacity.analyse"),
                    @Parameter(name = "新增产能标准", description = "capacity.addStandard"),
                    @Parameter(name = "修改产能标准", description = "capacity.updateStandard"),
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<CapacityEntity>> message() {
        return KafkaMessageResult.success();
    }

    @Operation(summary = "获取产能", description = "推荐使用v2版本的产能接口\n" +
            "产能优先级计算算法如下（生产资源包括主资源和关联资源，如涉及到生产资源的，生产资源里的关联资源比主资源的优先级要高）：\n" +
            "1. 物料+物料类型+关联资源+生产资源类型+工作中心+厂区\n" +
            "2. 物料+物料类型+主资源+生产资源类型+工作中心+厂区\n" +
            "3. 物料+物料类型+关联资源+生产资源类型+工作中心\n" +
            "4. 物料+物料类型+主资源+生产资源类型+工作中心\n" +
            "5. 物料+物料类型+关联资源+生产资源类型+厂区\n" +
            "6. 物料+物料类型+主资源+生产资源类型+厂区\n" +
            "7. 物料+物料类型+关联资源+工作中心+厂区\n" +
            "8. 物料+物料类型+主资源+工作中心+厂区\n" +
            "9. 物料+物料类型+生产资源类型+工作中心+厂区\n" +
            "10. 物料类型+关联资源+生产资源类型+工作中心+厂区\n" +
            "11. 物料类型+主资源+生产资源类型+工作中心+厂区\n" +
            "12. 物料+物料类型+关联资源+生产资源类型\n" +
            "13. 物料+物料类型+主资源+生产资源类型\n" +
            "14. 物料+物料类型+关联资源+工作中心\n" +
            "15. 物料+物料类型+主资源+工作中心\n" +
            "16. 物料+物料类型+关联资源+厂区\n" +
            "17. 物料+物料类型+主资源+厂区\n" +
            "18. 物料+物料类型+生产资源类型+工作中心\n" +
            "19. 物料+物料类型+生产资源类型+厂区\n" +
            "20. 物料+物料类型+工作中心+厂区\n" +
            "21. 物料类型+关联资源+生产资源类型+工作中心\n" +
            "22. 物料类型+主资源+生产资源类型+工作中心\n" +
            "23. 物料类型+关联资源+生产资源类型+厂区\n" +
            "24. 物料类型+主资源+生产资源类型+厂区\n" +
            "25. 物料类型+关联资源+工作中心+ 厂区\n" +
            "26. 物料类型+主资源+工作中心+ 厂区\n" +
            "27. 物料类型+生产资源类型+工作中心+厂区\n" +
            "28. 关联资源+生产资源类型+工作中心+厂区\n" +
            "29. 主资源+生产资源类型+工作中\n" +
            "30. 物料+物料类型+关联资源\n" +
            "31. 物料+物料类型+主资源\n" +
            "32. 物料+物料类型+生产资源类型\n" +
            "33. 物料+物料类型+工作中心\n" +
            "34. 物料+物料类型+厂区\n" +
            "35. 物料类型+关联资源+生产资源类型\n" +
            "36. 物料类型+主资源+生产资源类型\n" +
            "37. 物料类型+关联资源+工作中心\n" +
            "38. 物料类型+主资源+工作中心\n" +
            "39. 物料类型+关联资源+厂区\n" +
            "40. 物料类型+主资源+厂区\n" +
            "41. 物料类型+生产资源类型+工作中心 \n" +
            "42. 物料类型+生产资源类型+厂区\n" +
            "43. 物料类型+工作中心+厂区\n" +
            "44. 关联资源+生产资源类型+工作中心\n" +
            "45. 主资源+生产资源类型+工作中心\n" +
            "46. 关联资源+生产资源类型+厂区\n" +
            "47. 主资源+生产资源类型+厂区\n" +
            "48. 关联资源+工作中心+厂区\n" +
            "49. 主资源+工作中心+厂区\n" +
            "50. 生产资源类型+工作中心+厂区\n" +
            "51. 物料+物料类型\n" +
            "52. 物料类型+关联资源\n" +
            "53. 物料类型+主资源\n" +
            "54. 物料类型+生产资源类型\n" +
            "55. 物料类型+工作中心\n" +
            "56. 物料类型+厂区\n" +
            "57. 关联资源+生产资源类型\n" +
            "58. 主资源+生产资源类型\n" +
            "59. 关联资源+工作中心\n" +
            "60. 主资源+工作中心\n" +
            "61. 关联资源+产区\n" +
            "62. 主资源+厂区\n" +
            "63. 生产资源类型+工作中心\n" +
            "64. 生产资源类型+厂区\n" +
            "65. 工作中心+厂区\n" +
            "66. 物料类型\n" +
            "67. 关联资源\n" +
            "68. 主资源\n" +
            "69. 生产资源类型\n" +
            "70. 工作中心\n" +
            "71. 厂区")
    @Parameters({
            @Parameter(name = "productBasicUnitType", description = "产能类型,允许取值为\n" +
                    "lineCapacity : 制造单元产能\n" +
                    "deviceCapacity : 设备产能\n" +
                    "teamCapacity : 班组产能"),
            @Parameter(name = "materialCode", description = "物料编码"),
            @Parameter(name = "productBasicUnitId", description = "生产资源id"),
            @Parameter(name = "workCenterId", description = "工作中心id"),
    })
    @PostMapping("/get/by/material/code")
    public ResponseData getCapacityByMaterialCode(@RequestParam String productBasicUnitType,
                                                  @RequestParam(required = false) Integer productBasicUnitId,
                                                  @RequestParam(required = false) Integer relatedResourceId,
                                                  @RequestParam String materialCode,
                                                  @RequestParam(required = false) Integer workCenterId
    ) {
        // 产能类型转换为系统认识的工作中心类型
        String workCenterType;
        if (productBasicUnitType.equals(Constant.LINE_CAPACITY)) {
            workCenterType = WorkCenterTypeEnum.LINE.getCode();
        } else if (productBasicUnitType.equals(Constant.TEAM_CAPACITY)) {
            workCenterType = WorkCenterTypeEnum.TEAM.getCode();
        } else {
            workCenterType = WorkCenterTypeEnum.DEVICE.getCode();
        }
        CapacityGetDTO selectDTO = CapacityGetDTO.builder()
                .materialCode(materialCode)
                .workCenterId(workCenterId)
                .mainResourceDTOS(Objects.nonNull(productBasicUnitId) ? Collections.singletonList(ProductionResourceDTO.builder()
                        .workCenterType(workCenterType)
                        .productionBasicUnitId(productBasicUnitId)
                        .build()) : null)
                .relatedResourceDTOS(Objects.nonNull(relatedResourceId) ? Collections.singletonList(ProductionResourceDTO.builder()
                        .workCenterType(workCenterType)
                        .productionBasicUnitId(relatedResourceId)
                        .build()) : null)
                .build();
        return ResponseData.success(capacityService.getCapacity(selectDTO));
    }

}
