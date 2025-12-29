package com.yelink.dfs.entity.statement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppDTO {
    private String appId;
    private String applicationId;
    private Integer categoryId;
    private String categoryName;
    private Integer edgeCollectionId;
    private String collectionName;
    private String edgeIcon;
    private String title;
    private Integer appLock;
    private String platforms;
    private String createdAt;
    private String shortDescription;
    private Boolean isShelves;
    private String label;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private Date bindDate;
}


