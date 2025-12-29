package com.yelink.dfs.open.v1.locationMachine;


import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.pack.PackageBoxStateEnum;
import com.yelink.dfs.entity.pack.PackageBoxEntity;
import com.yelink.dfs.entity.pack.PackageBoxMacSnRelationEntity;
import com.yelink.dfs.entity.pack.PackageLevelEntity;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.dto.PackageOrderDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageBoxOpenSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageCompleteDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageCreateBoxDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageNumUpdateDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageOrderDetailDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageScanDTO;
import com.yelink.dfs.service.pack.PackageBoxMacSnRelationService;
import com.yelink.dfs.service.pack.PackageBoxService;
import com.yelink.dfs.service.pack.PackageLevelService;
import com.yelink.dfs.service.pack.PackageOrderService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.pack.PackageBoxRelateTypeEnum;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 包装工位机对外接口
 *
 * @author zhuang
 * @Date 2022/10/19 21:33
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/package/machine")
@Tag(name = "工作中心/V1/包装工位机接口(包装工单)")
public class PackageMachineOpenController extends BaseController {

    private PackageOrderService packageOrderService;
    private PackageLevelService packageLevelService;
    private PackageBoxService packageBoxService;
    private PackageBoxMacSnRelationService packageBoxMacSnRelationService;

    /**
     * 查询包装工单列表
     *
     * @param
     * @return
     */
    @Operation(summary = "查询包装工单列表", description = "查询包装工单列表")
    @PostMapping("/order/list")
    public Result<PageResult<PackageOrderEntity>> getOrderList(@RequestBody PackageOrderDTO dto) {
        return Result.success(packageOrderService.getList(dto, null));
    }

    /**
     * 根据方案查询包装层级列表（只查询每层的关键物料）
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "packageSchemeCode", description = "包装方案编码")
    })
    @Operation(summary = "根据方案查询包装层级列表（只查询每层的关键物料）", description = "根据方案查询包装层级列表（只查询每层的关键物料）")
    @GetMapping("/package/list")
    public Result<List<PackageLevelEntity>> getPackageLevelList(@RequestParam String packageSchemeCode) {
        List<PackageLevelEntity> list = packageLevelService.lambdaQuery().eq(PackageLevelEntity::getSchemeCode, packageSchemeCode)
                .eq(PackageLevelEntity::getSeq, Constants.ONE).list();
        packageLevelService.showName(list);
        return Result.success(list);
    }

    /**
     * 根据条码查询包装工单
     *
     * @param
     * @return
     */
    @Parameters({
            @Parameter(name = "code", description = "条码")
    })
    @Operation(summary = "根据条码查询包装工单", description = "根据条码查询包装工单")
    @GetMapping("/package/order/by/code")
    public Result<List<PackageOrderEntity>> getPackageOrderByCode(@RequestParam String code) {
        return Result.success(packageOrderService.getPackageOrderByCode(code));
    }

    /**
     * 查询包装工单信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/package/order/detail")
    @Operation(summary = "查询包装工单信息", description = "可自定义查询需要关联的数据")
    public Result<PackageOrderEntity> detail(@RequestBody PackageOrderDetailDTO dto) {
        PackageOrderEntity entity = packageOrderService.lambdaQuery()
                .eq(PackageOrderEntity::getPackageOrderNumber, dto.getPackageOrderNumber()).one();
        packageOrderService.showName(Stream.of(entity).collect(Collectors.toList()), dto);
        return Result.success(entity);
    }

    /**
     * 获取本层级已包装数
     */
    @Parameters({
            @Parameter(name = "packageNumber", description = "包装工单号"),
            @Parameter(name = "packageLevelId", description = "包装层级ID")
    })
    @Operation(summary = "获取本层级已包装数", description = "获取本层级已包装数")
    @GetMapping("/get/level/package/num")
    public Result<Long> getLevelPackageNumber(@RequestParam String packageNumber,
                                              @RequestParam Integer packageLevelId) {
        Long count = packageBoxService.lambdaQuery()
                .eq(PackageBoxEntity::getPackageContainerId, packageLevelId)
                .eq(PackageBoxEntity::getWorkOrderNumber, packageNumber)
                .eq(PackageBoxEntity::getRelateType, PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode())
                .eq(PackageBoxEntity::getState, PackageBoxStateEnum.PACKAGE_COMPLETED.getCode())
                .count();
        return Result.success(count);
    }

    /**
     * 生成箱标
     */
    @Operation(summary = "生成箱标", description = "生成箱标")
    @PostMapping("/general/package/create/box")
    public Result<PackageBoxEntity> createBox(@RequestBody PackageCreateBoxDTO dto) {
        Assert.isTrue(StringUtils.isNotBlank(dto.getBoxNumber()), "boxNumber不能为空");
        if (StringUtils.isBlank(dto.getUsername())) {
            dto.setUsername(getUsername());
        }
        dto.setRelateType(PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        PackageBoxEntity packageBox = packageBoxService.createBox(dto);
        return Result.success(packageBox);
    }

    /**
     * 外包装码扫码
     */
    @Operation(summary = "外包装码扫码", description = "外包装码扫码")
    @PostMapping("/package/scan/code")
    public Result packageScanCode(@RequestBody PackageScanDTO dto) {
        packageBoxService.packageScanCode(dto);
        return Result.success();
    }

    /**
     * 被包装物料码扫码,添加关联
     */
    @Operation(summary = "被包装物料码扫码,添加关联", description = "被包装物料码扫码,添加关联")
    @PostMapping("/package/scan/relevance/code")
    public Result packageScanRelevanceCode(@RequestBody PackageScanDTO dto) {
        packageBoxService.packageScanRelevanceCode(dto);
        return Result.success();
    }

    /**
     * 移除本层所有条码关联关系
     */
    @Operation(summary = "移除本层所有条码关联关系", description = "移除本层所有条码关联关系")
    @DeleteMapping("/package/remove/all")
    public Result packageRemoveAllRelation(@RequestBody PackageCompleteDTO dto) {
        packageBoxService.packageRemoveAllRelation(dto);
        return Result.success();
    }

    /**
     * 移除条码关联关系
     */
    @Operation(summary = "移除条码关联关系", description = "移除条码关联关系")
    @DeleteMapping("/package/remove/relate")
    public Result packageRemoveRelation(@RequestBody PackageScanDTO dto) {
        packageBoxService.generalPackageRemoveRelation(dto.getCode(), dto.getBoxNumber(), dto.getRelateNumber(), dto.getFid(), PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        return Result.success();
    }

    /**
     *  查询被包装物料码列表
     */
    @Parameters({
            @Parameter(name = "boxNumber", description = "本层包装码"),
            @Parameter(name = "relateNumber", description = "包装工单号")
    })
    @Operation(summary = "查询被包装物料码列表", description = "查询被包装物料码列表")
    @GetMapping("/package/relevance/list")
    public Result<List<PackageBoxMacSnRelationEntity>> listMacSn(@RequestParam String boxNumber,
                                                                 @RequestParam String relateNumber) {
        PackageBoxEntity packageBox = packageBoxService.getPackageBoxByNumber(boxNumber, relateNumber, PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        List<PackageBoxMacSnRelationEntity> list = packageBoxMacSnRelationService.lambdaQuery()
                .eq(PackageBoxMacSnRelationEntity::getBoxId, packageBox.getId())
                .orderByDesc(PackageBoxMacSnRelationEntity::getCreateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 查询包装码列表（换箱包装、包装历史）
     */
    @Operation(summary = "查询包装码列表（换箱包装、包装历史）", description = "查询包装码列表（换箱包装、包装历史）")
    @PostMapping("/package/box/list")
    public Result listPackageBox(@RequestBody PackageBoxOpenSelectDTO dto) {
        dto.setRelateType(PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        List<PackageBoxEntity> list = packageBoxService.listPackageBox(dto);
        return Result.success(list);
    }

    /**
     * 完成包装
     */
    @Operation(summary = "完成包装", description = "完成包装")
    @PostMapping("/package/complete")
    public Result packageComplete(@RequestBody PackageCompleteDTO dto) {
        dto.setUsername(getUsername());
        dto.setRelateType(PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        return Result.success(packageBoxService.generalPackageComplete(dto));
    }

    /**
     * 拆箱
     */
    @Operation(summary = "拆箱", description = "拆箱")
    @PostMapping("/package/unboxing")
    public Result packageUnboxing(@RequestBody PackageCompleteDTO dto) {
        dto.setUsername(getUsername());
        dto.setRelateType(PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        return Result.success(packageBoxService.packageUnboxing(dto));
    }

    /**
     * 修改被包装物料批次的数量
     */
    @Operation(summary = "修改被包装物料批次的数量", description = "修改被包装物料批次的数量")
    @PostMapping("/package/update/batch/num")
    public Result updateBatchNum(@RequestBody PackageNumUpdateDTO dto) {
        dto.setRelateType(PackageBoxRelateTypeEnum.PACKAGE_ORDER.getCode());
        packageBoxService.updateBatchNum(dto);
        return Result.success();
    }

}
