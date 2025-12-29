package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DevicePageDTO;
import com.yelink.dfs.open.v2.model.vo.DeviceDetailVO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * 设备台账增强Web搜索读取处理器
 * <p>
 * 基于CommonQueryService的逻辑，支持返回DeviceDetailVO实体类型
 * 支持附加信息设置，如设备状态、模型信息、管理人信息等
 * <p>
 * 支持的 queryAddition 参数：
 * <ul>
 *   <li>stateName - 查询设备状态名称</li>
 *   <li>modelName - 查询设备模型名称</li>
 *   <li>sensorList - 查询关联的传感器信息</li>
 *   <li>appendixEntity - 查询关联的附件信息</li>
 *   <li>workCenterEntities - 查询关联的工作中心信息</li>
 *   <li>maintainerName - 查询设备维护人姓名</li>
 *   <li>organizationInfo - 查询组织架构信息（厂区、车间、产线、工位名称）</li>
 *   <li>sum - 设置统计分析信息</li>
 * </ul>
 *
 * @author xuxinyu
 * @date 2025/10/11
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DeviceAccountSearchHandler extends AbstractModelWebSearchHandler<DeviceEntity, DeviceDetailVO> {

    private final CommonQueryService commonQueryService;
    private final DeviceService deviceService;

    /**
     * 默认数值常量
     */
    private static final Double DEFAULT_ZERO_VALUE = 0.0;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.DEVICE;
    }

    @Override
    public WebPageResult<DeviceDetailVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();


        // 执行基础查询
        Page<DeviceEntity> deviceEntityPage = commonQueryService.queryByConditions(getModelName(), queryDTO,
                DeviceEntity.class);

        // 转换为WebPageResult
        WebPageResult<DeviceEntity> result = new WebPageResult<>();
        BeanUtils.copyProperties(deviceEntityPage, result);

        // 设置设备的附加信息并转换数据
        List<DeviceDetailVO> deviceDetailVOS = deviceService.getDeviceDetailVOS(queryAddition, result.getRecords());

        // 查询相关数量的总数
        WebPageResult<DeviceDetailVO> convertResult = new WebPageResult<>(result.getCurrent(), result.getSize(), result.getTotal());

        if (queryAddition != null && queryAddition.contains("sum")) {
            DevicePageDTO devicePageDTO = calculateStatistics(deviceDetailVOS);
            convertResult.setSum(devicePageDTO);
        }

        convertResult.setRecords(deviceDetailVOS);

        return convertResult;
    }

    /**
     * 计算设备统计信息
     *
     * @param deviceDetailVOS 设备详情VO列表
     * @return 设备统计DTO
     */
    public DevicePageDTO calculateStatistics(List<DeviceDetailVO> deviceDetailVOS) {
        if (CollectionUtils.isEmpty(deviceDetailVOS)) {
            return DevicePageDTO.builder()
                    .totalCount(DEFAULT_ZERO_VALUE)
                    .runningCount(DEFAULT_ZERO_VALUE)
                    .standbyCount(DEFAULT_ZERO_VALUE)
                    .stoppedCount(DEFAULT_ZERO_VALUE)
                    .faultCount(DEFAULT_ZERO_VALUE)
                    .maintenanceCount(DEFAULT_ZERO_VALUE)
                    .build();
        }

        // 设备总数
        double totalCount = deviceDetailVOS.size();

        // 运行中设备数量（状态为1）
        long runningCount = deviceDetailVOS.stream()
                .filter(device -> Objects.equals(device.getState(), 1))
                .count();

        // 待机设备数量（状态为2）
        long standbyCount = deviceDetailVOS.stream()
                .filter(device -> Objects.equals(device.getState(), 2))
                .count();

        // 停机设备数量（状态为0）
        long stoppedCount = deviceDetailVOS.stream()
                .filter(device -> Objects.equals(device.getState(), 0))
                .count();

        // 故障设备数量（状态为3）
        long faultCount = deviceDetailVOS.stream()
                .filter(device -> Objects.equals(device.getState(), 3))
                .count();

        // 维修中设备数量（状态为4）
        long maintenanceCount = deviceDetailVOS.stream()
                .filter(device -> Objects.equals(device.getState(), 4))
                .count();

        return DevicePageDTO.builder()
                .totalCount(totalCount)
                .runningCount((double) runningCount)
                .standbyCount((double) standbyCount)
                .stoppedCount((double) stoppedCount)
                .faultCount((double) faultCount)
                .maintenanceCount((double) maintenanceCount)
                .build();
    }
}