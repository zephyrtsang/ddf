package com.yelink.dfs.service.model.excel;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceEntity;
import com.yelink.dfs.entity.model.WorkCenterDeviceRelevanceEntity;
import com.yelink.dfs.entity.model.WorkCenterLineRelevanceEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamEntity;
import com.yelink.dfs.entity.model.WorkCenterTeamRelevanceEntity;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportWorkCenterVO;
import com.yelink.dfs.entity.model.vo.LogWorkCenterVO;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.WorkCenterDeviceRelevanceService;
import com.yelink.dfs.service.model.WorkCenterDeviceService;
import com.yelink.dfs.service.model.WorkCenterLineRelevanceService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.model.WorkCenterTeamRelevanceService;
import com.yelink.dfs.service.model.WorkCenterTeamService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Component
public class ExcelWorkCenterServiceImpl implements ModelExcelService {
    @Resource
    private WorkCenterService workCenterService;
    @Resource
    private AreaService areaService;
    @Resource
    private ProductionLineService lineService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private WorkCenterTeamService workCenterTeamService;
    @Resource
    private WorkCenterDeviceService workCenterDeviceService;
    @Resource
    private WorkCenterTeamRelevanceService workCenterTeamRelevanceService;
    @Resource
    private WorkCenterDeviceRelevanceService workCenterDeviceRelevanceService;
    @Resource
    private WorkCenterLineRelevanceService workCenterLineRelevanceService;

    @Override
    public String sheetName() {
        return "工作中心";
    }

    @Override
    public int prior() {
        return 8;
    }

    @Override
    public int sort() {
        return 110;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return workCenterService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<WorkCenterEntity> workCenters = workCenterService.list();
        // 厂区的名称
        List<Integer> aids = workCenters.stream().map(WorkCenterEntity::getAid).collect(Collectors.toList());
        Map<Integer, AreaEntity> areaIdMap = areaService.getMapByIds(aids);
        // 构建
        return workCenters.stream().map(workCenter -> {
            Integer workCenterId = workCenter.getId();
            AreaEntity area = areaIdMap.get(workCenter.getAid());
            ExportWorkCenterVO r = ExportWorkCenterVO.builder()
                    .aname(Optional.ofNullable(area).map(AreaEntity::getAname).orElse(null))
                    .name(workCenter.getName())
                    .code(workCenter.getCode())
                    .magNickname(workCenter.getMagNickname())
                    .basicUnitTypeName(WorkCenterTypeEnum.getNameByCode(workCenter.getType()))
                    .build();
            // 生产基本单元
            WorkCenterTypeEnum basicUnitType = WorkCenterTypeEnum.getByCode(workCenter.getType());
            if(basicUnitType == WorkCenterTypeEnum.LINE) {
                List<ProductionLineEntity> lines = lineService.getByWorkCenter(workCenterId);
                r.setBasicUnitStr(lines.stream().map(ProductionLineEntity::getName).collect(Collectors.joining(Constant.SEP)));
            }
            if(basicUnitType == WorkCenterTypeEnum.DEVICE) {
                List<WorkCenterDeviceEntity> relates = workCenterDeviceService.lambdaQuery().eq(WorkCenterDeviceEntity::getWorkCenterId, workCenterId).list();
                if(CollUtil.isNotEmpty(relates)) {
                    List<Integer> deviceIds = relates.stream().map(WorkCenterDeviceEntity::getDeviceId).distinct().collect(Collectors.toList());
                    List<DeviceEntity> devices = deviceService.listByIds(deviceIds);
                    r.setBasicUnitStr(devices.stream().map(DeviceEntity::getDeviceName).collect(Collectors.joining(Constant.SEP)));
                }
            }
            if(basicUnitType == WorkCenterTypeEnum.TEAM) {
                List<WorkCenterTeamEntity> relates = workCenterTeamService.lambdaQuery().eq(WorkCenterTeamEntity::getWorkCenterId, workCenterId).list();
                if(CollUtil.isNotEmpty(relates)) {
                    List<Integer> teamIds = relates.stream().map(WorkCenterTeamEntity::getTeamId).distinct().collect(Collectors.toList());
                    List<SysTeamEntity> teams = teamService.listByIds(teamIds);
                    r.setBasicUnitStr(teams.stream().map(SysTeamEntity::getTeamName).collect(Collectors.joining(Constant.SEP)));
                }
            }
            // 关联资源
            WorkCenterTypeEnum relevanceType = WorkCenterTypeEnum.getByCode(workCenter.getRelevanceType());
            if(relevanceType != null) {
                if(relevanceType == WorkCenterTypeEnum.LINE) {
                    List<WorkCenterLineRelevanceEntity> relevance = workCenterLineRelevanceService.lambdaQuery().eq(WorkCenterLineRelevanceEntity::getWorkCenterId, workCenterId).list();
                    if(CollUtil.isNotEmpty(relevance)) {
                        List<Integer> lineIds = relevance.stream().map(WorkCenterLineRelevanceEntity::getLineId).distinct().collect(Collectors.toList());
                        List<ProductionLineEntity> lines = lineService.listByIds(lineIds);
                        r.setRelevanceStr(lines.stream().map(ProductionLineEntity::getName).collect(Collectors.joining(Constant.SEP)));
                    }
                }
                if(relevanceType == WorkCenterTypeEnum.DEVICE) {
                    List<WorkCenterDeviceRelevanceEntity> relevance = workCenterDeviceRelevanceService.lambdaQuery().eq(WorkCenterDeviceRelevanceEntity::getWorkCenterId, workCenterId).list();
                    if(CollUtil.isNotEmpty(relevance)) {
                        List<Integer> deviceIds = relevance.stream().map(WorkCenterDeviceRelevanceEntity::getDeviceId).distinct().collect(Collectors.toList());
                        List<DeviceEntity> devices = deviceService.listByIds(deviceIds);
                        r.setRelevanceStr(devices.stream().map(DeviceEntity::getDeviceName).collect(Collectors.joining(Constant.SEP)));
                    }
                }
                if(relevanceType == WorkCenterTypeEnum.TEAM) {
                    List<WorkCenterTeamRelevanceEntity> relevance = workCenterTeamRelevanceService.lambdaQuery().eq(WorkCenterTeamRelevanceEntity::getWorkCenterId, workCenterId).list();
                    if(CollUtil.isNotEmpty(relevance)) {
                        List<Integer> teamIds = relevance.stream().map(WorkCenterTeamRelevanceEntity::getTeamId).distinct().collect(Collectors.toList());
                        List<SysTeamEntity> teams = teamService.listByIds(teamIds);
                        r.setRelevanceStr(teams.stream().map(SysTeamEntity::getTeamName).collect(Collectors.joining(Constant.SEP)));
                    }
                }
            }
            //
            r.setBasicUnitTypeName(Optional.ofNullable(basicUnitType).map(WorkCenterTypeEnum::getName).orElse(null));
            r.setRelevanceTypeName(Optional.ofNullable(relevanceType).map(WorkCenterTypeEnum::getName).orElse(null));
            return r;
        }).collect(Collectors.toList());
    }

    @Override
    public Class<?> exportClass() {
        return ExportWorkCenterVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogWorkCenterVO.class;
    }
}
