package com.end.vo;

import lombok.Data;

@Data
public class StatsVO {
    private Long published;
    private Long sold;
    private Long bought;
    private Long pendingReview;
}
