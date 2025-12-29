package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderDayCountEntity;
import com.yelink.dfs.entity.order.RecordWorkOrderLineDayCountEntity;
import com.yelink.dfs.entity.screen.vo.ProductionLineOutputVO;
import com.yelink.dfs.mapper.order.RecordWorkOrderDayCountMapper;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.RecordWorkOrderDayCountService;
import com.yelink.dfs.service.order.RecordWorkOrderLineDayCountService;
import com.yelink.dfs.service.screen.ProductionLineOutputService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Impl
 * @author liangyurong
 * @date 2022-08-11
 */
@Service
@Slf4j
public class ProductionLineOutputServiceImpl extends ServiceImpl<RecordWorkOrderDayCountMapper, RecordWorkOrderDayCountEntity> implements ProductionLineOutputService {

    @Autowired
    private ProductionLineService productionLineService;
    @Autowired
    private RecordWorkOrderDayCountService recordWorkOrderDayCountService;
    @Autowired
    private RecordWorkOrderLineDayCountService recordWorkOrderLineDayCountService;

    @Override
    public List<ProductionLineOutputVO> getByGid(Integer gid, String startDate, String endDate) {
        // 返回结果
        List<ProductionLineOutputVO> list = new ArrayList<>();
        // 根据车间id找到所有产线信息
        LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionLineEntity::getGid,gid);
        List<ProductionLineEntity> productionLineList = productionLineService.list(wrapper);
        // 没有找到直接返回
        if (CollectionUtils.isEmpty(productionLineList)) {
            return list;
        }
        // 根据时间决定计算方式
        if (StringUtils.isBlank(startDate) || StringUtils.isBlank(endDate)) {
            // 今天：获取昨天和当天的产量
            for (ProductionLineEntity entity : productionLineList) {
                Integer lineId = entity.getProductionLineId();
                // 计算某产线的今日产量
                LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> todayWrapper = new LambdaQueryWrapper<>();
                todayWrapper.eq(RecordWorkOrderLineDayCountEntity::getLineId,lineId);
                String today = getTodayStr();
                todayWrapper.eq(RecordWorkOrderLineDayCountEntity::getTime,today);
                List<RecordWorkOrderLineDayCountEntity> todayList = recordWorkOrderLineDayCountService.list(todayWrapper);
                double todaySumVal = todayList.stream().mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();
                // 计算某产线的昨日产量
                LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> yesterdayWrapper = new LambdaQueryWrapper<>();
                yesterdayWrapper.eq(RecordWorkOrderLineDayCountEntity::getLineId,lineId);
                String yesterday = getYesterdayStr();
                yesterdayWrapper.eq(RecordWorkOrderLineDayCountEntity::getTime,yesterday);
                List<RecordWorkOrderLineDayCountEntity> yesterdayList = recordWorkOrderLineDayCountService.list(yesterdayWrapper);
                double yesterdaySumVal = yesterdayList.stream().mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();
                // 构建返回对象
                ProductionLineOutputVO outputVO = ProductionLineOutputVO.builder().name(entity.getName()).todayValue(todaySumVal).lastValue(yesterdaySumVal).build();
                list.add(outputVO);
            }
        }else {
            // 时间段：获取某时间段的产线总和
            for (ProductionLineEntity entity : productionLineList) {
                LambdaQueryWrapper<RecordWorkOrderLineDayCountEntity> dayCountWrapper = new LambdaQueryWrapper<>();
                Integer lineId = entity.getProductionLineId();
                dayCountWrapper.eq(RecordWorkOrderLineDayCountEntity::getLineId,lineId);
                dayCountWrapper.ge(RecordWorkOrderLineDayCountEntity::getTime,startDate);
                dayCountWrapper.le(RecordWorkOrderLineDayCountEntity::getTime,endDate);
                List<RecordWorkOrderLineDayCountEntity> dayCountList = recordWorkOrderLineDayCountService.list(dayCountWrapper);
                double sumVal = dayCountList.stream().mapToDouble(RecordWorkOrderLineDayCountEntity::getCount).sum();
                // 计算某产线某个时间段的总产量
                ProductionLineOutputVO outputVO = ProductionLineOutputVO.builder().name(entity.getName()).sumValue(sumVal).build();
                list.add(outputVO);
            }

        }

        return list;
    }

    /**
     * 返回今天 , String类型 , yyyy-MM-dd
     * @return
     */
    private static String getTodayStr(){
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        return df.format(new Date());
    }

    /**
     * 返回昨天 , String类型 , yyyy-MM-dd
     * @return
     */
    private static String getYesterdayStr(){
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        return df.format(getYesterdayDate());
    }

    /**
     * 返回昨天 ， Date类型
     * @return
     */
    private static Date getYesterdayDate(){
        Date now = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(now);
        c.add(Calendar.DAY_OF_MONTH, -1);
        return c.getTime();
    }

}
