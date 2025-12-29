package com.yelink.dfs.service.impl.furnace;

import com.yelink.dfs.constant.furnace.FurnaceExportReportTypeEnum;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import com.yelink.dfs.entity.furnace.LaboratoryReportEntity;
import com.yelink.dfs.entity.furnace.LaboratoryReportSpecimenEntity;
import com.yelink.dfs.entity.furnace.RefiningFurnaceRecordEntity;
import com.yelink.dfs.entity.furnace.SecondaryMaterialEntity;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportDto;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.furnace.FurnaceExportService;
import com.yelink.dfs.service.furnace.FurnaceService;
import com.yelink.dfs.service.furnace.LaboratoryReportService;
import com.yelink.dfs.service.furnace.LaboratoryReportSpecimenService;
import com.yelink.dfs.service.furnace.RefiningFurnaceRecordService;
import com.yelink.dfs.service.furnace.SecondaryMaterialService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.CommonEnum;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2022/3/30 14:11
 */
@AllArgsConstructor
@Service
@Slf4j
public class FurnaceExportServiceImpl implements FurnaceExportService {
    private FacilitiesService facilitiesService;

    private SysUserService sysUserService;
    private MaterialService materialService;
    private WorkOrderService workOrderService;
    private LaboratoryReportService laboratoryReportService;
    private SecondaryMaterialService secondaryMaterialService;
    private RefiningFurnaceRecordService refiningFurnaceRecordService;
    private LaboratoryReportSpecimenService laboratoryReportSpecimenService;
    private FurnaceService furnaceService;


    @Override
    public void exportRefiningFurnace(String startTime, String endTime, HttpServletResponse response) throws IOException {
        //获取符合条件的炉次信息
        List<RefiningFurnaceRecordEntity> furnaceList = refiningFurnaceRecordService.getListByTime(startTime, endTime);
        List<List<String>> elementList = new ArrayList<>();
        //元素名称列表
        List<String> names = laboratoryReportService.listElement();
        //组装excel表头
        List<String> title = getRefiningFurnaceExportTitle(names);
        List<List<String>> valueList = new ArrayList<>();
        elementList.add(title);
        if (CollectionUtils.isEmpty(furnaceList)) {
            ExcelUtil.exportWithContent(elementList, response);
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        //组装数据
        for (RefiningFurnaceRecordEntity entity : furnaceList) {
            List<String> tempList = new ArrayList<>();
            //本炉冶炼开始时间
            tempList.add(dateFormat.format(entity.getStartTime()));
            //本炉冶炼结束时间
            if (entity.getEndTime() != null) {
                tempList.add(dateFormat.format(entity.getEndTime()));
            } else {
                tempList.add("");
            }
            //本炉冶炼耗时
            if (entity.getCumulativeTime() != null) {
                tempList.add(DateUtil.longToStringDayHour(entity.getCumulativeTime()));
            } else {
                tempList.add("");
            }
            //炉次负责人名称
            String furnaceUsername = "";
            if (entity.getFurnaceUserId() != null) {
                SysUserEntity userEntity = sysUserService.selectById(entity.getFurnaceUserId());
                furnaceUsername = userEntity.getNickname();
            }
            tempList.add(furnaceUsername);
            //工位名称
            String fname = "";
            if (entity.getRefiningFurnaceFid() != null) {
                FacilitiesEntity facilitiesEntity = facilitiesService.getById(entity.getRefiningFurnaceFid());
                fname = facilitiesEntity == null ? "" : facilitiesEntity.getFname();
            }
            tempList.add(fname);
            //工单名称
            String workOrderNumber = entity.getWorkOrderNumber();
            tempList.add(workOrderNumber);
            WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
            //产品规格
            MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(workOrderEntity.getMaterialCode());
            tempList.add(materialEntity.getStandard());
            //炉次号
            tempList.add(entity.getFurnaceCode());
            //出钢量
            tempList.add(entity.getRefiningFurnaceTappingCapacityVal() != null ? entity.getRefiningFurnaceTappingCapacityVal().toString() : "");
            //样次以及对应的化验结果值

            // 找到炉次号对应的最新一次化验结果
            LaboratoryReportDto newestSpecimen = laboratoryReportService.getNewestSpecimen(entity.getFurnaceCode(), entity.getFid());
            if (newestSpecimen != null) {
                tempList.add(newestSpecimen.getSequence().toString());
                List<Map<String, Object>> valueMapList = newestSpecimen.getValueList();
                for (Map<String, Object> map : valueMapList) {
                    for (String name : names) {
                        tempList.add(map.get(name) == null ? "0.0" : map.get(name).toString());
                    }
                }
            } else {
                tempList.add("");
                names.forEach(o -> tempList.add("0.0"));
            }
            //找到对应的辅料以及结果
            List<SecondaryMaterialEntity> materialListByWorkOrder = secondaryMaterialService.getMaterialListByWorkOrder(entity.getWorkOrderNumber(), entity.getFid(), entity.getFurnaceCode(), null);
            if (!CollectionUtils.isEmpty(materialListByWorkOrder)) {
                for (SecondaryMaterialEntity secondaryMaterialEntity : materialListByWorkOrder) {
                    tempList.add(secondaryMaterialEntity.getMaterialCode());
                    tempList.add(secondaryMaterialEntity.getProposalVal() != null ? secondaryMaterialEntity.getProposalVal().toString() : "");
                    tempList.add(secondaryMaterialEntity.getRefiningFurnaceVal() != null ? secondaryMaterialEntity.getRefiningFurnaceVal().toString() : "");
                }
            }
            valueList.add(tempList);
        }
        elementList.addAll(valueList);
        ExcelUtil.exportWithContent(elementList, response);
    }

    @Override
    public List<CommonEnum> geProgramTypeList() {
        CommonEnum.CommonEnumBuilder builder = CommonEnum.builder();
        return Arrays.stream(FurnaceExportReportTypeEnum.values())
                .map(o -> builder.code(o.getExportType()).name(o.getTypeName()).build()).collect(Collectors.toList());
    }


    /**
     * 组装精炼炉导出的表头
     *
     * @return
     */
    private List<String> getRefiningFurnaceExportTitle(List<String> names) {
        List<String> title = new ArrayList<>();
        title.add("本炉作业开始时间");
        title.add("本炉作业结束时间");
        title.add("本炉作业耗时");
        title.add("精炼炉长");
        title.add("工位");
        title.add("工单号");
        title.add("产品规格mm");
        title.add("炉次号");
        title.add("出钢量t");
        title.add("样次");
        names.stream().map(o -> o + "%").forEachOrdered(title::add);
        title.add("钒铁编码");
        title.add("钒铁建议添加量kg");
        title.add("钒铁实际添加量kg");
        title.add("钒氮编码");
        title.add("钒氮建议添加量kg");
        title.add("钒氮实际添加量kg");
        title.add("硅铁编码");
        title.add("硅铁建议添加量kg");
        title.add("硅铁实际添加量kg");
        title.add("硅锰编码");
        title.add("硅锰建议添加量kg");
        title.add("硅锰实际添加量kg");
        title.add("锰铁编码");
        title.add("锰铁建议添加量kg");
        title.add("锰铁实际添加量kg");
        title.add("增碳剂编码");
        title.add("增碳剂建议添加量kg");
        title.add("增碳剂实际添加量kg");
        title.add("碳化硅编码");
        title.add("碳化硅建议添加量kg");
        title.add("碳化硅实际添加量kg");
        return title;
    }

    @Override
    public void exportElectricFurnace(String startTime, String endTime, Integer fid, HttpServletResponse response) throws IOException {
        //获取符合条件的炉次信息
        List<List<String>> elementList = new ArrayList<>();
        // excel表头
        List<String> names = laboratoryReportService.listElement();
        List<String> title = this.listExcelTitle(names);
        elementList.add(title);
        List<FurnaceEntity> furnaceEntities = furnaceService.getListByTime(startTime, endTime, fid);
        if (CollectionUtils.isEmpty(furnaceEntities)) {
            ExcelUtil.exportWithContent(elementList, response);
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATETIME_FORMAT);
        furnaceEntities.forEach(furnaceEntity -> {
            List<String> tempList = new ArrayList<>();
            //样品工位,炉次号，样次
            LaboratoryReportEntity laboratoryReportEntity = laboratoryReportService.getNewestReport(furnaceEntity.getFurnaceCode(), furnaceEntity.getFid());
            if (laboratoryReportEntity != null) {
                // 化验编号
                tempList.add(laboratoryReportEntity.getAffirmNumber());
            } else {
                tempList.add("");
            }
            // 创建时间
            if (furnaceEntity.getCreateTime() != null) {
                tempList.add(dateFormat.format(furnaceEntity.getCreateTime()));
            } else {
                tempList.add("");
            }
            //本炉次作业结束时间
            if (furnaceEntity.getEndTime() != null) {
                tempList.add(dateFormat.format(furnaceEntity.getEndTime()));
            } else {
                tempList.add("");
            }
            if (laboratoryReportEntity == null) {
                tempList.add("");
            } else {
                // 化验员
                LaboratoryReportSpecimenEntity laboratoryReportSpecimenEntity = laboratoryReportSpecimenService.get(laboratoryReportEntity.getAffirmNumber());
                if (laboratoryReportSpecimenEntity != null) {
                    tempList.add(sysUserService.getNicknameByUsername(laboratoryReportSpecimenEntity.getLaboratoryName()));
                } else {
                    tempList.add("");
                }
            }
            // 样品工位
            FacilitiesEntity facilitiesEntity = facilitiesService.getById(furnaceEntity.getFid());
            tempList.add(facilitiesEntity == null ? "" : facilitiesEntity.getFname());
            // 炉次号
            tempList.add(furnaceEntity.getFurnaceCode());
            LaboratoryReportDto newestSpecimen = laboratoryReportService.getNewestSpecimen(furnaceEntity.getFurnaceCode(), furnaceEntity.getFid());
            if (newestSpecimen != null) {
                tempList.add(newestSpecimen.getSequence().toString());
                List<Map<String, Object>> valueMapList = newestSpecimen.getValueList();
                for (Map<String, Object> map : valueMapList) {
                    for (String name : names) {
                        tempList.add(map.get(name) == null ? "0.0" : map.get(name).toString());
                    }
                }
            } else {
                tempList.add("");
                names.forEach(o -> tempList.add("0.0"));
            }
            elementList.add(tempList);
        });
        ExcelUtil.exportWithContent(elementList, response);
    }

    /**
     * 获取需要导出报表的第一行
     *
     * @return
     * @author huangxiaocheng
     */
    private List<String> listExcelTitle(List<String> names) {
        List<String> resultList = new ArrayList<>();
        resultList.add("化验编号");
        resultList.add("生成炉次号时间");
        resultList.add("本炉次作业结束时间");
        resultList.add("化验员");
        resultList.add("样品工位");
        resultList.add("炉次号");
        resultList.add("样次");
        names.stream().map(o -> o + "%").forEachOrdered(resultList::add);
        return resultList;
    }


}
