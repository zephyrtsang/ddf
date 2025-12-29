package com.yelink.dfs.service.statement;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.constant.statement.ReportDefaultTemplateEnum;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.entity.statement.ManageReportEntity;
import com.yelink.dfs.entity.statement.ManageReportTaskEntity;
import com.yelink.dfs.entity.statement.dto.DataSourceTypeConfigDTO;
import com.yelink.dfs.entity.statement.dto.ManageReportSelectDTO;
import com.yelink.dfs.entity.statement.dto.ReportDownloadFilterFieldDTO;
import com.yelink.dfs.entity.statement.dto.TaskResultSelectDTO;
import com.yelink.dfs.entity.statement.dto.TaskSelectDTO;
import com.yelink.dfs.entity.statement.vo.TaskExecuteResultVO;
import com.yelink.dfs.open.v1.statement.dto.AddDefaultReportSourceDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * 报表管理(DfsManageReport)表服务接口
 *
 * @author makejava
 * @since 2023-07-04 10:39:42
 */
public interface ManageReportService extends IService<ManageReportEntity> {

    /**
     * 相当于点应用按钮,把默认模板文件上传,得到templateId,方便后续操作
     *
     * @param defaultTemplate
     * @return
     */
    ModelUploadFileEntity applyInnerDefaultTemplate(ReportDefaultTemplateEnum defaultTemplate);

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    Page<ManageReportEntity> pageReport(ManageReportSelectDTO selectDTO);

    /**
     * 列表
     * data_source_config字段数据量大,不显示data_source_config字段
     */
    List<ManageReportEntity> listManageReport(Collection<Integer> reportIds, Collection<Integer> notReportIds);

    /**
     * 设置状态名称和模板名称
     */
    void setStateNameForList(List<ManageReportEntity> records);

    /**
     * 详情
     */
    ManageReportEntity detail(Integer reportId);

    /**
     * 查询全部数据源可以配置的筛选字段
     *
     * @return
     */
    @Deprecated
    List<DataSourceTypeConfigDTO> getDataSourceConfig(String model);

    /**
     * 查询全部数据源可以配置的筛选字段
     */
    List<DataSourceTypeConfigDTO> getDataSourceConfigV2(String model);

    /**
     * 将数据源的配置装换成前端能够识别的字符串
     */
    String getDataSourceConfig(List<DataSourceTypeConfigDTO> dataSourceConfigs, String sourceCode);

    /**
     * 新增
     *
     * @param manageReport
     * @return
     */
    @Deprecated
    ManageReportEntity addReport(ManageReportEntity manageReport);

    /**
     * 新增报表
     */
    ManageReportEntity addReportV2(ManageReportEntity manageReport);

    /**
     * 更新
     *
     * @param manageReport
     * @return
     */
    ManageReportEntity updateReport(ManageReportEntity manageReport);

    /**
     * 删除报表
     *
     * @param reportId
     */
    ManageReportEntity deleteReport(Integer reportId);

    /**
     * 修改状态
     *
     * @param reportId
     * @param state
     */
    ManageReportEntity updateReportState(Integer reportId, Integer state);

    /**
     * 获取报表管理的模板模板
     *
     * @param dataSources
     * @return
     */
    InputStream getDefaultTemplateInputStream(String dataSources);

    /**
     * 异步下载导出
     *
     * @param selectDTO
     * @return
     */
    long asyncDownloadExport(ReportDownloadFilterFieldDTO selectDTO);

    /**
     * 小程序下载导出
     */
    Long downloadExport(ReportDownloadFilterFieldDTO selectDTO);

    UploadEntity downloadFile(Integer taskId);

    /**
     * 报表定时任务：新建定时任务
     *
     * @param task
     * @return
     */
    ManageReportTaskEntity addReportTask(ManageReportTaskEntity task);

    /**
     * 报表定时任务：任务列表
     * 只能展示当前模块创建的,如果是报表中心,则查全部
     *
     * @param selectDTO
     * @return
     */
    Page<ManageReportTaskEntity> listReportTask(TaskSelectDTO selectDTO);

    /**
     * 报表定时任务：停止任务(改变状态)
     *
     * @param taskId
     * @param state
     */
    void updateTaskState(Integer taskId, Integer state);

    /**
     * 执行报表定时任务
     *
     * @param task
     * @param nowDate nowDate
     * @param preDate 防止任务执行时间不能精确到小时的误差,在这个时间范围内即可执行
     * @param afterDate 防止任务执行时间不能精确到小时的误差,在这个时间范围内即可执行
     */
    void executionManageReportTask(ManageReportTaskEntity task, Date nowDate, Date preDate, Date afterDate);

    /**
     * 报表定时任务：定时任务执行历史结果
     * 只能展示当前模块创建的,如果是报表中心,则查全部
     *
     * @param selectDTO
     * @return
     */
    Page<TaskExecuteResultVO> pageTaskExecuteResult(TaskResultSelectDTO selectDTO);

    /**
     * web、"报表中心"小程序-上传模板
     *      针对具体报表上传模板
     */
    ModelUploadFileEntity importReportTemplate(MultipartFile file, Integer reportId);

    /**
     * 删除模板
     */
    void deleteReportTemplate(Integer templateId);

    /**
     * 批量新增默认报表
     */
    void batchAddDefaultReport(List<AddDefaultReportSourceDTO> defaultReportSources);
}

