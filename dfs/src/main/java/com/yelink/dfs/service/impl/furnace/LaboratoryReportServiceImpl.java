package com.yelink.dfs.service.impl.furnace;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.SocketMessageType;
import com.yelink.dfs.constant.furnace.LaboratoryStateEnum;
import com.yelink.dfs.entity.furnace.ConfigOffsetEntity;
import com.yelink.dfs.entity.furnace.LaboratoryReportEntity;
import com.yelink.dfs.entity.furnace.LaboratoryReportSpecimenEntity;
import com.yelink.dfs.entity.furnace.LaboratoryReportValueEntity;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportDto;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.furnace.LaboratoryReportMapper;
import com.yelink.dfs.mapper.furnace.LaboratoryReportSpecimenMapper;
import com.yelink.dfs.service.furnace.ConfigOffsetService;
import com.yelink.dfs.service.furnace.LaboratoryReportService;
import com.yelink.dfs.service.furnace.LaboratoryReportSpecimenService;
import com.yelink.dfs.service.furnace.LaboratoryReportValueService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-08-03 19:21
 */
@AllArgsConstructor
@Service
public class LaboratoryReportServiceImpl extends ServiceImpl<LaboratoryReportMapper, LaboratoryReportEntity> implements LaboratoryReportService {
    private LaboratoryReportValueService laboratoryReportValueService;
    private LaboratoryReportSpecimenMapper laboratoryReportSpecimenMapper;
    private LaboratoryReportSpecimenService laboratoryReportSpecimenService;
    private LaboratoryReportMapper laboratoryReportMapper;
    private ConfigOffsetService configOffsetService;
    private FacilitiesService facilitiesService;
    private SysUserService sysUserService;
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;

    /**
     * 获取炉次的最新一条化验结果
     *
     * @param laboratoryReportEntity
     * @return
     * @author huangxiaocheng
     */
    @Override
    public LaboratoryReportDto getNewestVal(LaboratoryReportEntity laboratoryReportEntity) {
        //拿到需要展示元素
        List<String> elementList = this.listElement();

        //根据他选中的化验样次找到所有化验值
        Map<String, Object> valueMap = this.getSpecimenValue(laboratoryReportEntity.getAffirmNumber(), true);
        Map<String, Object> resultMap = new LinkedHashMap<>();
        List<Map<String, Object>> valueList = new ArrayList<>();
        resultMap.put("样次", laboratoryReportEntity.getSequence());
        //计算碳当量
        Map<String, Double> hashMap = new HashMap<>();
        for (Map.Entry<String, Object> stringObjectEntry : valueMap.entrySet()) {
            hashMap.put(stringObjectEntry.getKey(), stringObjectEntry.getValue() != null ? Double.valueOf(stringObjectEntry.getValue().toString()) : null);
        }
        //碳当量Ceq
        Double ceq = this.calculateCeq(hashMap);
        resultMap.put(Constant.CEQ, ceq);
        //拿到需要展示的元素值
        elementList.forEach(elementName -> resultMap.put(elementName, valueMap.get(elementName)));
        valueList.add(resultMap);
        return LaboratoryReportDto.builder()
                .elementList(elementList)
                .valueList(valueList)
                .sequence(laboratoryReportEntity.getSequence())
                .submissionTime(laboratoryReportEntity.getCreateDate())
                .build();
    }

    /**
     * 获取状态可用的化验样次信息
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public List<Map<String, Object>> listSpecimen() {
        //拿到需要展示的样次
        LambdaQueryWrapper<LaboratoryReportSpecimenEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LaboratoryReportSpecimenEntity::getState, 0);
        List<LaboratoryReportSpecimenEntity> list = laboratoryReportSpecimenMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        //根据化验样次找到所有化验值
        return list.stream().map(o -> this.getSpecimenValue(o.getNumber(), false)).collect(Collectors.toList());
    }

    /**
     * 获取炉次的历史化验结果
     *
     * @return
     */
    @Override
    public List<Map<String, Object>> listSpecimenHistory(String furnaceCode) {
        //找到炉次的对应化验结果
        LambdaQueryWrapper<LaboratoryReportEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LaboratoryReportEntity::getFurnaceCode, furnaceCode)
                .orderByDesc(LaboratoryReportEntity::getSequence);
        List<LaboratoryReportEntity> laboratoryReportEntityList = this.list(wrapper);
        List<Map<String, Object>> resultMap = new ArrayList<>();
        if (CollectionUtils.isEmpty(laboratoryReportEntityList)) {
            return resultMap;
        }
        laboratoryReportEntityList.forEach(laboratoryReportEntity -> {
            Map<String, Object> valueMap = this.getSpecimenValue(laboratoryReportEntity.getAffirmNumber(), false);
            valueMap.put("sequence", laboratoryReportEntity.getSequence());
            resultMap.add(valueMap);
        });
        return resultMap;
    }


    /**
     * 选中某一次的化验样次,返回修正前与修正后的数据
     *
     * @param number
     * @return
     * @author huangxiaocheng
     */
    @Override
    public List<Map<String, Object>> selectOneSpecimen(String number, String username) {
        //找到化验编号对应的值
        LambdaQueryWrapper<LaboratoryReportValueEntity> laboratoryReportValueWrapper = new LambdaQueryWrapper<>();
        laboratoryReportValueWrapper.eq(LaboratoryReportValueEntity::getNumber, number);
        List<LaboratoryReportValueEntity> reportValueEntityList = laboratoryReportValueService.list(laboratoryReportValueWrapper);
        if (CollectionUtils.isEmpty(reportValueEntityList)) {
            return null;
        }
        //填写化验人(因为光谱仪的数据本身是没有化验人)
        LambdaUpdateWrapper<LaboratoryReportSpecimenEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(LaboratoryReportSpecimenEntity::getNumber, number);
        uw.set(LaboratoryReportSpecimenEntity::getLaboratoryName, username);
        laboratoryReportSpecimenService.update(uw);

        //找到对应的偏差值求出校正值
        for (LaboratoryReportValueEntity entity : reportValueEntityList) {
            //找到对应的偏差值
            Double offset = getOffsetValueByElement(entity.getElementName());
            entity.setReviseValue(entity.getValue() + offset);
        }
        laboratoryReportValueService.updateBatchById(reportValueEntityList);

        //根据化验样次找到所有化验值
        return this.getSpecimenValueList(number);
    }

    /**
     * 根据化验样次找到所有化验值
     *
     * @param number
     * @return
     */
    @Override
    public List<Map<String, Object>> getSpecimenValueList(String number) {
        //根据化验样次找到所有化验值
        List<Map<String, Object>> valueList = new ArrayList<>();
        Map<String, Object> valueMap = this.getSpecimenValue(number, false);
        valueMap.put("tip", "修正前");
        Map<String, Object> valueMapRevise = this.getSpecimenValue(number, true);
        valueMapRevise.put("tip", "修正后");
        valueList.add(valueMap);
        valueList.add(valueMapRevise);
        return valueList;
    }

    @Override
    public Integer getSequence(String furnaceCode, String fid) {
        if (StringUtils.isBlank(furnaceCode)) {
            throw new ResponseException(RespCodeEnum.FURNACE_CODE_NULL);
        }
        LambdaQueryWrapper<LaboratoryReportEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LaboratoryReportEntity::getFurnaceCode, furnaceCode);
        wrapper.eq(LaboratoryReportEntity::getFid, fid);
        long count = this.count(wrapper);
        return (int) count + 1;
    }


    /**
     * 根据元素名称获取偏差值
     *
     * @param elementName
     * @return
     */
    private Double getOffsetValueByElement(String elementName) {
        LambdaQueryWrapper<ConfigOffsetEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConfigOffsetEntity::getElementName, elementName);
        ConfigOffsetEntity entity = configOffsetService.getOne(wrapper);
        if (entity == null || entity.getValue() == null) {
            return 0.0;
        } else {
            return entity.getValue();
        }
    }

    /**
     * 根据样次编号拿到各个元素修正值
     *
     * @param number
     * @param isRevise true-修正值，false-原始值
     * @return
     * @author huangxiaocheng
     */
    private Map<String, Object> getSpecimenValue(String number, Boolean isRevise) {
        LambdaQueryWrapper<LaboratoryReportValueEntity> laboratoryReportValueWrapper = new LambdaQueryWrapper<>();
        laboratoryReportValueWrapper.eq(LaboratoryReportValueEntity::getNumber, number);
        List<LaboratoryReportValueEntity> reportValueEntityList = laboratoryReportValueService.list(laboratoryReportValueWrapper);
        Map<String, Object> resultMap = new HashMap<>(10);
        resultMap.put("number", number);
        if (CollectionUtils.isEmpty(reportValueEntityList)) {
            return resultMap;
        }
        Map<String, Double> map = isRevise
                ? reportValueEntityList.stream().collect(HashMap::new, (m, item) -> m.put(item.getElementName(), item.getReviseValue()), HashMap::putAll)
                : reportValueEntityList.stream().collect(HashMap::new, (m, item) -> m.put(item.getElementName(), item.getValue()), HashMap::putAll);
        //计算碳当量Ceq
        Double ceq = calculateCeq(map);
        resultMap.putAll(map);
        resultMap.put(Constant.CEQ, ceq);
        return resultMap;
    }

    /**
     * 计算碳当量Ceq Ceq(碳当量)=C+Mn/6+(Cr+V+Mo)/5+(Cu+Ni)/15;
     *
     * @param elementMap
     */
    @Override
    public Double calculateCeq(Map<String, Double> elementMap) {
        if (CollectionUtils.isEmpty(elementMap)) {
            return null;
        }
        Collection<Double> values = elementMap.values();
        values.removeIf(Objects::isNull);
        if (CollectionUtils.isEmpty(values)) {
            return null;
        }
        double ceq = 0.0;
        Double elementC = elementMap.get("C");
        Double elementMn = elementMap.get("Mn");
        Double elementCr = elementMap.get("Cr");
        Double elementV = elementMap.get("V");
        Double elementMo = elementMap.get("Mo");
        Double elementCu = elementMap.get("Cu");
        Double elementNi = elementMap.get("Ni");
        ceq = elementC == null ? ceq : ceq + elementC;
        ceq = elementMn == null ? ceq : ceq + elementMn / 6;
        ceq = elementCr == null ? ceq : ceq + elementCr / 5;
        ceq = elementV == null ? ceq : ceq + elementV / 5;
        ceq = elementMo == null ? ceq : ceq + elementMo / 5;
        ceq = elementCu == null ? ceq : ceq + elementCu / 15;
        ceq = elementNi == null ? ceq : ceq + elementNi / 15;
        return MathUtil.round(ceq, 4);
    }

    /**
     * 获取需要展示的元素列表
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public List<String> listElement() {
        LambdaQueryWrapper<ConfigOffsetEntity> configOffsetWrapper = new LambdaQueryWrapper<>();
        configOffsetWrapper.orderByAsc(ConfigOffsetEntity::getSequence);
        List<ConfigOffsetEntity> configOffsetEntityList = configOffsetService.list(configOffsetWrapper);
        List<String> list = configOffsetEntityList.stream().map(ConfigOffsetEntity::getElementName).collect(Collectors.toList());
        list.add(0, Constant.CEQ);
        return list;
    }

    /**
     * 废弃化验结果
     *
     * @param number
     * @return
     */
    @Override
    public void abandonSpecimen(String number, String username) {
        LambdaUpdateWrapper<LaboratoryReportSpecimenEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(LaboratoryReportSpecimenEntity::getNumber, number);
        uw.set(LaboratoryReportSpecimenEntity::getState, LaboratoryStateEnum.AFFIRM.getCode())
                .set(LaboratoryReportSpecimenEntity::getLaboratoryName, username);
        laboratoryReportSpecimenService.update(uw);
    }

    /**
     * 手动添加化验记录，返回化验记录id
     *
     * @param sensorValue
     * @param isAfter     是否是修改后的值
     * @return
     */
    @Override
    @Transactional(readOnly = false, propagation = Propagation.REQUIRES_NEW)
    public String addSpecimen(JSONObject sensorValue, Boolean isAfter, Integer isUser, String userName) {
        //拿到编号
        String date = DateUtil.format(new Date(), DateUtil.DATE_FORMAT_SHORT);
        LambdaQueryWrapper<LaboratoryReportSpecimenEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(LaboratoryReportSpecimenEntity::getNumber, date);
        long count = laboratoryReportSpecimenService.count(wrapper) + 1;
        String number = date + String.format("%03d", count);
        //插入一条化验样次
        LaboratoryReportSpecimenEntity laboratoryReportSpecimenEntity = LaboratoryReportSpecimenEntity.builder()
                .number(number)
                .state(isUser)
                .time(new Date())
                .laboratoryName(userName)
                .build();
        laboratoryReportSpecimenService.save(laboratoryReportSpecimenEntity);

        //添加记录值
        if (isAfter) {
            this.addSpecimenValueAfter(sensorValue, number);
        } else {
            this.addSpecimenValue(sensorValue, number);
        }
        log.debug("处理化验数据成功");
        //根据化验样次找到所有化验值
        return number;
    }

    /**
     * 添加记录值
     *
     * @param sensorValue 元素值
     * @param number      编号
     */
    private void addSpecimenValue(JSONObject sensorValue, String number) {
        //插入化验值
        for (Map.Entry<String, Object> entry : sensorValue.entrySet()) {
            LaboratoryReportValueEntity laboratoryReportValueEntity = LaboratoryReportValueEntity.builder()
                    .number(number)
                    .elementName(entry.getKey())
                    .value(Double.valueOf(entry.getValue().toString()))
                    .build();
            laboratoryReportValueService.save(laboratoryReportValueEntity);
        }
    }

    /**
     * 添加修改后记录值
     *
     * @param sensorValue 元素值
     * @param number      编号
     */
    private void addSpecimenValueAfter(JSONObject sensorValue, String number) {
        //插入化验值
        for (Map.Entry<String, Object> entry : sensorValue.entrySet()) {
            //算出修改值对应的修改前的值
            //找到对应的偏差值
            Double afterValue = Double.valueOf(entry.getValue() == null ? "0.0" : entry.getValue().toString());
            LaboratoryReportValueEntity laboratoryReportValueEntity = LaboratoryReportValueEntity.builder()
                    .number(number)
                    .elementName(entry.getKey())
                    .reviseValue(afterValue)
                    .build();
            laboratoryReportValueService.save(laboratoryReportValueEntity);
        }
    }


    /**
     * 修改元素校验值
     *
     * @param number
     * @param elementName
     * @param reviseValue
     * @return
     */
    @Override
    public List<Map<String, Object>> editSpecimenValue(String number, String elementName, String reviseValue) {
        //修改元素校验值
        LambdaUpdateWrapper<LaboratoryReportValueEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(LaboratoryReportValueEntity::getNumber, number);
        uw.eq(LaboratoryReportValueEntity::getElementName, elementName);
        uw.set(LaboratoryReportValueEntity::getReviseValue, reviseValue);
        laboratoryReportValueService.update(uw);
        //根据化验样次找到所有化验值
        return this.getSpecimenValueList(number);
    }

    /**
     * 按时间导出excel
     *
     * @param startTime
     * @param endTime
     */
    @Override
    public void exportExcel(Integer reportFid, String startTime, String endTime, HttpServletResponse response) throws IOException {
        List<List<String>> elementList = new ArrayList<>();
        //excel表头
        List<String> title = this.listExcelTitle();

        elementList.add(title);
        LambdaQueryWrapper<LaboratoryReportEntity> wrapper = new LambdaQueryWrapper<>();
        if (reportFid != null) {
            wrapper.eq(LaboratoryReportEntity::getReportFid, reportFid);
        }
        if (StringUtils.isNoneBlank(startTime, endTime)) {
            String min = LocalTime.MIN.format(DateTimeFormatter.ofPattern(DateUtil.HOUR_FORMAT));
            String max = LocalTime.MAX.format(DateTimeFormatter.ofPattern(DateUtil.HOUR_FORMAT));
            startTime = startTime + Constant.BLANK + min;
            endTime = endTime + Constant.BLANK + max;
            wrapper.between(LaboratoryReportEntity::getCreateDate, startTime, endTime);
        }
        List<LaboratoryReportEntity> list = laboratoryReportMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            ExcelUtil.exportWithContent(elementList, response);
        }
        list.forEach(laboratoryReportEntity -> {
            //样品工位,炉次号，样次
            String fname = null, furnaceCode = null, seq = null;
            List<String> listValueBefore = new ArrayList<>();
            List<String> listValueAfter = new ArrayList<>();
            //找到对应的化验结果
            LambdaQueryWrapper<LaboratoryReportSpecimenEntity> laboratoryReportWrapper = new LambdaQueryWrapper<>();
            laboratoryReportWrapper.eq(LaboratoryReportSpecimenEntity::getNumber, laboratoryReportEntity.getAffirmNumber());
            LaboratoryReportSpecimenEntity laboratoryReportSpecimenEntity = laboratoryReportSpecimenMapper.selectOne(laboratoryReportWrapper);
            if (laboratoryReportSpecimenEntity == null) {
                return;
            }

            fname = facilitiesService.getNameById(laboratoryReportEntity.getFid());
            furnaceCode = laboratoryReportEntity.getFurnaceCode();
            seq = laboratoryReportEntity.getSequence().toString();
            //创建时间
            listValueBefore.add(DateUtil.format(laboratoryReportEntity.getCreateDate(), DateUtil.DATETIME_FORMAT));
            listValueAfter.add(DateUtil.format(laboratoryReportEntity.getCreateDate(), DateUtil.DATETIME_FORMAT));
            //化验员
            String nickname = sysUserService.getNicknameByUsername(laboratoryReportSpecimenEntity.getLaboratoryName());
            listValueBefore.add(nickname);
            listValueAfter.add(nickname);
            //工位名称
            listValueBefore.add(fname);
            listValueAfter.add(fname);
            //炉次号
            listValueBefore.add(furnaceCode);
            listValueAfter.add(furnaceCode);
            //样次
            listValueBefore.add(seq);
            listValueAfter.add(seq);
            //化验编号
            listValueBefore.add(laboratoryReportSpecimenEntity.getNumber());
            listValueAfter.add(laboratoryReportSpecimenEntity.getNumber());
            //修改前后
            listValueBefore.add("修改前");
            listValueAfter.add("修改后");


            //拿到化验元素原始值列表
            Map<String, Object> map = this.getSpecimenValue(laboratoryReportSpecimenEntity.getNumber(), false);
            //拿到化验元素修改值列表
            Map<String, Object> mapAmendment = this.getSpecimenValue(laboratoryReportSpecimenEntity.getNumber(), true);

            List<String> elementNameList = this.listElement();
            //添加元素值
            for (String element : elementNameList) {
                listValueBefore.add(map.get(element) == null ? "" : map.get(element).toString());
                listValueAfter.add(mapAmendment.get(element) == null ? "" : mapAmendment.get(element).toString());
            }
            elementList.add(listValueBefore);
            elementList.add(listValueAfter);
        });
        ExcelUtil.exportWithContent(elementList, response);
    }


    /**
     * 获取需要导出报表的第一行
     *
     * @return
     * @author huangxiaocheng
     */
    private List<String> listExcelTitle() {
        LambdaQueryWrapper<ConfigOffsetEntity> configOffsetWrapper = new LambdaQueryWrapper<>();
        configOffsetWrapper.orderByAsc(ConfigOffsetEntity::getSequence);
        List<ConfigOffsetEntity> configOffsetEntityList = configOffsetService.list(configOffsetWrapper);
        List<String> resultList = new ArrayList<>();
        resultList.add("光谱室创建时间");
        resultList.add("化验员");
        resultList.add("样品工位");
        resultList.add("炉次号");
        resultList.add("样次");
        resultList.add("化验编号");
        resultList.add("修改前后");
        resultList.add("Ceq%");
        configOffsetEntityList.stream().map(configOffsetEntity -> configOffsetEntity.getElementName() + "%").forEachOrdered(resultList::add);
        return resultList;
    }


    /**
     * @param furnaceCode
     * @param fid
     * @return
     */
    @Override
    public LaboratoryReportDto getNewestSpecimen(String furnaceCode, Integer fid) {
        if (StringUtils.isBlank(furnaceCode) || fid == null) {
            return null;
        }
        //找到炉次对应的最新一次化验
        LambdaQueryWrapper<LaboratoryReportEntity> laboratoryReportWrapper = new LambdaQueryWrapper<>();
        laboratoryReportWrapper.eq(LaboratoryReportEntity::getFurnaceCode, furnaceCode);
        laboratoryReportWrapper.eq(LaboratoryReportEntity::getFid, fid);
        laboratoryReportWrapper.orderByDesc(LaboratoryReportEntity::getSequence)
                .orderByDesc(LaboratoryReportEntity::getId);
        laboratoryReportWrapper.last("limit 1");
        LaboratoryReportEntity laboratoryReportEntity = this.getOne(laboratoryReportWrapper);
        if (laboratoryReportEntity == null) {
            return null;
        }
        //整理出化验数据
        return this.getNewestVal(laboratoryReportEntity);
    }


    @Override
    public void submitMessage(LaboratoryReportDto laboratoryReportDto, Integer fid, String furnaceCode) {
        kafkaWebSocketPublisher.sendMessage(TopicEnum.LABORATORY_SPECIMEN_TOPIC.getTopic().replace("+", fid + furnaceCode),
                MessageContent.builder()
                        .time(new Date())
                        .messageType(SocketMessageType.SPECIMEN.getType())
                        .message(JSON.toJSONString(laboratoryReportDto))
                        .build());
    }

    @Override
    public LaboratoryReportEntity getNewestReport(String furnaceCode, Integer fid) {
        if (StringUtils.isBlank(furnaceCode) || fid == null) {
            return null;
        }
        //找到炉次对应的最新一次化验
        LambdaQueryWrapper<LaboratoryReportEntity> laboratoryReportWrapper = new LambdaQueryWrapper<>();
        laboratoryReportWrapper.eq(LaboratoryReportEntity::getFurnaceCode, furnaceCode);
        laboratoryReportWrapper.eq(LaboratoryReportEntity::getFid, fid);
        laboratoryReportWrapper.orderByDesc(LaboratoryReportEntity::getSequence)
                .orderByDesc(LaboratoryReportEntity::getId);
        laboratoryReportWrapper.last("limit 1");
        return this.getOne(laboratoryReportWrapper);
    }

    /**
     * 修改——修改后的值
     *
     * @param number
     * @param map
     */
    @Override
    public void updateSpecimenValues(String number, Map<String, Double> map) {
        if (CollectionUtils.isEmpty(map)) {
            return;
        }
        LambdaQueryWrapper<LaboratoryReportValueEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LaboratoryReportValueEntity::getNumber, number)
                .in(LaboratoryReportValueEntity::getElementName, map.keySet());
        List<LaboratoryReportValueEntity> list = laboratoryReportValueService.list(wrapper);
        for (LaboratoryReportValueEntity entity : list) {
            LambdaUpdateWrapper<LaboratoryReportValueEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(LaboratoryReportValueEntity::getId, entity.getId())
                    .set(LaboratoryReportValueEntity::getReviseValue, map.get(entity.getElementName()));
            laboratoryReportValueService.update(updateWrapper);
        }
    }

    /**
     * @param reportFid
     * @param current
     * @param size
     * @return
     */
    @Override
    public Page<LaboratoryReportEntity> reportHistoryListByReportFid(Integer reportFid, Integer current, Integer size) {
        if (reportFid == null) {
            return new Page<>();
        }
        //找到炉次的对应化验结果
        LambdaQueryWrapper<LaboratoryReportEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LaboratoryReportEntity::getReportFid, reportFid)
                .orderByDesc(LaboratoryReportEntity::getCreateDate)
                .orderByDesc(LaboratoryReportEntity::getId);
        Page<LaboratoryReportEntity> page = new Page<>();
        if (current == null || size == null) {
            List<LaboratoryReportEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = page(new Page<>(current, size), wrapper);
        }
        List<LaboratoryReportEntity> newList = getNewList(page.getRecords());
        page.setRecords(newList);
        return page;
    }

    private List<LaboratoryReportEntity> getNewList(List<LaboratoryReportEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        //用户名
        String[] userNames = list.stream().map(LaboratoryReportEntity::getCreateBy).filter(StringUtils::isNotBlank).distinct().toArray(String[]::new);
        List<SysUserEntity> userEntities = sysUserService.selectByUsernames(userNames);
        Map<String, String> userMap = userEntities.stream().collect(Collectors.toMap(o -> o.getUsername().toLowerCase(), SysUserEntity::getNickname));
        //工位名
        List<Integer> fids = Stream.concat(list.stream().map(LaboratoryReportEntity::getFid), list.stream()
                .map(LaboratoryReportEntity::getReportFid)).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<FacilitiesEntity> facilitiesEntities = CollectionUtils.isEmpty(fids) ? new ArrayList<>() : facilitiesService.listByIds(fids);
        Map<Integer, String> facMap = facilitiesEntities.stream().collect(Collectors.toMap(FacilitiesEntity::getFid, FacilitiesEntity::getFname));
        //获取元素明细
        List<LaboratoryReportEntity> entities = new ArrayList<>();
        list.forEach(entity -> {
            entity.setCreateByName(userMap.get(entity.getCreateBy()));
            entity.setFacName(facMap.get(entity.getFid()));
            entity.setReportFacName(facMap.get(entity.getReportFid()));
            entities.add(entity);
            LaboratoryReportEntity entity1 = JSONObject.parseObject(JSONObject.toJSONString(entity), LaboratoryReportEntity.class);
            LambdaQueryWrapper<LaboratoryReportValueEntity> laboratoryReportValueWrapper = new LambdaQueryWrapper<>();
            laboratoryReportValueWrapper.eq(LaboratoryReportValueEntity::getNumber, entity.getAffirmNumber());
            List<LaboratoryReportValueEntity> reportValueEntityList = laboratoryReportValueService.list(laboratoryReportValueWrapper);
            if (!CollectionUtils.isEmpty(reportValueEntityList)) {
                Map<String, Double> map = reportValueEntityList.stream().collect(HashMap::new, (m, item) -> m.put(item.getElementName(), item.getValue()), HashMap::putAll);
                map.put(Constant.CEQ, calculateCeq(map));
                HashMap<String, Double> reviseMap = reportValueEntityList.stream().collect(HashMap::new, (m, item) -> m.put(item.getElementName(), item.getReviseValue()), HashMap::putAll);
                reviseMap.put(Constant.CEQ, calculateCeq(reviseMap));
                entity.setValueType("修正前");
                entity.setValues(map);
                entity1.setValueType("修正后");
                entity1.setValues(reviseMap);
                entities.add(entity1);
            }
        });
        return entities;
    }
}
