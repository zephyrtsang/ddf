package com.yelink.dfs.service.model.excel;

import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.model.vo.ExportTeamVO;
import com.yelink.dfs.entity.model.vo.LogTeamVO;
import com.yelink.dfs.service.excel.excel.BaseExcelImportDTO;
import com.yelink.dfs.service.user.SysTeamService;
import com.yelink.dfscommon.constant.WhetherEnum;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author idea
 */
@Component
public class ExcelTeamServiceImpl implements ModelExcelService {
    @Resource
    private SysTeamService teamService;

    @Override
    public String sheetName() {
        return "班组";
    }

    @Override
    public int prior() {
        return 6;
    }

    @Override
    public int sort() {
        return 90;
    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        return teamService.importData(file);
    }


    @Override
    public List<?> exportList() {
        List<SysTeamEntity> teams = teamService.list();
        teamService.showName(teams);
        return teams.stream().map(team -> {
            ExportTeamVO r = JacksonUtil.convertObject(team, ExportTeamVO.class);
            r.setIsSchemeStr(WhetherEnum.getNameByCode(team.getIsScheme()));
            return r;
        }).collect(Collectors.toList());

    }

    @Override
    public Class<?> exportClass() {
        return ExportTeamVO.class;
    }

    @Override
    public Class<? extends BaseExcelImportDTO> logClass() {
        return LogTeamVO.class;
    }
}
