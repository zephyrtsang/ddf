package com.yelink.dfs.service.notice;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.notice.WebSocketHistoryEntity;
import com.yelink.dfs.entity.notice.dto.SocketSelectDTO;

/**
 * @description:
 * @author: zengfu
 * @create: 2020-06-16 10:18
 **/
public interface WebSocketHistoryService  extends IService<WebSocketHistoryEntity> {
    /**
     * 查询消息历史
     *
     * @param socketSelectDTO
     * @return
     */
    Page<WebSocketHistoryEntity> listHistory(SocketSelectDTO socketSelectDTO);
}
