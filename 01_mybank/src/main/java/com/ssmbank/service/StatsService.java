package com.ssmbank.service;

import com.ssmbank.entity.DashboardStat;

/**
 * 数据统计业务接口
 */
public interface StatsService {

    /**
     * 后台数据看板统计
     */
    DashboardStat dashboard();
}
