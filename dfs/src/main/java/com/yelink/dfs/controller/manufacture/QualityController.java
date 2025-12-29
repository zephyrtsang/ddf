package com.yelink.dfs.controller.manufacture;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.quality.QualityEntity;
import com.yelink.dfs.service.quality.QualityService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author yejiarun
 * @date 2021/3/10 17:04
 */

@RestController
@RequestMapping("/quality")
@AllArgsConstructor
public class QualityController {

    private QualityService qualityService;

    /**
     * 查询不合格量
     *
     * @param
     * @return
     */
    @GetMapping("/list")
    public ResponseData listByFid(@RequestParam(value = "current", defaultValue = "1") Integer current,
                                  @RequestParam(value = "size", defaultValue = "10") Integer size,
                                  @RequestParam(value = "workOrder", required = false) String workOrder) {
        Page<QualityEntity> page = qualityService.selectList(current, size, workOrder);
        return ResponseData.success(page);
    }

    /**
     * 获取详细信息
     *
     * @param
     * @return
     */
    @GetMapping("/detail/{id}")
    public ResponseData getById(@PathVariable(value = "id") Integer id) {
        QualityEntity entity = qualityService.getEntityById(id);
        return ResponseData.success(entity);
    }


    /**
     * 查询工单列表
     *
     * @param
     * @return
     */
    @GetMapping("/order/list")
    public ResponseData getWorkOrderList() {
        List<WorkOrderEntity> list = qualityService.getWorkOrderList();
        return ResponseData.success(list);
    }

}
