package com.yelink.dfs.service.stock;

import com.asyncexcel.core.model.ExcelTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfscommon.dto.dfs.DeliveryApplicationSelectDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @description:
 * @author: shuang
 * @time: 2022/2/24
 */
public interface DeliveryApplicationExtendService {

    /**
     * 查询销售出货单
     *
     * @return
     */
    Page<DeliveryApplicationEntity> getList(DeliveryApplicationSelectDTO dto);

    /**
     * 查询出货申请单（简单列表）
     *
     * @return
     */
    Page<DeliveryApplicationEntity> getSimpleList(DeliveryApplicationSelectDTO dto);

    /**
     * 销售出货单列表导出 - 自定义模板上传
     * 接收文件并清空名称为数据源sheet的内容
     *
     * @param file
     * @return
     */
    void uploadListExportTemplate(MultipartFile file, String username) throws IOException;

    /**
     * 创建列表导出任务
     *
     * @param orderSelectDTO
     * @param username
     * @return
     */
    Long exportTask(DeliveryApplicationSelectDTO orderSelectDTO, String username);

    /**
     * 销售出货列表导出 - 查询导出进度
     * @param taskId
     * @return
     */
    ExcelTask taskById(Long taskId);

    /**
     * 分页查询当前导出任务列表
     *
     * @param size
     * @param current
     * @return
     */
    IPage<ExcelTask> taskPage(Integer current, Integer size);
}
