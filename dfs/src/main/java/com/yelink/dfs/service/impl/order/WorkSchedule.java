package com.yelink.dfs.service.impl.order;

import java.util.Date;

public class WorkSchedule {
    private long startTimeInSeconds;
    private long endTimeInSeconds;

    public WorkSchedule(long startTimeInSeconds, long endTimeInSeconds) {
        this.startTimeInSeconds = startTimeInSeconds;
        this.endTimeInSeconds = endTimeInSeconds;
    }

    public long getStartTimeInSeconds() {
        return startTimeInSeconds;
    }

    public long getEndTimeInSeconds() {
        return endTimeInSeconds;
    }
}
