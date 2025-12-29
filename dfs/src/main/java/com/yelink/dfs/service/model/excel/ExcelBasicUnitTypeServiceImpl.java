package com.yelink.dfs.service.model.excel;

import cn.hutool.core.util.RandomUtil;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.model.dto.ExcelBasicUnitTypeDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportBasicTypeVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.TeamTypeDefService;
import com.yelink.dfscommon.constant.ModelEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.TeamTypeDefEntity;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.ValidateUtil;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 生产基本单元（生产资源）类型 模块
 * @author idea
 */
@Component
public class ExcelBasicUnitTypeServiceImpl implements ModelExcelService {
    @Resource
    private ModelService modelService;
    @Resource
    private TeamTypeDefService teamTypeDefService;
    @Resource
    private SysTeamService teamService;
    @Resource
    private UserAuthenService userAuthenService;

    @Override
    public String sheetName() {
        return "生产资源类型";
    }

    @Override
    public int prior() {
        return 3;
    }

    @Override
    public int sort() {
        return 3;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            List<ExcelBasicUnitTypeDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelBasicUnitTypeDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            Date now = new Date();
            for (int i = 0; i < excels.size(); i++) {
                ExcelBasicUnitTypeDTO dto = excels.get(i);
                try {
                    if(StringUtils.isBlank(dto.getType())) {
                        throw new ResponseException("生产资源类型为空");
                    }
                    WorkCenterTypeEnum workCenterType = WorkCenterTypeEnum.getByName(dto.getType());
                    if(workCenterType == null) {
                        throw new ResponseException("生产资源类型有误");
                    }
                    if(StringUtils.isBlank(dto.getName())) {
                        throw new ResponseException("生产基本单元类型名称为空");
                    }
                    // 编码允许为空，为空则系统自动生产编码
                    if (StringUtils.isBlank(dto.getCode())) {
                        dto.setCode(RandomUtil.randomString(10));
                    }
                    switch (workCenterType) {
                        case DEVICE:
                            ModelEntity deviceModel = JacksonUtil.convertObject(dto, ModelEntity.class);
                            deviceModel.setType(ModelEnum.DEVICE.getType());
                            modelService.add(deviceModel);
                            break;
                        case LINE:
                            ModelEntity lineModel = JacksonUtil.convertObject(dto, ModelEntity.class);
                            lineModel.setType(ModelEnum.LINE.getType());
                            modelService.add(lineModel);
                            break;
                        case TEAM:
                            TeamTypeDefEntity teamType = TeamTypeDefEntity.builder()
                                    .typeDefName(dto.getName())
                                    .createBy(userAuthenService.getUsername())
                                    .createTime(now)
                                    .build();
                            ValidateUtil.valid(teamType, null);
                            teamService.addTeamType(teamType);
                            break;
                        default:
                            throw new ResponseException("该生产资源类型不支持");
                    }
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


    @Override
    public List<?> exportList() {
        List<ModelEntity> lineModel = modelService.getListByType(ModelEnum.LINE);
        List<ModelEntity> deviceModel = modelService.getListByType(ModelEnum.DEVICE);
        List<TeamTypeDefEntity> types = teamTypeDefService.list();
        return Stream.of(
                lineModel.stream().map(e -> ExportBasicTypeVO.builder().name(e.getName()).code(e.getCode()).type(WorkCenterTypeEnum.LINE.getName()).build()),
                deviceModel.stream().map(e -> ExportBasicTypeVO.builder().name(e.getName()).code(e.getCode()).type(WorkCenterTypeEnum.DEVICE.getName()).build()),
                types.stream().map(e -> ExportBasicTypeVO.builder().name(e.getTypeDefName()).code(e.getTypeDefCode()).type(WorkCenterTypeEnum.TEAM.getName()).build())
        ).flatMap(s -> s).collect(Collectors.toList());
    }

    @Override
    public Class<?> exportClass() {
        return ExportBasicTypeVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return ExcelBasicUnitTypeDTO.class;
    }


    @Override
    @SuppressWarnings("unchecked")
    public List<?> exportTemplate() {
        List<ExportBasicTypeVO> origins = (List<ExportBasicTypeVO>)exportList();
        // 按类型分组，每组取第一个
        Map<String, List<ExportBasicTypeVO>> group = origins.stream().collect(Collectors.groupingBy(ExportBasicTypeVO::getType));
        return group.values().stream()
                .map(innerList -> innerList.stream().limit(1).collect(Collectors.toList()))
                .flatMap(Collection::stream).collect(Collectors.toList());
    }
}
