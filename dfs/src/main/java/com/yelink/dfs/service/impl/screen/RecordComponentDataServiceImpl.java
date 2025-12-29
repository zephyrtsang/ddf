package com.yelink.dfs.service.impl.screen;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.screen.ComponentMethodEnum;
import com.yelink.dfs.entity.screen.RecordComponentDataEntity;
import com.yelink.dfs.mapper.screen.RecordComponentDataMapper;
import com.yelink.dfs.service.screen.RecordComponentDataService;
import com.yelink.dfs.utils.SpringUtil;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.Date;

/**
 * Service 大屏组件数据记录逻辑
 *
 * @author huangxiaocheng
 * @Date 2021-11-09 14:47
 */
@Service
public class RecordComponentDataServiceImpl extends ServiceImpl<RecordComponentDataMapper, RecordComponentDataEntity> implements RecordComponentDataService {

    /**
     * 根据枚举获取对应组件对应时间的数据
     *
     * @return
     */
    @Override
    public String getComponentData(ComponentMethodEnum componentMethodEnum, Date date) throws Exception {
        Class cls = SpringUtil.getBean(componentMethodEnum.getClassName()).getClass();
        Object[] s = new Object[]{};
        //拿到等于方法名的那个方法
        Method[] methods = cls.getDeclaredMethods();
        Method method = null;
        for (Method methodTemp : methods) {
            if (methodTemp.getName().equals(componentMethodEnum.getMethodName())) {
                method = methodTemp;
                s = methodTemp.getParameterTypes();
                break;
            }
        }
        Object[] params = new Object[s.length];
        if (method == null) {
            return null;
        }
        Object invoke = method.invoke(SpringUtil.getBean(componentMethodEnum.getClassName()), params);
        return JSON.toJSONString(invoke);
    }
}
