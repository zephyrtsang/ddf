package com.yelink.dfs.service.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.user.dto.SysTeamPageDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchInsertDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchSyncDTO;
import com.yelink.dfs.open.v2.model.dto.TeamBatchUpdateDTO;
import com.yelink.dfs.open.v2.model.dto.TeamDetailQueryDTO;
import com.yelink.dfs.open.v2.model.dto.TeamQueryDTO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchDeleteResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchInsertResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamBatchUpdateResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamSyncResultVO;
import com.yelink.dfs.open.v2.model.vo.TeamVO;
import com.yelink.dfscommon.common.service.ImportDataService;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.entity.dfs.TeamTypeDefEntity;
import com.yelink.dfscommon.pojo.PageResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
public interface SysTeamService extends IService<SysTeamEntity>, ImportDataService {

    Page<SysTeamEntity> list(SysTeamPageDTO dto);

    boolean saveEntity(SysTeamEntity teamEntity);

    boolean deleteById(Integer id);

    void bind(Integer teamId, String userIds);

    List<SysUserEntity> getMemberList(Integer id);

    /**
     *
     * @param teamType 班组类型
     * @param isMaintain 是否支持维修
     * @return
     */
    List<SysTeamEntity> getList(Integer teamType, Integer isMaintain);

    List<WorkOrderTeamEntity> getPersonnelList(String teamIds, String userIds, String leaderIds, String orderNumber, Boolean isOperation);

    void updateEntity(SysTeamEntity teamEntity);

    List<WorkOrderTeamEntity> getDefaultPersonnelList(String teamIds);

    /**
     * 根据名字获取班组
     *
     * @param teamName
     * @return
     */
    SysTeamEntity getTeamByName(String teamName);

    List<SysUserEntity> getMemberByTeams(List<Integer> teamIds);
    /**
     * 设置名称
     */
    void showName(List<SysTeamEntity> records);

    SysTeamEntity detailById(Integer id);


    SysTeamEntity getTeamByCode(String resourceTeamCode);

    /**
     * 获取id：名称 的Map
     * @param teamIds id集合
     * @return id：名称 的Map
     */
    Map<Integer, String> getIdNameMap(Collection<Integer> teamIds);

    /**
     * 新增班组类型定义
     *
     * @param
     * @return
     */
    void addTeamType(TeamTypeDefEntity teamTypeDefEntity);

    Page<TeamTypeDefEntity> getTeamTypeList(String typeDefName, Integer current, Integer size);

    /**
     * 更新班组类型定义
     *
     * @param
     * @return
     */
    void updateTeamType(TeamTypeDefEntity entity);

    void deleteTeamType(Integer id);

    TeamTypeDefEntity getTeamTypeDetail(Integer id);

    /**
     * 获取工作中心下的班组列表
     * @param workCenterId
     * @return
     */
    List<SysTeamEntity> listByWorkCenter(Integer workCenterId);

    /**
     * 导入班组类型
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importTypeData(MultipartFile file);

    /**
     * 导入
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importData(MultipartFile file);



    /**
     * 批量新增班组（使用包装DTO）
     * 注意：已存在的班组编号会返回失败信息
     *
     * @param dto 包含班组列表的新增DTO
     * @return 批量新增结果，包含成功和失败的详细信息
     */
    TeamBatchInsertResultVO batchInsertTeams(TeamBatchInsertDTO dto);

    /**
     * 批量更新班组（使用包装DTO）
     * 注意：只更新已存在的班组，不存在的班组会返回失败信息
     *
     * @param dto 包含班组列表的更新DTO
     * @return 批量更新结果，包含成功和失败的详细信息
     */
    TeamBatchUpdateResultVO batchUpdateTeams(TeamBatchUpdateDTO dto);

    /**
     * 同步班组（使用包装DTO）
     * 注意：根据是否有ID自动判断新增或更新操作
     *
     * @param dto 包含班组列表的同步DTO
     * @return 同步结果，包含新增、更新和失败的详细信息
     */
    TeamSyncResultVO syncTeams(TeamBatchSyncDTO dto);

    /**
     * 批量删除班组V2（返回详细结果）
     * 注意：删除班组会进行完整的业务校验，使用班组编号作为删除条件
     *
     * @param teamCodes 班组编号列表
     * @return 批量删除结果，包含成功和失败的详细信息
     */
    TeamBatchDeleteResultVO batchDeleteTeamsV2(List<String> teamCodes);

    /**
     * 获取班组详情（使用DTO对象）
     * 支持通过班组编号或ID查询详情
     *
     * @param dto 班组详情查询DTO
     * @return 班组详情
     */
    TeamVO detail(TeamDetailQueryDTO dto);

    Page<TeamVO> getList2(TeamQueryDTO dto);
}
