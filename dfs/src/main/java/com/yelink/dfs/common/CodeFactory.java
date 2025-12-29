package com.yelink.dfs.common;


import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;


/**
 * @author xiong
 * @Date 2021/4/7 16:40
 */
@Service
@AllArgsConstructor
public class CodeFactory {
    private RedisTemplate redisTemplate;

    /**
     * 8位数时间
     *
     * @return
     */
    private String getDayTime() {
        return DateFormatUtils.format(Calendar.getInstance(), DateUtil.DATE_FORMAT_SHORT);
    }

    /**
     * 获取四位数的时间
     *
     * @return
     */
    private String getMonthTime() {
        return DateFormatUtils.format(Calendar.getInstance(), DateUtil.MONTH_FORMAT_SHORT_ONE);
    }

    /**
     * 生成单号
     * 生成规则：单号前缀+时间+自增序号
     *
     * @param header
     * @return
     */
    public String getOrderNumber(String header) {
        String format = getDayTime();
        String key = RedisKeyPrefix.CODE_INCR_ + header + format;
        //缓存中取出该类型单号的累加值
        RedisAtomicLong entityIdCounter = new RedisAtomicLong(key, redisTemplate.getConnectionFactory());
        entityIdCounter.expire(1, TimeUnit.DAYS);
        Long serialNo = entityIdCounter.getAndIncrement();
        String str = String.format("%03d", serialNo);
        return header + format + str;
    }

    private String delData(String header, String code) {
        String s = code.substring(code.length() - 3);
        Integer num = Integer.valueOf(s);
        int serialNo = num + 1;
        String str = String.format("%03d", serialNo);
        String format = getMonthTime();
        return header + format + str;

    }

    private String delNewData(String header) {
        int serialNo = 1;
        String str = String.format("%03d", serialNo);
        String format = getMonthTime();
        return header + format + str;

    }


    /**
     * 生成工序号
     * 生成规则：工序号前缀 + 工艺id + 自增序号，通过下划线拼接
     *
     * @param procedureName 工序名称
     * @return
     */
    public String getProcedureNumber(Integer craftId, String procedureName) {
        String key = RedisKeyPrefix.CRAFT_PROCEDURE_CODE_INCR_ + craftId + Constant.UNDERLINE + procedureName;
        RedisAtomicLong entityIdCounter = new RedisAtomicLong(key, redisTemplate.getConnectionFactory());
        entityIdCounter.expire(1, TimeUnit.DAYS);
        // 初始化为01
        Long serialNo = entityIdCounter.incrementAndGet();
        String str = String.format("%02d", serialNo);
        return procedureName + str;
    }


}
