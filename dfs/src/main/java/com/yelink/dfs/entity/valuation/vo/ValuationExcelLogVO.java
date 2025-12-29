package com.yelink.dfs.entity.valuation.vo;

import lombok.ToString;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 导入结果
 * @author idea
 */
@ToString
public class ValuationExcelLogVO {


    private final AtomicInteger successCount = new AtomicInteger(0);

    private final AtomicInteger failCount = new AtomicInteger(0);

    private final StringBuffer errMsgBuffer = new StringBuffer();

    public void addSuccess() {
        successCount.getAndIncrement();
    }
    public void addFail() {
        failCount.getAndIncrement();
    }

    public StringBuffer append(String errMsg) {
        return errMsgBuffer.append(errMsg);
    }


    public String getErrMsg() {
        return errMsgBuffer.toString();
    }

    public Integer getSuccessCount() {
        return successCount.get();
    }

    public Integer getFailCount() {
        return failCount.get();
    }
}
