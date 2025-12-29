package com.yelink.dfs.service.impl.target.sale;

import com.yelink.dfscommon.utils.DateUtil;

import java.util.Date;

/**
 * 按照年收集
 * @author idea
 */
public abstract class AbstractCollectPerMonth extends AbstractModelMethodServiceImpl {
    @Override
    public Date getStartDate(Date someDate) {
        return DateUtil.getFirstDayDateOfMonth(someDate);
    }
    @Override
    public Date getEndDate(Date someDate) {
        return DateUtil.getLastDayDateOfMonth(someDate);
    }

    @Override
    public String getTimeRange(Date someDate) {
        return DateUtil.format(someDate, DateUtil.MONTH_FORMAT);
    }

    @Override
    public String getRecordTimeUnit() {
        return "month";
    }
}
