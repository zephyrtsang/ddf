package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportTeamTypeVO;
import com.yelink.dfs.entity.model.vo.LogTeamTypeVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfs.service.user.TeamTypeDefService;
import com.yelink.dfscommon.entity.dfs.TeamTypeDefEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 班组类型导入模块 已废弃
 * @author idea
 */
@Component
@Deprecated
public class ExcelTeamTypeServiceImpl implements ModelExcelService {
    @Resource
    private SysTeamService teamService;
    @Resource
    private TeamTypeDefService teamTypeDefService;


    @Override
    public String sheetName() {
        return "班组类型";
    }

    @Override
    public int prior() {
        return 3;
    }

    @Override
    public int sort() {
        return 50;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return teamService.importTypeData(file);
    }


    @Override
    public List<?> exportList() {
        List<TeamTypeDefEntity> types = teamTypeDefService.list();
        return JacksonUtil.convertArray(types, exportClass());
    }

    @Override
    public Class<?> exportClass() {
        return ExportTeamTypeVO.class;
    }
    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogTeamTypeVO.class;
    }
}
