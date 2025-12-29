package com.yelink.dfs.service.impl.sys;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.sys.AppFacEntity;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.mapper.sys.AppFacMapper;
import com.yelink.dfs.mapper.user.SysPermissionMapper;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacResultDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppFacSelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.AppLineSelectDTO;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.sys.AppFacService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yangyang
 * @Date 2022/4/11 16:30
 */
@Service
@Slf4j
public class AppFacServiceImpl extends ServiceImpl<AppFacMapper, AppFacEntity> implements AppFacService {
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysPermissionMapper sysPermissionMapper;
    @Autowired
    private FacilitiesService facilitiesService;
    @Autowired
    private ModelService modelService;
    @Autowired
    private ProductionLineService productionLineService;
    @Autowired
    private GridService gridService;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private CraftProcedureService craftProcedureService;
    @Autowired
    private WorkCenterService workCenterService;

    @Override
    public Page<AppFacEntity> getList(Integer current, Integer size) {
        Page<AppFacEntity> page = new Page<>();
        LambdaQueryWrapper<AppFacEntity> lambda = new LambdaQueryWrapper<>();
        lambda.orderByDesc(AppFacEntity::getId);
        if (current == null || size == null) {
            List<AppFacEntity> list = this.list(lambda);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), lambda);
        }
        List<AppFacEntity> records = page.getRecords();
        records.forEach(this::showStateAndName);
        return page;
    }

    @Override
    public List<InstanceDTO> getModelFacTrueList() {
        //获取工位模型下的工位实例
        List<InstanceDTO> facInstanceDtos = new ArrayList<>();
        LambdaQueryWrapper<FacilitiesEntity> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        List<FacilitiesEntity> facilitiesEntityList = facilitiesService.list(queryWrapper1);
        for (FacilitiesEntity facilitiesEntity : facilitiesEntityList) {
            Integer fid = facilitiesEntity.getFid();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(fid)
                    .instanceName(facilitiesEntity.getFname())
                    .pid(facilitiesEntity.getModelId())
                    .build();
            facInstanceDtos.add(build);
        }
        Map<Integer, List<InstanceDTO>> facMap = facInstanceDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));

        //获取产线模型下的工位模型
        List<InstanceDTO> facDtos = new ArrayList<>();
        LambdaQueryWrapper<ModelEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelEntity::getType, ModelEnum.FACILITY.getType());
        List<ModelEntity> modelEntityList1 = modelService.list(wrapper);
        for (ModelEntity modelEntity : modelEntityList1) {
            Integer facModelId = modelEntity.getId();
            if (modelService.getById(modelEntity.getPid()) != null) {
                InstanceDTO build = InstanceDTO.builder()
                        .instanceId(facModelId)
                        .instanceName(modelEntity.getName())
                        .pid(modelEntity.getPid())
                        .build();
                //查询工位实例集合中是否包含工位模型id
                if (facMap.containsKey(facModelId)) {
                    //工位模型下的子集就是该工位实例
                    build.setChildren(facMap.get(facModelId));
                }
                facDtos.add(build);
            }
        }
        Map<Integer, List<InstanceDTO>> facModelMap = facDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));

        //获取车间下的产线
        List<InstanceDTO> lineDtos = new ArrayList<>();
        LambdaQueryWrapper<ModelEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelEntity::getType, ModelEnum.LINE.getType());
        List<ModelEntity> modelEntityList = modelService.list(queryWrapper);
        for (ModelEntity modelEntity : modelEntityList) {
            Integer lineModelId = modelEntity.getId();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(lineModelId)
                    .instanceName(modelEntity.getName())
                    .build();
            //查询工位模型集合中是否包含产线id
            if (facModelMap.containsKey(lineModelId)) {
                //产线下的子集就是该工位
                build.setChildren(facModelMap.get(lineModelId));
            }
            lineDtos.add(build);
        }
        return lineDtos;
    }

    @Override
    public void add(List<String> appIds, String username) {
        if (CollectionUtils.isEmpty(appIds)) {
            return;
        }
        for (String appId : appIds) {
            LambdaQueryWrapper<AppFacEntity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(AppFacEntity::getAppId, appId);
            AppFacEntity appFacEntity1 = this.getOne(queryWrapper);
            if (appFacEntity1 != null) {
                //抛出异常--小程序不能重复添加
                throw new ResponseException(RespCodeEnum.APP_NOT_REPEAT_ADD);
            }
            AppFacEntity appFacEntity = new AppFacEntity();
            appFacEntity.setAppId(appId);
            if (StringUtils.isNotBlank(appFacEntity.getLineModelIds())) {
                appFacEntity.setLineModelIds(appFacEntity.getLineModelIds());
            }
            if (StringUtils.isNotBlank(appFacEntity.getFacModelIds())) {
                appFacEntity.setLineModelIds(appFacEntity.getFacModelIds());
            }
            if (StringUtils.isNotBlank(appFacEntity.getFacIds())) {
                appFacEntity.setLineModelIds(appFacEntity.getFacIds());
            }
            appFacEntity.setCreateBy(username);
            appFacEntity.setCreateTime(new Date());
            this.save(appFacEntity);
        }
    }

    @Override
    public AppFacEntity getByAppFacId(Integer id) {
        AppFacEntity appFacEntity = this.getById(id);
        showStateAndName(appFacEntity);
        return appFacEntity;
    }


    @Override
    public List<InstanceDTO> getByAppId(String appId, Integer lineId, String workOrderNumber) {
        LambdaQueryWrapper<AppFacEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppFacEntity::getAppId, appId);
        AppFacEntity appFacEntity = this.getOne(queryWrapper);
        List<InstanceDTO> lineDtos = new ArrayList<>();
        List<InstanceDTO> facDtos = new ArrayList<>();
        if (Objects.isNull(appFacEntity)) {
            return lineDtos;
        }
        String facIds = appFacEntity.getFacIds();
        List<ProductionLineEntity> productionLineEntities = new ArrayList<>();
        if (StringUtils.isBlank(facIds)) {
            return lineDtos;
        }
        Map<Integer, Map<String, CraftProcedureEntity>> craftProcedureMap = new HashMap<>();
        // 查询工位
        List<FacilitiesEntity> facilitiesEntityList = facilitiesService.lambdaQuery().isNotNull(FacilitiesEntity::getProductionLineId)
                .in(FacilitiesEntity::getFid, Arrays.stream(facIds.split(Constant.SEP)).collect(Collectors.toList()))
                .eq(lineId != null, FacilitiesEntity::getProductionLineId, lineId)
                .list();

        for (FacilitiesEntity facilitiesEntity : facilitiesEntityList) {
            Integer productionLineId = facilitiesEntity.getProductionLineId();
            Map<String, CraftProcedureEntity> aliasMap = craftProcedureMap.containsKey(productionLineId) ?
                    craftProcedureMap.get(productionLineId) :
                    getCraftProcedureIdsByWorkOrderNumber(productionLineId, craftProcedureMap, productionLineEntities, workOrderNumber);
            // 获取工位名称
            Integer facModelId = facilitiesEntity.getModelId();
            String facModelName = modelService.lambdaQuery().eq(ModelEntity::getId, facModelId).one().getName();

            Integer fid = facilitiesEntity.getFid();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(fid)
                    .instanceCode(facilitiesEntity.getFcode())
                    .instanceName(facilitiesEntity.getFname())
                    .pid(facilitiesEntity.getProductionLineId())
                    // 工序别名
                    .procedureAlias(aliasMap.get(facModelName) == null ? null : aliasMap.get(facModelName).getAlias())
                    .build();
            facDtos.add(build);
        }
        Map<Integer, List<InstanceDTO>> facMap = facDtos.stream().collect(Collectors.groupingBy(InstanceDTO::getPid));
        //根据工位id获取产线
        for (ProductionLineEntity productionLineEntity : productionLineEntities) {
            Integer productionLineId = productionLineEntity.getProductionLineId();
            InstanceDTO build = InstanceDTO.builder()
                    .instanceId(productionLineId)
                    //产线编号
                    .instanceCode(productionLineEntity.getProductionLineCode())
                    .instanceName(productionLineEntity.getName())
                    //负责人名称
                    .magNickName(productionLineEntity.getMagNickname())
                    //负责人电话
                    .magPhone(productionLineEntity.getMagPhone())
                    .build();
            //车间名称
            if (gridService.getById(productionLineEntity.getGid()) != null) {
                build.setGidName(gridService.getById(productionLineEntity.getGid()).getGname());
            }
            //查询工位集合中是否包含产线id
            if (facMap.containsKey(productionLineId)) {
                //工位模型下的子集就是该工位实例
                build.setChildren(facMap.get(productionLineId));
            }
            lineDtos.add(build);
        }
        return lineDtos;
    }


    /**
     * 查询工位机产线列表
     *
     * @param appLineSelectDTO
     * @return
     */
    @Override
    public List<ProductionLineEntity> selectProductionLine(AppLineSelectDTO appLineSelectDTO) {
        LambdaQueryWrapper<AppFacEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppFacEntity::getAppId, appLineSelectDTO.getAppId());
        AppFacEntity appFacEntity = this.getOne(queryWrapper);
        if (appFacEntity == null || StringUtils.isBlank(appFacEntity.getFacIds())) {
            return new ArrayList<>();
        }
        // 查询工位
        List<FacilitiesEntity> facilitiesEntityList = facilitiesService.lambdaQuery().isNotNull(FacilitiesEntity::getProductionLineId)
                .in(FacilitiesEntity::getFid, Arrays.stream(appFacEntity.getFacIds().split(Constant.SEP)).collect(Collectors.toList()))
                .list();
        if (CollectionUtils.isEmpty(facilitiesEntityList)) {
            return new ArrayList<>();
        }
        // 根据工位筛选产线
        return getLineByFac(facilitiesEntityList, appLineSelectDTO);
    }

    /**
     * 根据工位筛选产线
     * @param facilitiesEntityList
     * @param appLineSelectDTO
     * @return
     */
    private List<ProductionLineEntity> getLineByFac(List<FacilitiesEntity> facilitiesEntityList, AppLineSelectDTO appLineSelectDTO) {
        if (CollectionUtils.isEmpty(facilitiesEntityList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ProductionLineEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(ProductionLineEntity::getProductionLineId, facilitiesEntityList.stream().map(FacilitiesEntity::getProductionLineId).collect(Collectors.toList()));
        List<ProductionLineEntity> productionLineEntityList = productionLineService.list(lambdaQueryWrapper);
        if (CollectionUtils.isEmpty(productionLineEntityList)) {
            return productionLineEntityList;
        }
        for (ProductionLineEntity productionLineEntity : productionLineEntityList) {
            if (productionLineEntity.getGid() != null) {
                productionLineEntity.setGname(gridService.getById(productionLineEntity.getGid()).getGname());
            }
            if (productionLineEntity.getWorkCenterId() != null) {
                productionLineEntity.setWorkCenterName(workCenterService.getNameById(productionLineEntity.getWorkCenterId()));
            }
            productionLineEntity.setModelName(modelService.getModelNameById(productionLineEntity.getModelId()));
        }
        //信息筛选
        if (StringUtils.isNotBlank(appLineSelectDTO.getProductionLineCode())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getProductionLineCode().contains(appLineSelectDTO.getProductionLineCode()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(appLineSelectDTO.getName())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getName().contains(appLineSelectDTO.getName()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(appLineSelectDTO.getGname())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getGname().contains(appLineSelectDTO.getGname()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(appLineSelectDTO.getModelName())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getModelName().contains(appLineSelectDTO.getModelName()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(appLineSelectDTO.getWorkCenterName())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getWorkCenterName().contains(appLineSelectDTO.getWorkCenterName()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(appLineSelectDTO.getMagNickname())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getMagNickname().contains(appLineSelectDTO.getMagNickname()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(appLineSelectDTO.getMagPhone())) {
            productionLineEntityList = productionLineEntityList.stream().filter(o -> o.getMagPhone().contains(appLineSelectDTO.getMagPhone()))
                    .collect(Collectors.toList());
        }
        return productionLineEntityList;
    }

    /**
     * 查询工位列表
     *
     * @param appId
     * @param lineId
     * @param workOrderNumber
     * @return
     */
    @Override
    public List<AppFacResultDTO> listFac(String appId, Integer lineId, String workOrderNumber) {
        LambdaQueryWrapper<AppFacEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppFacEntity::getAppId, appId);
        AppFacEntity appFacEntity = this.getOne(queryWrapper);
        if (appFacEntity == null || StringUtils.isBlank(appFacEntity.getFacIds())) {
            return new ArrayList<>();
        }
        // 查询工位
        List<FacilitiesEntity> facilitiesEntityList = facilitiesService.lambdaQuery().isNotNull(FacilitiesEntity::getProductionLineId)
                .in(FacilitiesEntity::getFid, Arrays.stream(appFacEntity.getFacIds().split(Constant.SEP)).collect(Collectors.toList()))
                .list();
        if (CollectionUtils.isEmpty(facilitiesEntityList)) {
            return new ArrayList<>();
        }
        // 转AppFacResultDTO
        return getFacResultDTOs(facilitiesEntityList, appId, lineId, workOrderNumber);
    }

    /**
     * 工位转转AppFacResultDTO
     * @param facilitiesEntityList
     * @param appId
     * @param lineId
     * @param workOrderNumber
     * @return
     */
    private List<AppFacResultDTO> getFacResultDTOs(List<FacilitiesEntity> facilitiesEntityList, String appId, Integer lineId, String workOrderNumber) {
        if (lineId != null) {
            facilitiesEntityList = facilitiesEntityList.stream().filter(o -> o.getProductionLineId().equals(lineId)).collect(Collectors.toList());
        }
        //工序别名
        Map<Integer, Map<String, CraftProcedureEntity>> craftProcedureMap = new HashMap<>();
        List<ProductionLineEntity> productionLineEntities = new ArrayList<>();
        List<AppFacResultDTO> facResultDTOS = new ArrayList<>();
        for (FacilitiesEntity facilitiesEntity : facilitiesEntityList) {
            Map<String, CraftProcedureEntity> aliasMap = craftProcedureMap.containsKey(lineId) ?
                    craftProcedureMap.get(lineId) :
                    getCraftProcedureIdsByWorkOrderNumber(lineId, craftProcedureMap, productionLineEntities, workOrderNumber);
            String facModelName = modelService.lambdaQuery().eq(ModelEntity::getId, facilitiesEntity.getModelId()).one().getName();
            AppFacResultDTO appFacResultDTO = JacksonUtil.convertObject(facilitiesEntity, AppFacResultDTO.class);
            appFacResultDTO.setProcedureName(aliasMap.get(facModelName) == null ? null : aliasMap.get(facModelName).getProcedureName());
            appFacResultDTO.setProcedureAlias(aliasMap.get(facModelName) == null ? null : aliasMap.get(facModelName).getAlias());
            facResultDTOS.add(appFacResultDTO);
        }
        return facResultDTOS;
    }

    /**
     * 获取产线下最新投产工单，关联的工艺工序
     */
    private Map<String, CraftProcedureEntity> getCraftProcedureIdsByWorkOrderNumber(Integer productLineId, Map<Integer, Map<String, CraftProcedureEntity>> craftProcedureMap,
                                                                                    List<ProductionLineEntity> productionLineEntities, String workOrderNumber) {
        // 获取关联的产线
        if (productLineId == null) {
            return new HashMap<>();
        }
        ProductionLineEntity productionLineEntity = productionLineService.detail(productLineId);
        productionLineEntities.add(productionLineEntity);
        WorkOrderEntity workOrderEntity;
        if (StringUtils.isNotBlank(workOrderNumber)) {
            workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        } else {
            // 获取产线下最新投产工单关联的工艺工序，将工序别名放在工位上
            workOrderEntity = workOrderService.lambdaQuery()
                    .eq(WorkOrderEntity::getLineId, productionLineEntity.getProductionLineId())
                    .eq(WorkOrderEntity::getState, WorkOrderStateEnum.INVESTMENT.getCode())
                    .orderByDesc(WorkOrderEntity::getActualStartDate)
                    .orderByDesc(WorkOrderEntity::getWorkOrderId)
                    .last("limit 1").one();
        }
        if (workOrderEntity == null) {
            craftProcedureMap.put(productLineId, new HashMap<>(8));
            return new HashMap<>(8);
        }
        // 分组获取工位对应的工序别名
//        Map<String, String> aliasMap = craftProcedureService.lambdaQuery().in(CraftProcedureEntity::getCraftId, workOrderEntity.getCraftId())
//                .list().stream()
//                .filter(o -> StringUtils.isNotBlank(o.getFacType()))
//                .collect(Collectors.collectingAndThen(
//                        Collectors.toMap(CraftProcedureEntity::getFacType, v -> Optional.ofNullable(v.getAlias()).orElse(""), (v1, v2) -> v1),
//                        Collections::unmodifiableMap)
//                );
        Map<String, CraftProcedureEntity> aliasMap = craftProcedureService.lambdaQuery()
                .in(CraftProcedureEntity::getCraftId, workOrderEntity.getCraftId())
                .list().stream()
                .filter(o -> StringUtils.isNotBlank(o.getFacType()))
                .collect(Collectors.toMap(
                        CraftProcedureEntity::getFacType,
                        Function.identity(),
                        (entity1, entity2) -> entity1
                ));
        craftProcedureMap.put(productLineId, aliasMap);
        return aliasMap;
    }

    @Override
    public void updateAppFac(AppFacEntity appFacEntity) {

        List<ProductionLineEntity> productionLineEntityList = new ArrayList<>();
        LambdaUpdateWrapper<AppFacEntity> updateWrapper = new LambdaUpdateWrapper<>();
        List<Integer> arr = appFacEntity.getArr();
        if (CollectionUtils.isEmpty(arr)) {
            updateWrapper.eq(AppFacEntity::getId, appFacEntity.getId())
                    .set(AppFacEntity::getAppId, appFacEntity.getAppId());
        } else {
            //判断工位是否重复
            notIdRepeat(arr);
            if (arr.size() > 1) {
                appFacEntity.setFacIds(StringUtils.join(arr, Constant.SEP));
                //根据工位id查询工位模型id
                List<FacilitiesEntity> facilitiesEntityList = facilitiesService.getFacListByFacIds(appFacEntity.getFacIds());
                List<Integer> facModelIds = getFacModelIds(facilitiesEntityList);
                appFacEntity.setFacModelIds(StringUtils.join(facModelIds, Constant.SEP));
                //根据工位id查询产线模型id
                //1.根据工位id查询对应的产线

                List<Integer> productIds = facilitiesEntityList.stream().map(FacilitiesEntity::getProductionLineId).distinct().collect(Collectors.toList());
                productIds.forEach(productId -> productionLineEntityList.add(productionLineService.getById(productId)));
                List<Integer> productModelIds = productionLineEntityList.stream().filter(o -> o.getModelId() != null).map(ProductionLineEntity::getModelId).distinct().collect(Collectors.toList());
                //产线模型对象list
                List<ModelEntity> modelEntities = modelService.getModelListByIds(StringUtils.join(productModelIds, Constant.SEP));
                //产线模型对象id
                List<Integer> lineModelIds = modelEntities.stream().filter(o -> o.getId() != null).map(ModelEntity::getId).collect(Collectors.toList());
                appFacEntity.setLineModelIds(StringUtils.join(lineModelIds, Constant.SEP));
            } else {
                appFacEntity.setFacIds(arr.get(0).toString());
            }

            updateWrapper.eq(AppFacEntity::getId, appFacEntity.getId())
                    .set(AppFacEntity::getAppId, appFacEntity.getAppId())
                    .set(AppFacEntity::getFacIds, appFacEntity.getFacIds())
                    .set(AppFacEntity::getLineModelIds, appFacEntity.getLineModelIds())
                    .set(AppFacEntity::getFacModelIds, appFacEntity.getFacModelIds());
        }
        this.updateById(appFacEntity);
    }

    /**
     * 获取工位模型id
     *
     * @param facilitiesEntityList
     * @return
     */
    private List<Integer> getFacModelIds(List<FacilitiesEntity> facilitiesEntityList) {
        List<Integer> modelIdList = facilitiesEntityList.stream().map(FacilitiesEntity::getModelId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        //工位模型对象list
        List<ModelEntity> modelEntityList = modelService.getModelListByIds(StringUtils.join(modelIdList, Constant.SEP));
        //工位模型对象的id
        return modelEntityList.stream().map(ModelEntity::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    /**
     * 判断加入的工位id是否重复
     *
     * @param facIds
     */
    private void notIdRepeat(List<Integer> facIds) {
        HashSet<Integer> hashSet = new HashSet<>();
        for (Integer facId : facIds) {
            hashSet.add(facId);
        }
        if (hashSet.size() != facIds.size()) {
            //小程序下添加的工位重复的异常
            throw new ResponseException(RespCodeEnum.APP_BATCH_FAC_NOT_REPEAT);
        }
    }

    @Override
    public void removeEntityById(Integer id) {
        this.removeById(id);
    }

    private void showStateAndName(AppFacEntity appFacEntity) {
        appFacEntity.setCreateName(Optional.ofNullable(sysUserService.getNicknameByUsername(appFacEntity.getCreateBy())).orElse(appFacEntity.getCreateBy()));
        appFacEntity.setUpdateName(Optional.ofNullable(sysUserService.getNicknameByUsername(appFacEntity.getUpdateBy())).orElse(appFacEntity.getUpdateBy()));
        List<Integer> arr = new ArrayList<>();
        if (StringUtils.isNotBlank(appFacEntity.getFacIds())) {
            if (appFacEntity.getFacIds().contains(Constant.SEP)) {
                String[] split = appFacEntity.getFacIds().split(Constant.SEP);
                for (String s : split) {
                    arr.add(Integer.parseInt(s));
                }
            } else {
                arr.add(Integer.parseInt(appFacEntity.getFacIds()));
            }
            appFacEntity.setArr(arr);
        }
        SysPermissionEntity sysPermissionEntity = sysPermissionMapper.getAppByAppId(appFacEntity.getAppId());
        appFacEntity.setAppName(sysPermissionEntity == null ? null : sysPermissionEntity.getName());
    }

    @Override
    public List<ProductionLineEntity> selectProductionLineByUser(AppLineSelectDTO appLineSelectDTO) {
        if (StringUtils.isBlank(appLineSelectDTO.getUserName())) {
            throw new ResponseException("用户名不能为空");
        }
        List<FacilitiesEntity> facilitiesEntities = facilitiesService.getFacilitiesByUser(appLineSelectDTO.getUserName());
        // 根据工位筛选产线
        return getLineByFac(facilitiesEntities, appLineSelectDTO);
    }

    @Override
    public List<AppFacResultDTO> listFacByUser(AppFacSelectDTO dto) {
        if (StringUtils.isBlank(dto.getUserName())) {
            throw new ResponseException("用户名不能为空");
        }
        List<FacilitiesEntity> facilitiesEntities = facilitiesService.getFacilitiesByUser(dto.getUserName());
        // 转AppFacResultDTO
        return getFacResultDTOs(facilitiesEntities, dto.getAppId(), dto.getLineId(), dto.getWorkOrderNumber());
    }

}
