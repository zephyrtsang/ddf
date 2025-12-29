package com.yelink.dfs.controller.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.user.dto.UserFavoritesDTO;
import com.yelink.dfs.entity.user.dto.UserFavoritesSelectDTO;
import com.yelink.dfs.entity.user.vo.UserFavoritesVO;
import com.yelink.dfs.service.user.UserFavoritesService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 收藏夹控制器
 * @author: System
 * @time: 2025-08-13
 */
@RestController
@Slf4j
@AllArgsConstructor
@RequestMapping("/favorites")
public class FavoritesController extends BaseController {

    private final UserFavoritesService userFavoritesService;

    /**
     * 保存收藏夹
     *
     * @param dto 收藏夹信息
     * @return 响应结果
     */
    @PostMapping("/save")
    public ResponseData saveFavorites(@RequestBody @Validated UserFavoritesDTO dto) {
        try {
            String username = getUsername();
            boolean result = userFavoritesService.saveFavorites(dto, username);
            return success(result);
        } catch (Exception e) {
            log.error("保存收藏夹失败", e);
            return fail(e.getMessage());
        }
    }

    /**
     * 删除收藏夹
     *
     * @param id 收藏夹ID
     * @return 响应结果
     */
    @DeleteMapping("/delete/{id}")
    public ResponseData deleteFavorites(@PathVariable Integer id) {
        try {
            String username = getUsername();
            boolean result = userFavoritesService.deleteFavorites(id, username);
            return success(result);
        } catch (Exception e) {
            log.error("删除收藏夹失败", e);
            return fail(e.getMessage());
        }
    }

    /**
     * 分页查询收藏夹列表
     *
     * @param selectDTO 查询条件
     * @return 分页结果
     */
    @PostMapping("/list")
    public ResponseData getFavoritesList(@RequestBody UserFavoritesSelectDTO selectDTO) {
        try {
            // 如果没有指定用户名，则查询当前用户的收藏夹
            if (selectDTO.getUserName() == null) {
                selectDTO.setUserName(getUsername());
            }
            Page<UserFavoritesVO> result = userFavoritesService.getFavoritesList(selectDTO);
            return success(result);
        } catch (Exception e) {
            log.error("查询收藏夹列表失败", e);
            return fail(e.getMessage());
        }
    }
}
