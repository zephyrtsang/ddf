package com.yelink.dfs.service.sys;

import com.yelink.dfs.entity.common.CommonState;
import com.yelink.dfs.entity.sys.BackupTableEntity;
import com.yelink.dfs.entity.sys.dto.VersionDTO;

import java.util.List;

/**
 * TableService
 *
 * @author zhuang
 * @Date 2021-04-25
 */
public interface SysService {

    /**
     * 查看frpc状态
     *
     * @return
     * @throws Exception
     */
    //boolean frpcState() throws Exception;

    /**
     * 打开关闭frpc
     *
     * @param operation
     * @throws Exception
     */
    //void switchRemote(String operation) throws Exception;

    /**
     * 获取dfs版本
     *
     * @return
     * @throws Exception
     */
    String dfsVersion();

    /**
     * 根据服务镜像名称获取版本号
     * @param imageName
     * @return
     */
    String serviceVersion(String imageName);

    /**
     * 获取所有配置的服务版本
     * @return
     */
    List<VersionDTO> configServiceVersion();

    /**
     * 系统状态更改（true-运营  false-试运营）
     *
     * @param state
     */
    void updateSysState(Boolean state);

    /**
     * 系统数据一键还原
     *
     * @param username
     */
//    void dfsRevert(String username);

    /**
     * 获取dfs备份表
     *
     * @return
     */
    BackupTableEntity getBackupTable();

    /**
     * 获取系统状态
     * @return 标识
     */
    CommonState getStatus();

    /**
     * 系统状态变更： 试运行 -> 正式运行
     */
    void statusChange();

    String amsVersion();
    void runSqlBySpringUtils(String sqlPath);
}
