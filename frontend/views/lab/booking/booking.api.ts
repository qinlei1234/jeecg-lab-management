import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/booking/list',
  save = '/lab/booking/add',
  edit = '/lab/booking/edit',
  get = '/lab/booking/queryById',
  queryDevice = '/lab/booking/queryDeviceByBookingId',
  delete = '/lab/booking/delete',
  deleteBatch = '/lab/booking/deleteBatch',
  audit = '/lab/booking/audit',
  cancel = '/lab/booking/cancel',
  checkConflict = '/lab/booking/checkConflict',
  exportXls = '/lab/booking/exportXls',
  importExcel = '/lab/booking/importExcel',
}

export const getExportUrl = Api.exportXls;
export const getImportUrl = Api.importExcel;

/** 分页查询预约单 */
export const getBookingList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/** 保存或更新预约单（含设备明细） */
export const saveOrUpdateBooking = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/** 查询预约单详情（含设备明细） */
export const getBookingById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/** 查询预约设备明细 */
export const getBookingDeviceList = (params) => {
  return defHttp.get({ url: Api.queryDevice, params });
};

/** 时段冲突预检 */
export const checkBookingConflict = (params) => {
  return defHttp.post({ url: Api.checkConflict, params });
};

/** 审批预约（bookingStatus：1 通过，2 驳回） */
export const auditBooking = (params, handleSuccess) => {
  return defHttp.post({ url: Api.audit, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 取消预约 */
export const cancelBooking = (params, handleSuccess) => {
  return defHttp.post({ url: Api.cancel, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 删除预约单 */
export const deleteBooking = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 批量删除预约单 */
export const batchDeleteBooking = (params, handleSuccess) => {
  Modal.confirm({
    title: '确认删除',
    content: '是否删除选中数据？删除后不可恢复。',
    okText: '确认',
    cancelText: '取消',
    onOk: () => {
      return defHttp.delete({ url: Api.deleteBatch, data: params }, { joinParamsToUrl: true }).then(() => {
        handleSuccess();
      });
    },
  });
};
