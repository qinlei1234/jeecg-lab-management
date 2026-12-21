import { defHttp } from '/@/utils/http/axios';

enum Api {
  dashboard = '/lab/analytics/dashboard',
  overview = '/lab/analytics/overview',
  roomUsage = '/lab/analytics/roomUsage',
  bookingTrend = '/lab/analytics/bookingTrend',
  warnings = '/lab/analytics/warnings',
  idleDevices = '/lab/analytics/idleDevices',
}

/**
 * 看板聚合数据：一次请求返回全部图表数据
 */
export const getDashboardData = () => {
  return defHttp.get({ url: Api.dashboard });
};

/** 运行概览 */
export const getOverview = () => {
  return defHttp.get({ url: Api.overview });
};

/** 实验室使用率 */
export const getRoomUsage = () => {
  return defHttp.get({ url: Api.roomUsage });
};

/** 预约趋势 */
export const getBookingTrend = (params) => {
  return defHttp.get({ url: Api.bookingTrend, params });
};

/** 综合预警清单 */
export const getWarnings = () => {
  return defHttp.get({ url: Api.warnings });
};

/** 闲置设备 */
export const getIdleDevices = () => {
  return defHttp.get({ url: Api.idleDevices });
};
