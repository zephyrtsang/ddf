package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.dto.TargetDiagramDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zhengfu
 * @Date 2020-12-03 11:14
 */
public interface GridService extends IService<GridEntity> {

    /**
     * 分页条件、模糊查询本厂区下的车间列表
     *
     * @param aid         厂区ID
     * @param gcode       车间编码
     * @param gname       车间名称
     * @param currentPage
     * @param pageSize
     * @return
     */
    Page<GridEntity> list(Integer aid, String gcode, String gname, Integer currentPage, Integer
            pageSize, List<String> gcodes, List<String> gnames);

    /**
     * 查询厂区下所属车间
     *
     * @param aid
     * @return
     */
    List<GridEntity> getAlllistByAid(Integer aid);

    /**
     * 查询厂区下车间列表
     *
     * @param aid
     * @param currentPage
     * @param pageSize
     * @return
     */
    Page<GridEntity> gridByAid(Integer aid, Integer currentPage, Integer pageSize);

    /**
     * 查询车间详情
     *
     * @param id
     * @return
     */
    GridEntity getDetailById(Integer id);

    /**
     * 删除车间
     *
     * @param id
     * @param username
     * @return
     */
    GridEntity deleteGrid(Integer id, String username);

    /**
     * 新增车间
     *
     * @param gridEntity
     */
    void add(GridEntity gridEntity);

    /**
     * 修改车间信息
     *
     * @param gridEntity
     */
    void edit(GridEntity gridEntity);

    /**
     * 获取某个车间指标的记录
     *
     * @param
     * @return
     */
    List<TargetDiagramDTO> getTargetDiagram(Integer gridId, Integer modelId);

    /**
     * 通过code获取车间信息
     *
     * @param gridCode
     * @return
     */
    GridEntity getDetailByCode(String gridCode);

    /**
     * 获取产线和车间的实例(给Pad用的)
     *
     * @param
     * @return
     */
    List<InstanceDTO> getLineAndGridInstanceList();

    /**
     * 查询所有车间及其产线
     *
     * @return
     */
    List<GridEntity> getGridWithLines();

    /**
     * 获取 车间id-车间名称 Map
     * @param ids id集合
     * @return Map
     */
    Map<Integer, String> getIdNameMap(Collection<Integer> ids);
    Map<Integer, GridEntity> getIdMap(Collection<Integer> ids);
    /**
     * 导入
     * @param file 文件
     * @return 日志
     */
    ExcelLogVO importData(MultipartFile file);

    /**
     * 获取 <工单号, 车间> 映射
     * @param workOrders 工单列表
     * @return 映射
     */
    Map<String, GridEntity> getWorkOrderNumberGridMap(Collection<WorkOrderEntity> workOrders);
    Map<Integer, GridEntity> getLindIdGridMap(Collection<Integer> lineIds);

    /**
     * 获取 车间编码-车间名称 Map
     * @param gcodes 车间编码集合
     * @return Map
     */
    Map<String, GridEntity> getGcodeNameMap(Collection<String> gcodes);
}
