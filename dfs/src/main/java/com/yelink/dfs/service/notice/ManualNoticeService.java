package com.yelink.dfs.service.notice;

/**
 * Service
 *
 * @author
 * @Date 2021-08-18 16:12
 */
public interface ManualNoticeService {


    void callMaterial(String lineName, String stationName);

    void callBynoticeType(String noticeType, String message);
}
