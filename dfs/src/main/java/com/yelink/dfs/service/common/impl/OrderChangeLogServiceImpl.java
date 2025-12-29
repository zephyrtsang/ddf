package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.OperationType;
import com.yelink.dfscommon.constant.dfs.order.WorkOrderStateEnum;
import com.yelink.dfs.entity.common.OrderChangeLogEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.target.record.ReportCountEntity;
import com.yelink.dfs.mapper.common.OrderChangeLogMapper;
import com.yelink.dfs.service.common.OrderChangeLog;
import com.yelink.dfs.service.common.OrderChangeLogService;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author Chensn
 * @Date 2022-07-07 16:23
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderChangeLogServiceImpl extends ServiceImpl<OrderChangeLogMapper, OrderChangeLogEntity> implements OrderChangeLogService {


    @Override
    public boolean saveOrderChangeLog(OperationLogEntity logEntity, Object oldValue, Object newValue, Object proceed) {
        //旧实体转为类 属性值
        Class<Object> oldClass = (Class<Object>) oldValue.getClass();
        //新实体转为类
        Class<Object> newClass = (Class<Object>) newValue.getClass();
        //获取实体类内属性列表(需要比较的两个对象，应该是类相同，或者对象内字段一致，不然比较无意义)
        //获得某个类的所有声明的字段，即包括public、private和proteced，但是不包括父类的申明字段
        Field[] oldFiles = oldClass.getDeclaredFields();
        //遍历属性-比较差异
        for (Field field : oldFiles) {
            //获取属性上自定义注解
            OrderChangeLog orderChangeLog = field.getAnnotation(OrderChangeLog.class);
            //属性上有注解，才需要进行比较
            if (orderChangeLog == null) {
                continue;
            }
            //获取属性的get方法名称
            String getMethodName = "get"
                    + field.getName().substring(0, 1).toUpperCase()
                    + field.getName().substring(1);
            try {
                //通过方法名称获取旧实体类对应方法
                Method oldMeth = oldClass.getMethod(getMethodName);
                //通过方法名称获取新实体类对应方法
                Method newMeth = newClass.getMethod(getMethodName);
                try {
                    //注解-属性名称
                    String title = orderChangeLog.title();
                    //对象-旧属性值
                    Object oldValObj = oldMeth.invoke(oldValue);
                    //对象-新属性值
                    Object newValObj = newMeth.invoke(newValue);
                    //新旧值比较
                    String oldVal;
                    String newVal;
                    if (oldValObj instanceof Date) {
                        oldVal = DateUtil.dateTimeStr((Date) oldValObj);
                        newVal = DateUtil.dateTimeStr((Date) newValObj);
                    } else {
                        oldVal = String.valueOf(oldValObj);
                        newVal = String.valueOf(newValObj);
                        // 空值处理
                        if (oldValObj == null) {
                            oldVal = "空";
                        }
                        if (newValObj == null) {
                            newVal = "空";
                        }
                    }


                    if (!oldVal.equals(newVal)) {
                        if (logEntity.getType().equals(OperationType.UPDATE)) {
                            String workOrderNumber = getOrderNumberFromProceed(proceed, logEntity);
                            OrderChangeLogEntity build = OrderChangeLogEntity.builder()
                                    .title(title)
                                    .orderNumber(workOrderNumber)
                                    .model(logEntity.getModule())
                                    .des("由 " + "\"" + oldVal + "\"" + "调整为 " + "\"" + newVal + "\"")
                                    .username(logEntity.getUsername())
                                    .nickname(logEntity.getNickname())
                                    .createTime(new Date())
                                    .build();
                            this.save(build);
                        }
                    }
                } catch (IllegalAccessException e) {
                    log.debug("private修饰的成员（变量和方法）,可以通过setAccessible（true）暴力获取");
                } catch (IllegalArgumentException e) {
                    log.debug("无法转换类型导致 java.lang.IllegalArgumentException（注意：反射获取或者修改一个变量的值时，编译器不会进行自动装/拆箱，所以int 和Integer需手动修改）");
                } catch (InvocationTargetException e) {
                    log.debug("由Method.invoke(obj, args...)方法抛出.当被调用的方法的内部抛出了异常而没有被捕获时，将由此异常接收");
                }
            } catch (NoSuchMethodException e) {
                log.debug("由getMethod(String name, Class<?>... parameterTypes)方法抛出.没有这个方法可显示调用");
            } catch (SecurityException e) {
                log.debug("安全异常");
            }
        }
        return true;
    }


    @Override
    public Page<OrderChangeLogEntity> changeLogList(String orderNum, String title, String module, Integer current, Integer size) {

        LambdaQueryWrapper<OrderChangeLogEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(orderNum), OrderChangeLogEntity::getOrderNumber, orderNum);
        queryWrapper.eq(StringUtils.isNotBlank(title), OrderChangeLogEntity::getTitle, title);
        queryWrapper.eq(StringUtils.isNotBlank(module), OrderChangeLogEntity::getModel, module);
        queryWrapper.orderByDesc(OrderChangeLogEntity::getId);
        Page<OrderChangeLogEntity> page = new Page<>();
        if (current == null || size == null) {
            List<OrderChangeLogEntity> list = this.list(queryWrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), queryWrapper);
        }
        return page;
    }

    @Override
    public void saveLineReportLog(OperationLogEntity logEntity, Object proceed) {
        String keyJsonString = JSON.toJSONString(proceed);
        JSONObject jsonObject = JSON.parseObject(keyJsonString).getJSONObject(ColumnUtil.getField(ResponseData::getData));
        ReportCountEntity reportCountEntity = jsonObject.toJavaObject(ReportCountEntity.class);
        String dateTimeStr = DateUtil.dateStr(reportCountEntity.getReportDate());
        OrderChangeLogEntity build = OrderChangeLogEntity.builder()
                .title(Constant.PRODUCTION_LINE_REPORT)
                .orderNumber(reportCountEntity.getWorkOrder())
                .model(logEntity.getModule())
                .des("完成数量: " + "\"" + reportCountEntity.getFinishCount()
                        + "\"" + "，不良数量: " + "\"" + reportCountEntity.getUnqualified()
                        + "，生产时间: " + dateTimeStr + "\"")
                .username(logEntity.getUsername())
                .nickname(logEntity.getNickname())
                .createTime(new Date())
                .build();
        this.save(build);

    }

    @Override
    public void saveOrderStateChangeLog(OperationLogEntity logEntity, Object proceed) {
        ArrayList<WorkOrderEntity> list = new ArrayList<>();
        String keyJsonString = JSON.toJSONString(proceed);
        logEntity.setRespParam(keyJsonString);
        JSONObject jsonObject = JSON.parseObject(keyJsonString);
        Object dataObj = jsonObject.get(ColumnUtil.getField(ResponseData::getData));
        //判断对象或者数组
        if (dataObj instanceof JSONObject) {
            JSONObject keyJsonObject = jsonObject.getJSONObject(ColumnUtil.getField(ResponseData::getData));
            WorkOrderEntity workOrderEntity = keyJsonObject.toJavaObject(WorkOrderEntity.class);
            list.add(workOrderEntity);
        }
        if (dataObj instanceof JSONArray) {
            JSONArray jsonArray = jsonObject.getJSONArray(ColumnUtil.getField(ResponseData::getData));
            List<WorkOrderEntity> workOrderEntityList = jsonArray.toJavaList(WorkOrderEntity.class);
            list.addAll(workOrderEntityList);
        }
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (WorkOrderEntity workOrderEntity : list) {
            String des = null;
            if (workOrderEntity.getState().equals(WorkOrderStateEnum.INVESTMENT.getCode())) {
                des = "工单状态变更为: " + "\"" + WorkOrderStateEnum.INVESTMENT.getName() + "\"";
            } else if (workOrderEntity.getState().equals(WorkOrderStateEnum.HANG_UP.getCode())) {
                des = "工单状态变更为: " + "\"" + WorkOrderStateEnum.HANG_UP.getName() + "\"";
            } else if (workOrderEntity.getState().equals(WorkOrderStateEnum.FINISHED.getCode())) {
                des = "工单状态变更为: " + "\"" + WorkOrderStateEnum.FINISHED.getName() + "\"";
            }
            if (StringUtils.isNotEmpty(des)) {
                OrderChangeLogEntity build = OrderChangeLogEntity.builder()
                        .title(Constant.WORKORDER_STATUS_CHANGE)
                        .orderNumber(workOrderEntity.getWorkOrderNumber())
                        .model(logEntity.getModule())
                        .des(des)
                        .username(logEntity.getUsername())
                        .nickname(logEntity.getNickname())
                        .createTime(new Date())
                        .build();
                this.save(build);
            }
        }
    }

    /**
     * 从切入点解析单号
     *
     * @param proceed
     * @return
     */
    private String getOrderNumberFromProceed(Object proceed, OperationLogEntity logEntity) {
        String value = null;
        String keyJsonString = JSON.toJSONString(proceed);
        JSONObject jsonObject = JSON.parseObject(keyJsonString).getJSONObject(ColumnUtil.getField(ResponseData::getData));
        if (logEntity.getModule().equals("工单管理")) {
            WorkOrderEntity workOrderEntity = jsonObject.toJavaObject(WorkOrderEntity.class);
            value = workOrderEntity.getWorkOrderNumber();
        }
        return value;
    }

}
