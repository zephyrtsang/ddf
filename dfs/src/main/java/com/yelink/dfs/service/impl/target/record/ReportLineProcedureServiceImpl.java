package com.yelink.dfs.service.impl.target.record;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.reportline.ReportLineTypeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.manufacture.ProductionLineEntity;
import com.yelink.dfs.entity.order.WorkOrderProcedureRelationEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.shift.ShiftEntity;
import com.yelink.dfs.entity.target.record.ReportLineProcedureEntity;
import com.yelink.dfs.entity.target.record.dto.ReportLineProcedureSelectDTO;
import com.yelink.dfs.entity.target.record.dto.ReportLineProcedureUpdateDTO;
import com.yelink.dfs.entity.target.record.vo.ReportLineProcedureVO;
import com.yelink.dfs.mapper.target.record.ReportLineProcedureMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.manufacture.ProductionLineService;
import com.yelink.dfs.service.order.WorkOrderProcedureRelationService;
import com.yelink.dfs.service.product.CraftProcedureService;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfs.service.target.record.ReportLineProcedureService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 * @author idea
 */
@Slf4j
@Service
public class ReportLineProcedureServiceImpl extends ServiceImpl<ReportLineProcedureMapper, ReportLineProcedureEntity> implements ReportLineProcedureService {

    @Resource
    @Lazy
    private ProductionLineService lineService;

    @Resource
    @Lazy
    private DeviceService deviceService;
    @Resource
    @Lazy
    private SysTeamService teamService;

    @Resource
    @Lazy
    private CraftProcedureService craftProcedureService;

    @Resource
    private ShiftService shiftService;
    @Resource
    private SysUserService userService;
    @Resource
    private DictService dictService;
    @Resource
    @Lazy
    private ProductionLineService productionLineService;
    @Resource
    @Lazy
    private WorkOrderProcedureRelationService workOrderProcedureRelationService;

    @Override
    public Page<ReportLineProcedureVO> getPage(ReportLineProcedureSelectDTO dto) {
        Page<ReportLineProcedureEntity> originPage = queryWrapper(dto).page(dto.buildPage());
        Page<ReportLineProcedureVO> page = JacksonUtil.convertPage(originPage, ReportLineProcedureVO.class);
        showName(page.getRecords());
        return page;
    }

    private LambdaQueryChainWrapper<ReportLineProcedureEntity> queryWrapper(ReportLineProcedureSelectDTO dto) {
        return lambdaQuery()
                .eq(StringUtils.isNotEmpty(dto.getWorkOrderNumber()), ReportLineProcedureEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .eq(dto.getShiftId() != null, ReportLineProcedureEntity::getShiftId, dto.getShiftId())
                .in(CollUtil.isNotEmpty(dto.getCraftProcedureIds()), ReportLineProcedureEntity::getCraftProcedureId, dto.getCraftProcedureIds())
                .ge(dto.getRecordDateStart() != null, ReportLineProcedureEntity::getRecordDate, dto.getRecordDateStart())
                .le(dto.getRecordDateEnd() != null, ReportLineProcedureEntity::getRecordDate, dto.getRecordDateEnd());
    }

    @Override
    public List<ReportLineProcedureVO> getList(ReportLineProcedureSelectDTO dto) {
        List<ReportLineProcedureEntity> originList = lambdaQuery()
                .eq(StringUtils.isNotEmpty(dto.getWorkOrderNumber()), ReportLineProcedureEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .eq(StringUtils.isNotBlank(dto.getResourceDeviceCode()),ReportLineProcedureEntity::getResourceDeviceCode,dto.getResourceDeviceCode())
                .eq(StringUtils.isNotBlank(dto.getResourceTeamCode()),ReportLineProcedureEntity::getResourceTeamCode,dto.getResourceTeamCode())
                .eq(StringUtils.isNotBlank(dto.getResourceLineCode()),ReportLineProcedureEntity::getResourceLineCode,dto.getResourceLineCode())
                .list();
        List<ReportLineProcedureVO> list = JacksonUtil.convertArray(originList, ReportLineProcedureVO.class);
        showName(list);
        return list;
    }

    private void showName(List<ReportLineProcedureVO> records) {
        // 工序
        List<Integer> craftProcedureIds = records.stream().map(ReportLineProcedureVO::getCraftProcedureId).distinct().collect(Collectors.toList());
        Map<Integer, CraftProcedureEntity> craftProcedureIdMap = craftProcedureService.getCraftProcedureIdMap(craftProcedureIds);

        // 产线
        List<Integer> lineIds = records.stream().map(ReportLineProcedureVO::getLineId).distinct().collect(Collectors.toList());
        Map<Integer, String> lineIdNameMap = lineService.selectNameByLineIds(lineIds);

        // 设备
        List<Integer> deviceIds = records.stream().map(ReportLineProcedureVO::getDeviceId).distinct().collect(Collectors.toList());
        Map<Integer, DeviceEntity> deviceIdMap = deviceService.getIdMap(deviceIds);

        // 班组
        List<Integer> teamIds = records.stream().map(ReportLineProcedureVO::getTeamId).distinct().collect(Collectors.toList());
        Map<Integer, String> teamIdNameMap = teamService.getIdNameMap(teamIds);

        // 班次
        List<Integer> shiftIds = records.stream().map(ReportLineProcedureVO::getShiftId).distinct().collect(Collectors.toList());
        Map<Integer, ShiftEntity> shiftIdMap = shiftService.getIdMap(shiftIds);

        // 用户
        records.forEach(e -> {
            List<String> operators = StringUtils.isEmpty(e.getOperator())?
                    Collections.emptyList() : Arrays.stream(e.getOperator().split(Constant.SEP)).collect(Collectors.toList());
            e.setOperators(operators);
        });
        List<String> userNames = Stream.concat(
                records.stream().map(ReportLineProcedureVO::getOperators).flatMap(Collection::stream),
                records.stream().map(ReportLineProcedureVO::getUserName)
        ).distinct().collect(Collectors.toList());
        Map<String, String> nameNickMap = userService.getUserNameNickMap(userNames);

        // 赋值
        for (ReportLineProcedureVO record : records) {
            CraftProcedureEntity craftProcedure = craftProcedureIdMap.get(record.getCraftProcedureId());
            if(craftProcedure != null) {
                record.setCraftProcedureName(craftProcedure.getProcedureName());
            }

            record.setLineName(lineIdNameMap.get(record.getLineId()));
            record.setTeamName(teamIdNameMap.get(record.getTeamId()));

            DeviceEntity device = deviceIdMap.get(record.getDeviceId());
            if(device != null) {
                record.setDeviceCode(device.getDeviceCode());
                record.setDeviceName(device.getDeviceName());
            }

            ShiftEntity shift = shiftIdMap.get(record.getShiftId());
            if(shift != null) {
                record.setShiftType(shift.getShiftType());
            }

            List<String> operatorNames = record.getOperators().stream().map(nameNickMap::get).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            record.setOperatorNames(operatorNames);
            record.setUserNickname(nameNickMap.get(record.getUserName()));
            if(record.getType().equals(ReportLineTypeEnum.AUTO.getCode())){
                record.setUserNickname(ReportLineTypeEnum.AUTO.getName());
            }

            if(StringUtils.isNotEmpty(record.getPicUrls())) {
                record.setPicUrlList(Arrays.asList(record.getPicUrls().split(Constant.SEP)));
            }
        }
    }

    @Override
    public void edit(ReportLineProcedureUpdateDTO dto) {
        boolean existEntity = this.lambdaQuery().eq(ReportLineProcedureEntity::getId, dto.getId()).exists();
        if(!existEntity) {
            throw new ResponseException("不存在id：" + dto.getId() + " 的记录");
        }
        if(dto.getShiftId() != null) {
            boolean existShift = shiftService.lambdaQuery().eq(ShiftEntity::getId, dto.getShiftId()).exists();
            if(!existShift) {
                throw new ResponseException("不存在班次id：" + dto.getShiftId() + " 的记录");
            }
        }
        ReportLineProcedureEntity updater = BeanUtil.copyProperties(dto, ReportLineProcedureEntity.class);
        if(CollUtil.isNotEmpty(dto.getPicUrlList())) {
            updater.setPicUrls(String.join(Constant.SEP, dto.getPicUrlList()));
        }
        if(dto.getStartTime() != null) {
            updater.setRecordDate(dictService.getRecordDate(dto.getStartTime()));
        }
        this.updateById(updater);
    }

    @Override
    public Integer getDefaultCraftProcedureId(Integer lineId, String workOrderNumber) {
        ProductionLineEntity line = productionLineService.getById(lineId);
        if(line != null)  {
            List<WorkOrderProcedureRelationEntity> relates = workOrderProcedureRelationService.getWorkOrderProcedureRelationEntities(workOrderNumber);
            List<Integer> craftProcedureIds = relates.stream().map(WorkOrderProcedureRelationEntity::getCraftProcedureId).collect(Collectors.toList());
            if(CollUtil.isNotEmpty(craftProcedureIds)) {
                List<CraftProcedureEntity> craftProcedures = craftProcedureService.lambdaQuery()
                        .in(CraftProcedureEntity::getId, craftProcedureIds)
                        .eq(CraftProcedureEntity::getLineModelId, line.getModelId())
                        .list();
                return craftProcedures.stream().findAny().map(CraftProcedureEntity::getId).orElse(null);
            }
        }
        return null;
    }
}
