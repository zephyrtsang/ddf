package com.yelink.dfs.service.impl.target.record;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.record.RecordDeviceOrderUnionEntity;
import com.yelink.dfs.mapper.target.record.RecordDeviceOrderUnionMapper;
import com.yelink.dfs.service.target.record.RecordDeviceOrderUnionService;
import com.yelink.dfscommon.utils.ExcelUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-05-22 11:47
 */
@Service
public class RecordDeviceOrderUnionServiceImpl extends ServiceImpl<RecordDeviceOrderUnionMapper, RecordDeviceOrderUnionEntity> implements RecordDeviceOrderUnionService {

    @Override
    public Page<RecordDeviceOrderUnionEntity> getList(Integer deviceId, String orders, Integer current, Integer size) {

        LambdaQueryWrapper<RecordDeviceOrderUnionEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceOrderUnionEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(orders)) {
            List<String> strings = Arrays.asList(orders.split(","));
            lambda.in(RecordDeviceOrderUnionEntity::getOrderNumber, strings);
        }
        Page<RecordDeviceOrderUnionEntity> page = new Page<>();
        if (current == null || size == null) {
            List<RecordDeviceOrderUnionEntity> list = this.list(lambda);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), lambda);
        }
        return page;

    }

    /**
     * 按批次查看曲线
     *
     * @param orders
     * @return
     */
    @Override
    public Map<String, RecordDeviceOrderUnionEntity> getOEELine(Integer deviceId, String orders) {
        List<RecordDeviceOrderUnionEntity> list = getListByOrder(deviceId, orders);
        Map<String, RecordDeviceOrderUnionEntity> linkedHashMap = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(list)) {
            return linkedHashMap;
        }
        linkedHashMap = list.stream().collect(Collectors.toMap(RecordDeviceOrderUnionEntity::getOrderNumber,
                o -> o, (o1, o2) -> o2, LinkedHashMap::new));
        return linkedHashMap;

    }

    private List<RecordDeviceOrderUnionEntity> getListByOrder(Integer deviceId, String orders) {
        LambdaQueryWrapper<RecordDeviceOrderUnionEntity> lambda = new LambdaQueryWrapper<>();
        lambda.eq(RecordDeviceOrderUnionEntity::getDeviceId, deviceId);
        if (StringUtils.isNotBlank(orders)) {
            List<String> strings = Arrays.asList(orders.split(","));
            lambda.in(RecordDeviceOrderUnionEntity::getOrderNumber, strings);
        }
        lambda.orderByAsc(RecordDeviceOrderUnionEntity::getCreateTime);
        return this.list(lambda);
    }

    /**
     * excel 导出
     *
     * @param deviceId
     * @param orders
     * @param response
     */
    @Override
    public void export(Integer deviceId, String orders, HttpServletResponse response) {
        List<RecordDeviceOrderUnionEntity> unionEntities = getListByOrder(deviceId, orders);
        String[] title = {"批号", "OEE", "时间开动率", "性能开动率", "合格品率", "理论生产速度", "开动时间", "负荷时间", "当天该批次生产总量", "当天该批次不良品数"};
        List<String> titles = Arrays.stream(title).collect(Collectors.toList());
        List<List<String>> strings = new ArrayList<>();
        strings.add(titles);
        for (RecordDeviceOrderUnionEntity entity : unionEntities) {
            ArrayList<String> list = new ArrayList<>();
            list.add(entity.getOrderNumber());
            list.add(entity.getOee() + "");
            list.add(entity.getTimeEfficiency() + "");
            list.add(entity.getPerformance() + "");
            list.add(entity.getYield() + "");
            list.add(entity.getTheoreticalSpeed() + "");
            list.add(entity.getRunTime() + "");
            list.add(entity.getLoadTime() + "");
            list.add(entity.getAmount() + "");
            list.add(entity.getUnqualified() + "");
            strings.add(list);
        }
        try {
            ExcelUtil.exportWithContent(strings, response);
        } catch (IOException e) {
            log.error("导出excel异常", e);
        }
    }
}
