package com.yelink.dfs.service.impl.target.sale;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.dto.SaleOrderQueryDTO;
import com.yelink.dfs.entity.target.record.dto.RecordSaleTargetDTO;
import com.yelink.dfs.mapper.target.record.RecordSaleTargetMapper;
import com.yelink.dfs.service.common.TargetThresholdCommonService;
import com.yelink.dfs.service.impl.target.AbstractMethodServiceImpl;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.target.TargetThresholdService;
import com.yelink.dfscommon.constant.ModelEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;


/**
 * @author idea
 */
@Slf4j
public abstract class AbstractModelMethodServiceImpl extends AbstractMethodServiceImpl {

    @Resource
    private TargetThresholdCommonService targetThresholdCommonService;
    @Resource
    private TargetThresholdService targetThresholdService;
    @Resource
    private CompanyService companyService;
    @Resource
    private RecordSaleTargetMapper recordSaleTargetMapper;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Resource
    private TargetModelService targetModelService;


    @Override
    public void deal(TargetModelEntity targetModel) {
//        log.info("指标名：{} 开始计算.", targetModel.getTargetCnname());
        // 查阈值
        /*Double targetValue = getTargetValueAndRecord(new Date(), true);
        ModelEntity model = ModelEntity.builder().type(getModelEnum().getType()).build();
        TargetThresholdEntity targetThreshold = targetThresholdService.getOne(Wrappers.lambdaQuery(TargetThresholdEntity.class).eq(TargetThresholdEntity::getTargetModelId, targetModel.getId()));
        if(targetThreshold == null) {
//            log.info("指标名：{} 未配置阈值.", targetModel.getTargetCnname());
            return;
        }
        // 通过结合抽象指标的实例，检测并报警
        VmTargetWrapper vm = new VmTargetWrapper(targetModel, targetThreshold, model, targetValue, getInstanceId());
        targetThresholdCommonService.judgeThreshold(vm);*/
    }

    /**
     * 统计实时查询并插入记录
     *
     * @param targetDate 某个时间点
     * @param recordFlag 是否需要插入
     * @return 指标值
     */
    private Double getTargetValueAndRecord(Date targetDate, boolean recordFlag) {
        // 统计实时查询
        SaleOrderQueryDTO queryDTO = SaleOrderQueryDTO.builder()
                .startDate(getStartDate(targetDate))
                .endDate(getEndDate(targetDate))
                // 统计周期： 要货日期
                .cycleTimeField("require_goods_date")
                .originDate(targetDate)
                .build();
        Double targetValue = getTargetClassMethod().apply(queryDTO);
        // 插入记录
        if (recordFlag) {
            RecordSaleTargetDTO recordSaleTargetDTO = RecordSaleTargetDTO.builder()
                    .timeUnit(getRecordTimeUnit())
                    .targetValue(targetValue)
                    .targetMethod(getTargetMethodName())
                    .timeRange(getTimeRange(targetDate))
                    .now(new Date())
                    .build();
            recordSaleTargetMapper.insertRecord(recordSaleTargetDTO);
        }
        return targetValue;
    }

    /**
     * 获取指标的记录值，没有则实时查
     *
     * @param targetDate 传入时间内
     * @return 指标记录
     */
    public Double getTargetValueByRecordIfExit(Date targetDate) {
        // 先判断指标模型是否在跑， 是则直接引用并持久化，否则只查询
        List<TargetModelEntity> list = targetModelService.getTargetModelEntities();

        boolean exitTargetModel = Optional.ofNullable(list).orElse(Collections.emptyList()).stream().anyMatch(e -> getTargetMethodName().equals(e.getMethodName()));
        if (exitTargetModel) {
            // 先查库， 没有再根据指标查
            RecordSaleTargetDTO query = RecordSaleTargetDTO.builder()
                    .timeUnit(getRecordTimeUnit())
                    .targetMethod(getTargetMethodName())
                    .timeRange(getTimeRange(targetDate))
                    .build();
            Double targetValue = recordSaleTargetMapper.selectRecord(query);
            if (targetValue != null) {
                return targetValue;
            }
        }
        // 不存在模型指标时不插入
        return getTargetValueAndRecord(targetDate, exitTargetModel);
    }

    /**
     * 获取实例id, 这里的抽象模型是以工厂的维度的，因此找到工厂即可
     *
     * @return 实例id
     */
    public Integer getInstanceId() {
        CompanyEntity one = companyService.getOne(Wrappers.emptyWrapper());
        return one.getCid();
    }


    /**
     * 获取记录时间单位
     *
     * @return 单位值
     */
    public abstract String getRecordTimeUnit();

    /**
     * 获取区间的起始时间
     *
     * @param someDate 某个时间
     * @return 区间的起始时间
     */
    public abstract Date getStartDate(Date someDate);

    /**
     * 获取区间的结束时间
     *
     * @param someDate 某个时间
     * @return 区间的结束时间
     */
    public abstract Date getEndDate(Date someDate);

    /**
     * 获取时间区间
     *
     * @param someDate 某个时间
     * @return 时间区间
     */
    public abstract String getTimeRange(Date someDate);

    /**
     * 获取指标的类方法
     *
     * @return fn
     */
    public abstract Function<SaleOrderQueryDTO, Double> getTargetClassMethod();

    /**
     * 获取模型枚举
     *
     * @return 模型枚举
     */
    public ModelEnum getModelEnum() {
        return ModelEnum.SALE_ORDER_TARGET;
    }

    /**
     * 计算比例。 排除分母=0的情况
     *
     * @param v1 分子
     * @param v2 分母
     * @return 比例
     */
    public double getRate(double v1, double v2) {
        if (Double.compare(v2, 0.0) == 0) {
            return 0;
        }
        return v1 / v2;
    }


}
