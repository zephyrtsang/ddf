package com.yelink.dfs.controller.manufacture;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.manufacture.WeighingEntity;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.service.manufacture.WeighingService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Optional;

/**
 * @Description: 称重管理接口
 * @Author: yejiarun
 * @Date: 2020/12/07
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/weighings")
public class WeighingController extends BaseController {

    private WeighingService weighingService;

    /**
     * @param batchNumber 批次编号
     * @param carNum      车牌号
     * @param driverName  司机姓名
     * @param current     当前页
     * @param size        分页大小
     * @return
     */
    @GetMapping("/list")
    public ResponseData list(@RequestParam(value = "batchNumber", required = false) String batchNumber,
                             @RequestParam(value = "carNum", required = false) String carNum,
                             @RequestParam(value = "carNum", required = false) String driverName,
                             @RequestParam(value = "start", required = false) Long start,
                             @RequestParam(value = "end", required = false) Long end,
                             @RequestParam(value = "current", defaultValue = "1") Integer current,
                             @RequestParam(value = "size", defaultValue = "10") Integer size) {
        Page<WeighingEntity> list = weighingService.list(batchNumber, carNum, driverName, start, end, current, size);
        return success(list);
    }

    /**
     * 通过Id查询详细信息
     *
     * @param id
     * @return
     */
    @GetMapping("/select/{id}")
    public ResponseData selectById(@PathVariable Integer id) {
        WeighingEntity entity = weighingService.getById(id);
        if (entity == null) {
            return fail(RespCodeEnum.WEIGHING_FAIL2SEL);
        }
        return success(entity);
    }

    /**
     * 添加信息
     *
     * @param entity
     * @return
     */
    @PostMapping("/insert")
    public ResponseData add(@RequestBody WeighingEntity entity) {
        String username = getUsername();
        MyAuthenticationUserDetail userInfo = getUserInfo();
        entity.setCreateBy(username);
        entity.setUpdateBy(username);
        entity.setRecorder(userInfo.getNickname());
        entity.setCreateTime(DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT));
        entity.setUpdateTime(entity.getCreateTime());
        boolean save = weighingService.save(entity);
        if (save) {
            return success();
        } else {
            return fail(RespCodeEnum.WEIGHING_FAIL2ADD);
        }

    }

    /**
     * 修改信息
     *
     * @param entity
     * @return
     */
    @PutMapping("/update")
    public ResponseData update(@RequestBody WeighingEntity entity) {
        Optional.ofNullable(entity.getWeighingId()).orElseThrow(() -> new ParamException("ID不能为空"));

        entity.setUpdateBy(getUsername());
        entity.setUpdateTime(DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT));
        boolean update = weighingService.updateById(entity);
        if (update) {
            return success();
        } else {
            return fail(RespCodeEnum.WEIGHING_FAIL2UP);
        }
    }

    /**
     * 通过Id删除信息
     *
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public ResponseData delete(@PathVariable Integer id) {
        boolean remove = weighingService.removeById(id);
        if (remove) {
            return success();
        } else {
            return fail(RespCodeEnum.WEIGHING_FAIL2DEL);
        }
    }

    /**
     * 通过运单号删除信息
     *
     * @param trackNum
     * @return
     */
    @DeleteMapping("/delete/trackNum/{trackNum}")
    public ResponseData deleteByTrackNum(@PathVariable String trackNum) {
        QueryWrapper<WeighingEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(WeighingEntity::getTrackingNumber, trackNum);
        boolean remove = weighingService.remove(wrapper);
        if (remove) {
            return success();
        } else {
            return fail(RespCodeEnum.WEIGHING_FAIL2DEL);
        }
    }
    @DeleteMapping("/delete/trackNum")
    public ResponseData deleteByTrackNum2(@RequestParam String trackNum) {
        return deleteByTrackNum(trackNum);
    }

}
