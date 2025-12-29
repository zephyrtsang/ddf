package com.yelink.dfs.service.impl.sys;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.sys.PermissionEnum;
import com.yelink.dfs.constant.system.SystemStatusEnum;
import com.yelink.dfs.entity.common.CommonState;
import com.yelink.dfs.entity.sys.BackupTableEntity;
import com.yelink.dfs.entity.sys.dto.VersionDTO;
import com.yelink.dfs.entity.user.SysPermissionEntity;
import com.yelink.dfs.mapper.sys.RunSqlMapper;
import com.yelink.dfs.mapper.sys.TableMapper;
import com.yelink.dfs.mapper.user.SysPermissionMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.sys.SysService;
import com.yelink.dfs.service.user.SysPermissionService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhuang
 * @Date 2021/4/25
 */
@Service
@AllArgsConstructor
@Slf4j
public class SysServiceImpl implements SysService {
    private SysPermissionMapper permissionMapper;
    private SqlSessionFactory sqlSessionFactory;
    private RunSqlMapper runSqlMapper;
    private WorkPropertise workPropertise;
    private DictService dictService;
    private TableMapper tableMapper;
    private SysPermissionService permissionService;
    private BusinessConfigValueService businessConfigValueService;

    private static final String OPEN = "open";
    private static final String CLOSE = "close";
    private static final String SYSTEM_STATUS_SETTING_MENU = "/system_settings/chang-system-status";
    private static final String SYSTEM_STATUS_SETTINGS = "chang.system.status:update";
    private static final String DELETE = "chang.system.status:delete";
    private static final List<String> EXCEPT_TABLE =
            new ArrayList<>(Arrays.asList("flyway_schema_history",
                    "sys_users", "sys_roles", "sys_permissions",
                    "sys_user_role", "sys_role_permission", "sys_department"));

    /*@Override
    public boolean frpcState() throws Exception {
        String[] cmds = {"/bin/sh", "-c", "docker ps |grep frpc"};
        Process pro = Runtime.getRuntime().exec(cmds);
        pro.waitFor();
        InputStream in = pro.getInputStream();
        BufferedReader read = new BufferedReader(new InputStreamReader(in));
        boolean running = false;
        while (StringUtils.isNotBlank(read.readLine())) {
            running = true;
        }
        return running;
    }*/

    /*@Override
    public void switchRemote(String operation) throws Exception {
        String[] cmds;
        if (OPEN.equals(operation)) {
            cmds = new String[]{"/bin/sh", "-c", "docker start frpc"};
        } else if (CLOSE.equals(operation)) {
            cmds = new String[]{"/bin/sh", "-c", "docker stop frpc"};
        } else {
            throw new ResponseException(RespCodeEnum.FRPC_PARAM_ERROR);
        }
        Process pro = Runtime.getRuntime().exec(cmds);
        pro.waitFor();
        InputStream in = pro.getInputStream();
        BufferedReader read = new BufferedReader(new InputStreamReader(in));
        String line;
        while (StringUtils.isNotBlank(line = read.readLine())) {
            log.info("执行{} frpc返回：{}", operation, line);
        }
    }*/

    @Override
    public String dfsVersion() {
        return this.serviceVersion("dfs");
    }

    @Override
    public String amsVersion() {
        return this.serviceVersion("ams");
    }

    /**
     * 根据服务镜像名称获取版本号
     *
     * @param imageName
     * @return
     */
    @Override
    public String serviceVersion(String imageName) {
        //awk关键字过滤 第二列以“dfs:”开头的内容，并输出第二列
        String[] cmds = {"/bin/sh", "-c", "docker ps |awk '$2 ~ /" + imageName + ":/ {print $2}'"};
        try {
            Process pro = Runtime.getRuntime().exec(cmds);
            pro.waitFor();
            InputStream in = pro.getInputStream();
            BufferedReader read = new BufferedReader(new InputStreamReader(in));
            List<String> lines = read.lines().collect(Collectors.toList());
            read.close();
            for (String line : lines) {
                // dfs特殊处理
                if ("dfs".equals(imageName) && line.contains("fastdfs")) {
                    continue;
                }
                return line.substring(line.indexOf(imageName + ":")).replace(imageName + ":", "");
            }
        } catch (Exception e) {
            log.error("获取" + imageName + "版本号失败", e);
        }
        return null;
    }

    /**
     * 获取所有配置的服务版本
     *
     * @return
     */
    @Override
    public List<VersionDTO> configServiceVersion() {
        String value = businessConfigValueService.getValue(ConfigConstant.SERVICE_VERSION);
        List<VersionDTO> versions = JacksonUtil.parseArray(value, VersionDTO.class);
        for (VersionDTO v : versions) {
            v.setVersion(serviceVersion(v.getImageName()));
        }
        return versions;
    }

    @Override
    public void updateSysState(Boolean state) {
        //如果状态为运营状态 删除对应的菜单以及按钮
        if (state) {
            List<String> pathList = new ArrayList<>();
            pathList.add(SYSTEM_STATUS_SETTING_MENU);
            pathList.add(SYSTEM_STATUS_SETTINGS);
            pathList.add(DELETE);
            permissionService.lambdaUpdate().in(SysPermissionEntity::getPath, pathList).remove();
        }
    }

    /*@Override
    public void dfsRevert(String username) {
        boolean hasPermission = false;
        List<SysPermissionEntity> list = permissionMapper.getPermissionListByUsername(username, 1, null);
        // 判断用户是否有一键还原权限
        for (SysPermissionEntity sysPermissionEntity : list) {
            hasPermission = sysPermissionEntity.getName().contains(Constant.ONE_CLICK_RECOVERY);
            if (hasPermission) {
                break;
            }
        }
        if (hasPermission) {
            log.info("开始清空表...");
            long startTruncateTime = System.currentTimeMillis();
            //执行删除所有表数据sql
            List<String> tables = runSqlMapper.truncateAllTable(workPropertise.getReTableSchema());
            //过滤掉flyway表，该表不清空
            tables = tables.stream().filter(o -> !EXCEPT_TABLE.contains(o)).collect(Collectors.toList());
            List sqlList = new ArrayList();
            for (String table : tables) {
                sqlList.add("TRUNCATE TABLE " + table + ";");
            }

            runSqlMapper.runSqlBySqlList(sqlList);
            long endTruncateTime = System.currentTimeMillis();
            log.info("清空表结束，用时: " + (endTruncateTime - startTruncateTime) / 1000 + "s");

            //执行还原sql脚本
            try {
                log.info("开始还原表数据...");
                long startTime = System.currentTimeMillis();
                runSqlBySpringUtils("db/migration/script/1.8.11.2_recovery.sql");
                //runSqlByReadFileContent("src/main/resources/db/migration/script/1.8.11.2_recovery.sql");
                long endTime = System.currentTimeMillis();
                log.info("还原表数据结束，用时: " + (endTime - startTime) / 1000 + "s");
            } catch (Exception e) {
                log.error("执行还原sql脚本异常:", e);
            }
        }
    }*/

    @Override
    public BackupTableEntity getBackupTable() {
        // 从字典表获取需要额外配置（仅备份表结构）的表
        List<String> backupTableList = dictService.getBackupTableList();
        String tableSchema = workPropertise.getTableSchema();
        List<String> structureList = tableMapper.getOnlyBackupStructureTable(backupTableList, tableSchema);
        List<String> dataAndStructureList = tableMapper.getBackupDataStructureTable(backupTableList, tableSchema);
        return BackupTableEntity.builder().onlyStructure(structureList).dataStructure(dataAndStructureList).build();
    }

    /**
     * 读取文件多行内容到SQL中执行
     *
     * @param sqlPath SQL文件的路径
     */
    /*public void runSqlByReadFileContent(String sqlPath) throws Exception {
        try {

            String sqlStr = readFileByLines(sqlPath);
            // System.out.println("获得的文本：" + sqlStr);
            if (sqlStr.length() > 0) {
                // 运行sql脚本
                runSqlMapper.runSqlBySqlStr(sqlStr);
            }
        } catch (Exception e) {
            log.error("", e);
        }
    }*/

    /**
     * 以行为单位读取文件，常用于读面向行的格式化文件
     */
    /*private String readFileByLines(String filePath) throws Exception {
        StringBuffer str = new StringBuffer();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(filePath), "UTF-8"));
            String tempString = null;
            int line = 1;
            // 一次读入一行，直到读入null为文件结束
            while ((tempString = reader.readLine()) != null) {
                // 显示行号
                // System.out.println("line " + line + ": " + tempString);
                str = str.append(" " + tempString);
                line++;
            }
            reader.close();
        } catch (IOException e) {
            log.error("", e);
        } finally {
            IOUtils.closeQuietly(reader);
        }
        return str.toString();
    }*/


    /**
     * 单行执行sql
     *
     * @param sqlPath
     */
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void runSqlBySpringUtils(String sqlPath) {
        try {
            SqlSession sqlSession = sqlSessionFactory.openSession();
            Connection conn = sqlSession.getConnection();
            Resource rc = new ClassPathResource(sqlPath);
            EncodedResource er = new EncodedResource(rc, "UTF-8");
            ScriptUtils.executeSqlScript(conn, er);
        } catch (Exception e) {
            log.error("", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonState getStatus() {
        DictEntity dict;
        try {
            dict = getOriginStatus();
        } catch (ResponseException e) {
            dict = initStatus();
        }
        SystemStatusEnum statusEnum = SystemStatusEnum.getByCode(Integer.valueOf(dict.getValue()));
        return CommonState.builder().code(statusEnum.getCode()).name(statusEnum.getName()).build();
    }

    private DictEntity getOriginStatus() {
        List<DictEntity> dictList = dictService.listByType(Constant.SYSTEM_STATUS);
        if (!CollectionUtils.isEmpty(dictList) && dictList.size() == 1) {
            DictEntity dict = dictList.get(0);
            if (StringUtils.isNumeric(dict.getValue())) {
                // 这步只是校验有没有这个值
                SystemStatusEnum.getByCode(Integer.valueOf(dict.getValue()));
                return dict;
            }
        }
        throw new ResponseException("找不到原始的状态或配置错误");
    }

    private DictEntity initStatus() {
        // 删除旧的
        dictService.remove(Wrappers.lambdaUpdate(DictEntity.class).eq(DictEntity::getType, Constant.SYSTEM_STATUS));
        DictEntity dict = DictEntity.builder().name("系统运行状态").type(Constant.SYSTEM_STATUS).value(SystemStatusEnum.TRY_OPERATION.getCode().toString()).build();
        // 初始化插入一条
        dictService.save(dict);
        // 该状态下数据的一致性
        permissionService.changeEnable(PermissionEnum.DATA_CLEAN.getName(), true);
        return dict;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void statusChange() {
        DictEntity origin = getOriginStatus();
        String formalStatus = SystemStatusEnum.FORMAL_OPERATION.getCode().toString();
        if (formalStatus.equals(origin.getValue())) {
            throw new ResponseException("当前已是运行状态");
        }
        origin.setValue(formalStatus);
        dictService.updateById(origin);
        // 变更该状态下，数据的一致性
        permissionService.changeEnable(PermissionEnum.DATA_CLEAN.getName(), false);
    }
}
