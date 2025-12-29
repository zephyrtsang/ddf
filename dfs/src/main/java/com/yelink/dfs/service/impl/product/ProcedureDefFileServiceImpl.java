package com.yelink.dfs.service.impl.product;

import com.yelink.dfs.entity.product.ProcedureDefFileEntity;
import com.yelink.dfs.mapper.product.ProcedureDefFileMapper;
import com.yelink.dfs.service.product.ProcedureDefFileService;
import com.yelink.dfs.service.user.SysUserService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class ProcedureDefFileServiceImpl extends BaseProcedureDefServiceImpl<ProcedureDefFileMapper, ProcedureDefFileEntity> implements ProcedureDefFileService {

    @Resource
    private SysUserService userService;
    @Override
    public List<ProcedureDefFileEntity> listByProcedure(String procedureCode) {
        List<ProcedureDefFileEntity> files = super.listByProcedure(procedureCode);
        List<String> usernames = Stream.concat(
                files.stream().map(ProcedureDefFileEntity::getCreateBy),
                files.stream().map(ProcedureDefFileEntity::getEditor)
        ).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(usernames);
        files.forEach(file -> {
            file.setCreateByName(userNameNickMap.get(file.getCreateBy()));
            file.setEditorName(userNameNickMap.get(file.getEditor()));
        });
        return files;
    }
}
