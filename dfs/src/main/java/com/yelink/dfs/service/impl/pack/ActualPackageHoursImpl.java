package com.yelink.dfs.service.impl.pack;

import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.pack.PackageOrderService;
import com.yelink.dfs.service.pack.RecordPackageOrderStateService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfscommon.constant.dfs.pack.PackageOrderStateEnum;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;


/**
 * @Description: 包装工单实际工时指标处理
 * @Author: zengzhengfu
 * @Date: 2022/6/27
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.ACTUAL_PACKAGE_HOURS)
public class ActualPackageHoursImpl implements MethodService {

    private RedisTemplate<String, Object> redisTemplate;
    private PackageOrderService packageOrderService;
    private RecordPackageOrderStateService packageOrderStateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deal(TargetModelEntity entity) {
        //加锁，避免本次没处理完，下一个周期被触发，引起cpu飙高
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(MethodConst.ACTUAL_PACKAGE_HOURS, 0, 20, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            return;
        }

        try {
            dealWorkOrder();
        } catch (Exception e) {
            log.error("包装工单实际工时处理过程发送错误", e);
        } finally {
            redisTemplate.delete(MethodConst.ACTUAL_PACKAGE_HOURS);
        }

    }

    /**
     * 只刷新投产状态的工作时长
     */
    private void dealWorkOrder() {
        List<PackageOrderEntity> list = packageOrderService.lambdaQuery().eq(PackageOrderEntity::getState, PackageOrderStateEnum.PACKAGING.getCode()).list();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (PackageOrderEntity packageOrderEntity : list) {
            try {
                getPackageOrderProductDuration(packageOrderEntity);
            } catch (Exception e) {
                log.error("包装工单号：{}实际工时指标处理异常：", packageOrderEntity.getPackageOrderNumber(), e);
            }
        }
    }

    /**
     * 获取工单包装时长
     *
     * @param packageOrderEntity
     */
    private void getPackageOrderProductDuration(PackageOrderEntity packageOrderEntity) {
        //若 该工单没有完成状态，则是包装工单的 当前时间 与 包装状态 之间的时长
        //1.获取当前工单号在完工状态的最新时间
        //计算第一次包装到完成的时长(期间减去挂起的时长)
        Double packageHours = packageOrderStateService.getPackageToFinishedDuration(packageOrderEntity.getPackageOrderNumber());
        //工单的包装时长
        if (packageHours < 0) {
            packageHours = 0.0;
        }
        PackageOrderEntity temp = PackageOrderEntity.builder()
                .id(packageOrderEntity.getId())
                .actualPackageHours(packageHours)
                .build();
        packageOrderService.updateById(temp);
    }
}
