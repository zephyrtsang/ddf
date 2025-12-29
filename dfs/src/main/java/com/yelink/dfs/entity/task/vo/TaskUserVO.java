package com.yelink.dfs.entity.task.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * 任务相关用户的VO
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TaskUserVO {

    @Schema(description = "参与者")
    private List<UserVO> players;
    @Schema(description = "负责人")
    private List<UserVO> directors;

    @Data
    @Builder
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserVO {
        @Schema(description = "用户名")
        private String username;
        @Schema(description = "中文名")
        private String nickname;
    }
}
