package com.yelink.dfs.service.impl.model;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.beust.jcommander.internal.Maps;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.dto.ExcelGridDTO;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.entity.target.dto.TargetDiagramDTO;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.manufacture.ProductionLineMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.datax.DataxProductOrderMaterialService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.FacCalEuiService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.ValidateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:14
 */
@Slf4j
@Service
public class GridServiceImpl extends ServiceImpl<GridMapper, GridEntity> implements GridService {
    @Autowired
    private ProductionLineMapper productionLineMapper;
    @Lazy
    @Autowired
    private ProductionLineService productionLineService;
    @Lazy
    @Autowired
    private FacilitiesService facilitiesService;
    @Autowired
    private GridMapper gridMapper;
    @Autowired
    private AreaService areaService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private IndicatorService indicatorService;
    @Resource
    @Lazy
    private DeviceService deviceService;
    @Autowired
    private TargetModelService targetModelService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private UserAuthenService userAuthenService;

    @Autowired
    private DataxProductOrderMaterialService productOrderMaterialService;
    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public Page<GridEntity> list(Integer aid, String gcode, String gname, Integer currentPage, Integer
            pageSize, List<String> gcodes, List<String> gnames) {
        QueryWrapper<GridEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<GridEntity> lambda = queryWrapper.lambda();
        lambda.eq(!Objects.isNull(aid), GridEntity::getAid, aid)
                .like(StringUtils.isNotBlank(gcode), GridEntity::getGcode, gcode)
                .in(!CollectionUtils.isEmpty(gcodes), GridEntity::getGcode, gcodes)
                .like(StringUtils.isNotBlank(gname), GridEntity::getGname, gname)
                .in(!CollectionUtils.isEmpty(gnames), GridEntity::getGname, gnames)
                // 默认按名称排序
                .last("ORDER BY CONVERT(" + ColumnUtil.getField(GridEntity::getGname) + " USING gbk) ");

        Page<GridEntity> page;
        if (currentPage == null || pageSize == null) {
            //查询全部车间
            List<GridEntity> list = gridMapper.selectList(queryWrapper);
            page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
        } else {
            page = gridMapper.selectPage(new Page<>(currentPage, pageSize), queryWrapper);
        }
        //查询出负责人信息
        List<GridEntity> records = page.getRecords();
        List<String> usernameList = new ArrayList<>();
        records.forEach(entity -> usernameList.add(entity.getMagName()));
        setUserInfo(usernameList, records);
        return page;
    }

    private void setUserInfo(List<String> usernameList, List<GridEntity> records) {
        if (!CollectionUtils.isEmpty(usernameList)) {
            return;
        }
        String[] usernames = usernameList.toArray(new String[0]);
        List<SysUserEntity> sysUserEntities = sysUserService.selectByUsernames(usernames);
        Map<String, SysUserEntity> userCollect = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
        for (GridEntity entity : records) {
            String name = entity.getMagName();
            if (userCollect.containsKey(name)) {
                SysUserEntity userEntity = userCollect.get(name);
                entity.setMagName(userEntity.getUsername());
                entity.setMagPhone(userEntity.getMobile());
                entity.setMagNickname(userEntity.getNickname());
            }
        }
    }

    @Override
    public Page<GridEntity> gridByAid(Integer aid, Integer currentPage, Integer pageSize) {
        QueryWrapper<GridEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<GridEntity> labda = queryWrapper.lambda();
        WrapperUtil.eq(labda, GridEntity::getAid, aid);
        Page<GridEntity> page = new Page<>();
        if (currentPage == null || pageSize == null) {
            List<GridEntity> list = this.list(queryWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(currentPage, pageSize), queryWrapper);
        }
        return page;
    }

    @Override
    public GridEntity getDetailById(Integer id) {
        GridEntity gridEntity = gridMapper.selectById(id);
        AreaEntity areaEntity = areaService.getById(gridEntity.getAid());
        gridEntity.setAname(areaEntity.getAname());
        //查询负责人信息
        SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, gridEntity.getMagName()).one();
        if (sysUserEntity != null) {
            gridEntity.setMagName(sysUserEntity.getUsername());
            gridEntity.setMagNickname(sysUserEntity.getNickname());
            gridEntity.setMagPhone(sysUserEntity.getMobile());
        }
        //拿到关联制造单元
        LambdaQueryWrapper<ProductionLineEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ProductionLineEntity::getGid, id);
        List<ProductionLineEntity> productionLineEntityList = productionLineMapper.selectList(lambdaQueryWrapper);
        gridEntity.setProductionLines(productionLineEntityList);
        return gridEntity;
    }

    /**
     * 【3.12】 删除则切断关联， 强关联的要级联删除
     * 1. 制造单元 dfs_production_line.gid
     * 2. 设备  dfs_device.gid
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GridEntity deleteGrid(Integer id, String username) {
        GridEntity grid = getById(id);
        if (!removeById(id)) {
            throw new ResponseException(RespCodeEnum.OPERATION_FAILED);
        }
        boolean productOrderRelated = productOrderMaterialService.existByGridCode(grid.getGcode());
        if (productOrderRelated) {
            throw new ResponseException("该车间已被生产订单关联，无法删除");
        }
        // 解绑制造单元关联
        productionLineService.lambdaUpdate().eq(ProductionLineEntity::getGid, id)
                .set(ProductionLineEntity::getGid, null)
                .set(ProductionLineEntity::getAid, null)
                .update();
        // 解绑设备关联
        deviceService.lambdaUpdate().eq(DeviceEntity::getGid, id)
                .set(DeviceEntity::getGid, null)
                .set(DeviceEntity::getAid, null)
                .update();
        // 解绑工位关联(冗余的)
        facilitiesService.lambdaUpdate().eq(FacilitiesEntity::getGid, id)
                .set(FacilitiesEntity::getGid, null)
                .set(FacilitiesEntity::getAid, null)
                .update();
        // 推送消息
        messagePushToKafkaService.pushNewMessage(grid, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.GRID_DELETE_MESSAGE);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        return grid;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(GridEntity gridEntity) {
        boolean existName = this.lambdaQuery().eq(GridEntity::getGname, gridEntity.getGname()).exists();
        if (existName) {
            throw new ResponseException(RespCodeEnum.GRID_NAME_REPEAT);
        }
        if (StringUtils.isBlank(gridEntity.getGcode())) {
            gridEntity.setGcode(RandomUtil.randomString(10));
        }
        boolean existCode = this.lambdaQuery().eq(GridEntity::getGcode, gridEntity.getGcode()).exists();
        if (existCode) {
            throw new ResponseException(RespCodeEnum.GRID_CODE_REPEAT);
        }
        setTime(gridEntity);
        if (!save(gridEntity)) {
            throw new ResponseException(RespCodeEnum.OPERATION_FAILED);
        }
        //推送消息
        messagePushToKafkaService.pushNewMessage(gridEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.GRID_ADD_MESSAGE);
        //刷新车间和制造单元的关联关系
        refreshLineRelevance(gridEntity);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
    }

    /**
     * 修改车间信息
     *
     * @param gridEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(GridEntity gridEntity) {
        this.updateById(gridEntity);
        // 推送消息
        messagePushToKafkaService.pushNewMessage(gridEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.GRID_UPDATE_MESSAGE);
        FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
        facCalEuiService.refreshByGid(gridEntity.getGid());
        //刷新车间和制造单元的关联关系
        refreshLineRelevance(gridEntity);
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
    }

    /**
     * 刷新车间和制造单元的关联关系
     *
     * @param gridEntity
     */
    public void refreshLineRelevance(GridEntity gridEntity) {
        //新增关联制造单元
        if (!CollectionUtils.isEmpty(gridEntity.getAddLineIds())) {
            for (Integer lineId : gridEntity.getAddLineIds()) {
                ProductionLineEntity productionLineEntity = productionLineMapper.selectById(lineId);
                if (productionLineEntity == null) {
                    throw new ResponseException(RespCodeEnum.PRODUCTION_LINE_IS_NOT_EXIT.fmtDes(lineId));
                }
                if (productionLineEntity.getGid() != null && !productionLineEntity.getGid().equals(gridEntity.getGid())) {
                    throw new ResponseException(RespCodeEnum.LINE_GRID_IS_EXIT.fmtDes(productionLineEntity.getProductionLineCode(), productionLineEntity.getGid()));
                }
                productionLineEntity.setGid(gridEntity.getGid());
                productionLineMapper.updateById(productionLineEntity);
                // 推送消息
                messagePushToKafkaService.pushNewMessage(productionLineEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PRODUCTION_LINE_UPDATE_MESSAGE);
            }
        }
        //解绑关联制造单元
        if (!CollectionUtils.isEmpty(gridEntity.getDeleteLineIds())) {
            for (Integer lineId : gridEntity.getDeleteLineIds()) {
                ProductionLineEntity productionLineEntity = productionLineMapper.selectById(lineId);
                if (productionLineEntity == null) {
                    throw new ResponseException(RespCodeEnum.PRODUCTION_LINE_IS_NOT_EXIT.fmtDes(lineId));
                }
                LambdaUpdateWrapper<ProductionLineEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                lambdaUpdateWrapper.eq(ProductionLineEntity::getProductionLineId, lineId).set(ProductionLineEntity::getGid, null);
                productionLineMapper.update(null, lambdaUpdateWrapper);
                // 推送消息
                messagePushToKafkaService.pushNewMessage(productionLineEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.PRODUCTION_LINE_UPDATE_MESSAGE);
            }
        }
    }

    @Override
    public List<TargetDiagramDTO> getTargetDiagram(Integer gridId, Integer modelId) {
        List<TargetDiagramDTO> dtos = new ArrayList<>();
        LambdaQueryWrapper<DeviceEntity> deviceWrapper = new LambdaQueryWrapper<>();
        deviceWrapper.eq(DeviceEntity::getGid, gridId);
        List<DeviceEntity> deviceEntities = deviceService.list(deviceWrapper);
        for (DeviceEntity deviceEntity : deviceEntities) {
            Page<TargetModelEntity> targetModelServiceList = targetModelService.getList(deviceEntity.getModelId(), deviceEntity.getDeviceId(), null, null);
            for (TargetModelEntity targetModelEntity : targetModelServiceList.getRecords()) {
                //实时数据
                String tableName = indicatorService.getTableName(deviceService.getDeviceByRedis(deviceEntity.getDeviceId()).getDeviceCode());
                List<IndicatorEntityDTO> records = indicatorService.getTenRecords(targetModelEntity.getTargetName(), tableName);
                List<IndicatorEntityDTO> list = records.stream().sorted(Comparator.comparing(IndicatorEntityDTO::getTime)).collect(Collectors.toList());
                //获取指标参考值、平均值、指标相对应的记录
                TargetDiagramDTO targetDiagramDTO = deviceService.getTargetThreshold(list, targetModelEntity.getTargetName(), deviceEntity.getDeviceId());
                dtos.add(targetDiagramDTO);
            }
        }
        return dtos;
    }

    @Override
    public GridEntity getDetailByCode(String gridCode) {
        QueryWrapper<GridEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(GridEntity::getGcode, gridCode);
        return this.getOne(wrapper);

    }

    @Override
    public List<InstanceDTO> getLineAndGridInstanceList() {
        List<InstanceDTO> dtos = new ArrayList<>();
        // 获取产线实例
        List<ProductionLineEntity> lineEntities = productionLineMapper.selectList(null);
        for (ProductionLineEntity lineEntity : lineEntities) {
            InstanceDTO dto = InstanceDTO.builder()
                    .instanceId(lineEntity.getProductionLineId())
                    .instanceName(lineEntity.getName())
                    .instanceCode(lineEntity.getProductionLineCode())
                    .modelType(ModelEnum.LINE.getType())
                    .build();
            dtos.add(dto);
        }
        // 获取车间实例
        List<GridEntity> gridEntities = this.list();
        for (GridEntity gridEntity : gridEntities) {
            InstanceDTO dto = InstanceDTO.builder()
                    .instanceId(gridEntity.getGid())
                    .instanceName(gridEntity.getGname())
                    .instanceCode(gridEntity.getGcode())
                    .modelType(ModelEnum.GRID.getType())
                    .build();
            dtos.add(dto);
        }
        return dtos;
    }


    @Override
    public List<GridEntity> getAlllistByAid(Integer aid) {
        QueryWrapper<GridEntity> queryWrapper = new QueryWrapper<>();
        LambdaQueryWrapper<GridEntity> labda = queryWrapper.lambda();
        WrapperUtil.eq(labda, GridEntity::getAid, aid);
        return gridMapper.selectList(queryWrapper);
    }

    private void setTime(GridEntity entity) {
        Date date = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT);
        entity.setCreateTime(date);
        entity.setUpdateTime(date);
    }

    /**
     * 查询所有车间及其产线
     *
     * @return
     */
    @Override
    public List<GridEntity> getGridWithLines() {
        List<GridEntity> gridEntities = this.list();
        for (GridEntity gridEntity : gridEntities) {
            Integer gid = gridEntity.getGid();
            LambdaQueryWrapper<ProductionLineEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ProductionLineEntity::getGid, gid);
            List<ProductionLineEntity> lineEntities = productionLineMapper.selectList(wrapper);
            gridEntity.setProductionLines(lineEntities);
        }
        return gridEntities;
    }

    @Override
    public Map<Integer, String> getIdNameMap(Collection<Integer> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Maps.newHashMap();
        }
        List<GridEntity> grids = listByIds(ids);
        // 允许value为空的
        return grids.stream().collect(
                HashMap::new,
                (m, e) -> m.put(e.getGid(), e.getGname()),
                HashMap::putAll
        );
    }

    @Override
    public Map<Integer, GridEntity> getIdMap(Collection<Integer> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Maps.newHashMap();
        }
        List<GridEntity> grids = listByIds(ids);
        return grids.stream().collect(Collectors.toMap(GridEntity::getGid, Function.identity()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExcelLogVO importData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<ExcelGridDTO> excels = EasyExcelUtil.read(file.getInputStream(), ExcelGridDTO.class, 0, 1);
            List<ExcelGridDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelGridDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            for (int i = 0; i < excels.size(); i++) {
                ExcelGridDTO dto = excels.get(i);
                try {
                    GridEntity grid = parseDto(dto);
                    add(grid);
                    vo.addSuccess();
                    dto.setImportResult("数据校验通过");
                } catch (Exception e) {
                    dto.setImportResult(e.getMessage());
                    vo.appendErr("第" + (i + 1) + "个记录异常, msg:" + e.getMessage() + ";\n");
                    vo.addFail();
                }
            }
            return vo;
        } catch (IOException e) {
            throw new ResponseException(String.format("excel导入数据错误: %s", e.getMessage()));
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private GridEntity parseDto(ExcelGridDTO dto) {
        GridEntity one = JacksonUtil.convertObject(dto, GridEntity.class);
        // 用户名
        if (StringUtils.isNotEmpty(dto.getMagNickname())) {
            SysUserEntity user = sysUserService.getOneByNickname(dto.getMagNickname());
            if (user == null) {
                throw new ResponseException("用户名:" + dto.getMagNickname() + "未找到");
            }
            one.setMagName(user.getUsername());
            one.setMagPhone(user.getMobile());
        } else {
            throw new ResponseException("负责人姓名不能为空");
        }
        // 厂区
        AreaEntity area = areaService.getByName(dto.getAname());
        if (area == null) {
            throw new ResponseException("厂区:" + dto.getAname() + "未找到");
        }
        one.setAid(area.getAid());
        // cid
        MyAuthenticationUserDetail userInfo = userAuthenService.getUserInfo();
        if (userInfo != null) {
            one.setCid(userInfo.getCompId());
        }
        // 校验
        ValidateUtil.valid(one, null);
        return one;
    }

    @Override
    public Map<String, GridEntity> getWorkOrderNumberGridMap(Collection<WorkOrderEntity> workOrders) {
        // 找相关的出车间名称
        List<Integer> lineIds = workOrders.stream().map(WorkOrderEntity::getLineId).distinct().collect(Collectors.toList());
        Map<Integer, GridEntity> lineIdGridMap = getLindIdGridMap(lineIds);
        //
        return workOrders.stream().filter(e -> lineIdGridMap.get(e.getLineId()) != null)
                .collect(Collectors.toMap(WorkOrderEntity::getWorkOrderNumber, e -> lineIdGridMap.get(e.getLineId())));
    }
    @Override
    public Map<Integer, GridEntity> getLindIdGridMap(Collection<Integer> lineIds) {
        // 找相关的出车间名称
        List<ProductionLineEntity> allLines = CollUtil.isEmpty(lineIds)? Collections.emptyList() : productionLineService.listByIds(lineIds);
        //   有车间的产线
        List<ProductionLineEntity> lines = allLines.stream().filter(e -> e.getGid() != null).collect(Collectors.toList());
        List<Integer> gids = lines.stream().map(ProductionLineEntity::getGid).distinct().collect(Collectors.toList());
        List<GridEntity> grids = CollUtil.isEmpty(gids) ? Collections.emptyList() : this.listByIds(gids);
        Map<Integer, GridEntity> gidMap = grids.stream().collect(Collectors.toMap(GridEntity::getGid, Function.identity()));
        //   <产线id, 车间>
        return lines.stream().filter(e -> gidMap.get(e.getGid()) != null)
                .collect(Collectors.toMap(ProductionLineEntity::getProductionLineId, e -> gidMap.get(e.getGid())));
    }

    @Override
    public Map<String, GridEntity> getGcodeNameMap(Collection<String> gcodes) {
        if (CollUtil.isEmpty(gcodes)) {
            return Maps.newHashMap();
        }
        List<GridEntity> grids = this.lambdaQuery().in(GridEntity::getGcode, gcodes).list();
        return grids.stream().collect(Collectors.toMap(GridEntity::getGcode, Function.identity()));
    }
}
