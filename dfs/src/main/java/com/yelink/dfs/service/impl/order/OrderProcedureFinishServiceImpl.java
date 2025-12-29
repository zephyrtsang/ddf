package com.yelink.dfs.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.mapper.order.OrderProcedureFinishMapper;
import com.yelink.dfs.service.order.OrderProcedureFinishService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfscommon.entity.ams.OrderProcedureFinishEntity;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author Chensn
 * @Date 2022-04-28 21:00
 */
@Slf4j
@Service
public class OrderProcedureFinishServiceImpl extends ServiceImpl<OrderProcedureFinishMapper, OrderProcedureFinishEntity> implements OrderProcedureFinishService {

    @Lazy
    @Autowired
    private CraftProcedureService craftProcedureService;

    @Override
    public Map<String, Double> getYieldByProductOrders(List<String> productOrderNumbers) {
        if (CollectionUtils.isEmpty(productOrderNumbers)) {
            return new HashMap<>();
        }
        //查找订单相关所有工序报工数
        List<OrderProcedureFinishEntity> finishEntities = this.lambdaQuery()
                .in(OrderProcedureFinishEntity::getOrderNumber, productOrderNumbers)
                .list();
        Map<String, List<OrderProcedureFinishEntity>> map = finishEntities.stream()
                .collect(Collectors.groupingBy(OrderProcedureFinishEntity::getOrderNumber));
        Set<Map.Entry<String, List<OrderProcedureFinishEntity>>> entrySet = map.entrySet();
        Map<String, Double> rateMap = new HashMap<>();
        //遍历所有生产订单
        for (Map.Entry<String, List<OrderProcedureFinishEntity>> entry : entrySet) {
            String productOrderNumber = entry.getKey();
            List<OrderProcedureFinishEntity> finishEntityList = entry.getValue();
            Map<Integer, Double> finishMap = finishEntityList.stream().collect(Collectors
                    .toMap(OrderProcedureFinishEntity::getCraftProcedureId, OrderProcedureFinishEntity::getFinishSum,
                            (v1, v2) -> v2));
            List<CraftProcedureEntity> craftProcedureEntities = craftProcedureService.listByIds(finishMap.keySet());
            //工艺工序根据工艺分组
            Map<Integer, List<CraftProcedureEntity>> craftProcedureMap = craftProcedureEntities.stream()
                    .collect(Collectors.groupingBy(CraftProcedureEntity::getCraftId));
            Set<Map.Entry<Integer, List<CraftProcedureEntity>>> entries = craftProcedureMap.entrySet();
            Double totalFirst = 0.0;
            Double totalLast = 0.0;
            //遍历每组工序
            for (Map.Entry<Integer, List<CraftProcedureEntity>> craftProcedure : entries) {
                Integer craftId = craftProcedure.getKey();
                //获取同组所有工序
                List<CraftProcedureEntity> procedureEntities = craftProcedureService.lambdaQuery()
                        .eq(CraftProcedureEntity::getCraftId, craftId).list();
                //对同组工序排序
                List<Integer> sortList = getSortProcedureList(procedureEntities);
                List<CraftProcedureEntity> entities = craftProcedure.getValue();
                if (CollectionUtils.isEmpty(sortList)) {
                    //对同组的工序以id大小为排序
                    entities.sort(Comparator.comparing(CraftProcedureEntity::getId));
                } else {
                    //以工序组为排序
                    entities.sort(Comparator.comparingInt(o -> sortList.indexOf(o.getId())));
                }
                //取第一个及最后一个
                CraftProcedureEntity firstCraftProcedure = entities.get(0);
                Double firstCount = finishMap.get(firstCraftProcedure.getId());
                CraftProcedureEntity lastCraftProcedure = entities.get(entities.size() - 1);
                Double lastCount = finishMap.get(lastCraftProcedure.getId());
                //不同工艺的数据累加统计
                totalFirst += firstCount;
                totalLast += lastCount;
            }
            //计算成品率：最后一个工序的完成数 / 第一个工序的完成数；
            double passRate = totalFirst == 0 ? 0 : MathUtil.divideDouble(totalLast, totalFirst, 4, RoundingMode.HALF_UP);
            rateMap.put(productOrderNumber, passRate);
        }
        return rateMap;
    }

    @Override
    public OrderProcedureFinishEntity getEntity(String productOrderNumber, Integer craftProcedureId) {
        OrderProcedureFinishEntity one = this.lambdaQuery()
                .eq(OrderProcedureFinishEntity::getOrderNumber, productOrderNumber)
                .eq(OrderProcedureFinishEntity::getCraftProcedureId, craftProcedureId)
                .last("limit 1")
                .one();
        return one;
    }

    /**
     * 对工序排序
     *
     * @param list
     * @return
     */
    private List<Integer> getSortProcedureList(List<CraftProcedureEntity> list) {
        Map<Integer, String> supMap =new HashMap<>();
        list.forEach(o->supMap.put(o.getId(), o.getSupProcedureId()));
        //查找最后一个工序
        CraftProcedureEntity theLastOne = null;
        for (CraftProcedureEntity craftProcedureEntity : list) {
            String isLastProcedure = craftProcedureEntity.getIsLastProcedure();
            if ("1".equals(isLastProcedure)) {
                theLastOne = craftProcedureEntity;
            }
        }
        //从最后一个开始放入集合
        List<Integer> sortList = new ArrayList<>();
        if (theLastOne != null) {
            sortList.add(theLastOne.getId());
            Integer supId = theLastOne.getId();
            while (supMap.containsKey(supId)) {
                String supProcedureId = supMap.get(supId);
                if (StringUtils.isNumeric(supProcedureId)) {
                    supId = Integer.valueOf(supProcedureId);
                    sortList.add(supId);
                } else {
                    //如果supProcedureId不是数字类型的，便会跳出循环。即:上级为空/上级分叉的都会跳出循环
                    supId = null;
                }
            }
        }
        //倒序
        Collections.reverse(sortList);
        return sortList;
    }
}
