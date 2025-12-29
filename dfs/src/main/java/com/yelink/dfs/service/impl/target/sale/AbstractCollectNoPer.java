package com.yelink.dfs.service.impl.target.sale;

import java.util.Date;

/**
 * 按照年收集
 * @author idea
 */
public abstract class AbstractCollectNoPer extends AbstractModelMethodServiceImpl {
    @Override
    public Date getStartDate(Date someDate) {
        return null;
    }
    @Override
    public Date getEndDate(Date someDate) {
        return null;
    }

    @Override
    public String getTimeRange(Date someDate) {
        return null;
    }

    @Override
    public String getRecordTimeUnit() {
        return null;
    }
}
