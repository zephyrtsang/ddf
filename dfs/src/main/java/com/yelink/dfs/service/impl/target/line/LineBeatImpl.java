package com.yelink.dfs.service.impl.target.line;

import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.target.MethodConst;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.record.RecordLineBeatEntity;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacCalEuiService;
import com.yelink.dfs.service.target.MethodService;
import com.yelink.dfs.service.target.record.RecordLineBeatService;
import com.yelink.dfscommon.entity.dfs.FacCalEuiEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 产线节拍指标处理
 *
 * @author yejiarun
 * @Date 2021-03-03 15:47
 */
@Slf4j
@AllArgsConstructor
@Service(MethodConst.LINE_BEAT)
public class LineBeatImpl implements MethodService {

    public static final String FIVE_MIN = "FIVE_MIN";
    public static final String TEN_MIN = "TEN_MIN";
    public static final String ONE_HOUR = "ONE_HOUR";
    //    private static final String SUFFIX_ZERO = "0";
//    private static final String SUFFIX_FIVE = "5";
    private ProductionLineService productionLineService;
    //    private CommonService commonService;
    private RecordLineBeatService recordLineBeatService;
    //    private CountService countService;
    private RedisTemplate<String, Object> redisTemplate;
    private FacCalEuiService facCalEuiService;


    /*@Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(DateUtil.DATETIME_FORMAT_MIN_WITHOUT_SECOND);
        String dateStr = format.format(date);
        if (dateStr.endsWith(SUFFIX_ZERO) || dateStr.endsWith(SUFFIX_FIVE)) {
            try {
                //时间的秒归零
                date = format.parse(dateStr);
            } catch (ParseException e) {
                log.error("", e);
            }
            calculateBeat(targetModel.getModelId(), date, dateStr);
        }
    }*/
    @Async
    @Override
    public void deal(TargetModelEntity targetModel) {
        Result result = getResult();
        List<ProductionLineEntity> list = productionLineService.lambdaQuery()
                .eq(ProductionLineEntity::getIsCalBeat, true)
                .list();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //1、获取产线的计数器
        for (ProductionLineEntity lineEntity : list) {
            List<FacCalEuiEntity> euiEntities = facCalEuiService.lambdaQuery().eq(FacCalEuiEntity::getLineId, lineEntity.getProductionLineId()).list();
            Double fiveMinCount = 0.0;
            Double tenMinCount = 0.0;
            Double oneHourCount = 0.0;
            for (FacCalEuiEntity euiEntity : euiEntities) {
                fiveMinCount += getCount(euiEntity.getEui(), FIVE_MIN, result.window5mStart);
                tenMinCount += getCount(euiEntity.getEui(), TEN_MIN, result.window10mStart);
                oneHourCount += getCount(euiEntity.getEui(), ONE_HOUR, result.window1hStart);
            }

            //先查询是否有记录，有则不插入
            List<RecordLineBeatEntity> records = recordLineBeatService.lambdaQuery()
                    .eq(RecordLineBeatEntity::getLineId, lineEntity.getProductionLineId())
                    .eq(RecordLineBeatEntity::getTime, new Date(result.window5mStart)).list();
            RecordLineBeatEntity one;
            if (!records.isEmpty()) {
                one = records.get(0);
                one.setBeat5min(fiveMinCount);
                one.setBeat10min(tenMinCount);
                one.setBeat60min(oneHourCount);
                recordLineBeatService.updateById(one);
                //删除多余的记录
                for (int i = 1; i < records.size(); i++) {
                    recordLineBeatService.removeById(records.get(i).getId());
                }
            } else {
                one = RecordLineBeatEntity.builder()
                        .lineId(lineEntity.getProductionLineId())
                        .time(new Date(result.window5mStart))
                        .beat5min(fiveMinCount)
                        .beat10min(tenMinCount)
                        .beat60min(oneHourCount)
                        .build();
                recordLineBeatService.save(one);
            }
        }
    }

    private Double getCount(String eui, String window, long windowStart) {
        Object object = redisTemplate.opsForValue().get(RedisKeyPrefix.getWindowCount(eui, window, windowStart));
        if (object == null) {
            return 0.0;
        }
        Double count = 0.0;
        if (object instanceof Integer) {
            count = Double.valueOf((Integer) object);
        } else if (object instanceof Double) {
            count = (Double) object;
        }
        return count;
    }

    /*private void calculateBeat(Integer modelId, Date date, String dateStr) {
        LambdaQueryWrapper<ProductionLineEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(ProductionLineEntity::getIsCalBeat, true);
        List<ProductionLineEntity> list = productionLineMapper.selectList(qw);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<RecordLineBeatEntity> beatEntities = new ArrayList<>(list.size());
        //1、获取产线的计数器
        for (ProductionLineEntity lineEntity : list) {
            //频率小于1分钟，先查询是否有记录，有则不插入
            LambdaQueryWrapper<RecordLineBeatEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RecordLineBeatEntity::getLineId, lineEntity.getProductionLineId())
                    .eq(RecordLineBeatEntity::getTime, date);
            if (recordLineBeatService.count(wrapper) > 0) {
                continue;
            }

            List<FacilitiesEntity> facilities = commonService.getLastFacilities(lineEntity);
            double fiveMinCount = 0.0;
            double tenMinCount = 0.0;
            double oneHourCount = 0.0;
            Date fiveMinAgo = DateUtil.addMin(date, -5);
            for (FacilitiesEntity facility : facilities) {
                Integer fid = facility.getFid();
                FacSensorEntity facSensorEntity = commonService.getCounterFacSensor(fid, Constant.REPORT_LINE);
                if (facSensorEntity == null) {
                    continue;
                }
                String eui = facSensorEntity.getEui();
                fiveMinCount += countService.getCountForLineBeat(eui, fiveMinAgo, date);
                //10分钟
                if (dateStr.endsWith(SUFFIX_ZERO)) {
                    Date tenMinAgo = DateUtil.addMin(date, -10);
                    tenMinCount += countService.getCountForLineBeat(eui, tenMinAgo, date);
                }
                //1小时
                if (dateStr.endsWith("00")) {
                    Date oneHourAgo = DateUtil.addHour(date, -1);
                    oneHourCount += countService.getCountForLineBeat(eui, oneHourAgo, date);
                }
            }
            RecordLineBeatEntity entity = RecordLineBeatEntity.builder()
                    .lineId(lineEntity.getProductionLineId())
                    .time(date)
                    .build();
            if (fiveMinCount != 0) {
                double fiveMinBeat = MathUtil.divideDouble(5, fiveMinCount, 2);
                //换算成秒
                fiveMinBeat = MathUtil.round(fiveMinBeat * 60, 2);
                entity.setBeat5min(fiveMinBeat);
            }
            if (tenMinCount != 0) {
                double tenMinBeat = MathUtil.divideDouble(10, tenMinCount, 2);
                //换算成秒
                tenMinBeat = MathUtil.round(tenMinBeat * 60, 2);
                entity.setBeat10min(tenMinBeat);
            }
            if (oneHourCount != 0) {
                double oneHourBeat = MathUtil.divideDouble(60, oneHourCount, 2);
                //换算成秒
                oneHourBeat = MathUtil.round(oneHourBeat * 60, 2);
                entity.setBeat60min(oneHourBeat);
            }
            beatEntities.add(entity);
        }
        recordLineBeatService.saveBatch(beatEntities);
    }*/

    @Async
    public void saveBeat(String eui, Double count) {
        Result result = getResult();

        redisTemplate.opsForValue().increment(RedisKeyPrefix.getWindowCount(eui, FIVE_MIN, result.window5mStart), count);
        redisTemplate.opsForValue().increment(RedisKeyPrefix.getWindowCount(eui, TEN_MIN, result.window10mStart), count);
        redisTemplate.opsForValue().increment(RedisKeyPrefix.getWindowCount(eui, ONE_HOUR, result.window1hStart), count);

        redisTemplate.expire(RedisKeyPrefix.getWindowCount(eui, FIVE_MIN, result.window5mStart), 1, TimeUnit.HOURS);
        redisTemplate.expire(RedisKeyPrefix.getWindowCount(eui, TEN_MIN, result.window10mStart), 1, TimeUnit.HOURS);
        redisTemplate.expire(RedisKeyPrefix.getWindowCount(eui, ONE_HOUR, result.window1hStart), 1, TimeUnit.HOURS);
    }


    private static Result getResult() {
        long now = System.currentTimeMillis();
        int window5m = 5;
        int window10m = 10;
        int window1h = 60;
        long fiveMinDuration = Duration.ofMinutes(window5m).toMillis();
        long tenMinDuration = Duration.ofMinutes(window10m).toMillis();
        long oneHourDuration = Duration.ofMinutes(window1h).toMillis();

        // 5分钟窗口开始时间
        long window5mStart = now - (now % fiveMinDuration);
        // 10分钟窗口开始时间
        long window10mStart = now - (now % tenMinDuration);
        // 1小时窗口开始时间
        long window1hStart = now - (now % oneHourDuration);
        return new Result(window5mStart, window10mStart, window1hStart);
    }

    private static class Result {
        public final long window5mStart;
        public final long window10mStart;
        public final long window1hStart;

        public Result(long window5mStart, long window10mStart, long window1hStart) {
            this.window5mStart = window5mStart;
            this.window10mStart = window10mStart;
            this.window1hStart = window1hStart;
        }
    }


}
