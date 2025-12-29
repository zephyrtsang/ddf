package com.yelink.dfs.service.common;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v1.common.dto.OperationLogExportDTO;
import com.yelink.dfs.open.v1.common.dto.OperationLogPageDTO;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;

import java.util.List;
import java.util.Map;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface OperationLogService extends IService<OperationLogEntity> {

    /**
     * 处理日志
     *
     * @param joinPoint
     * @param keys
     * @param remoteIp
     * @param requestUri
     */
    void dealLog(JoinPoint joinPoint, Object keys, String remoteIp, String requestUri);

    /**
     * 处理异常日志
     *
     * @param joinPoint
     * @param e
     * @param remoteIp
     * @param requestUri
     * @param ua
     */
    void dealExceptionLog(JoinPoint joinPoint, Throwable e, String remoteIp, String requestUri, String ua);

    /**
     * 操作日志列表
     *
     * @param dto
     * @return
     */
    Page<OperationLogEntity> logList(OperationLogPageDTO dto);

    /**
     * 处理登录请求日志,登录用spring security 框架，做拦截获取入参出参
     *
     * @param requestJson
     * @param respJson
     * @param remoteIp
     * @param ua
     * @param requestUri
     */
    void dealLoginLog(String requestJson, String respJson, String remoteIp, String requestUri, String ua, String username);

    /**
     * 获取参数
     *
     * @param joinPoint
     * @return
     * @throws Exception
     */
    Map<String, Object> getReqParamMap(JoinPoint joinPoint) throws Exception;

    /**
     * 日志前置处理
     *
     * @param joinPoint
     * @param logEntity
     * @return
     * @throws Exception
     */
    Object beforeProceed(ProceedingJoinPoint joinPoint, OperationLogEntity logEntity) throws Exception;

    /**
     * 日志后置处理
     *
     * @param logEntity
     * @param oldValue
     * @param proceed
     */
    void afterProceed(OperationLogEntity logEntity, Object oldValue, Object proceed);

    /**
     * 日志导出异步
     *
     * @param dto
     * @param username
     * @return
     */
    Long exportTask(OperationLogPageDTO dto, String username);

    /**
     * 分页查询当前导出任务列表
     *
     * @param current
     * @param size
     * @return
     */
    IPage<ExcelTask> taskPage(Integer current, Integer size);

    /**
     * 查询 导出进度
     *
     * @param taskId
     * @return
     */
    ExcelTask taskById(Long taskId);

    /**
     * convert导出数据
     *
     * @param records
     * @return
     */
    List<OperationLogExportDTO> convertToOperationLogExportDTO(List<OperationLogEntity> records);

    /**
     * 手动插入
     * @param logEntity
     */
    void manualInsert(OperationLogEntity logEntity);

    /**
     * 手动生成，用于异步的场景
     * @return 日志
     */
    OperationLogEntity manualBuild();
}
