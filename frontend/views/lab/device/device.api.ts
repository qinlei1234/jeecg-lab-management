import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/device/list',
  listByRoom = '/lab/device/listByRoom',
  save = '/lab/device/add',
  edit = '/lab/device/edit',
  get = '/lab/device/queryById',
  delete = '/lab/device/delete',
  deleteBatch = '/lab/device/deleteBatch',
  exportXls = '/lab/device/exportXls',
  importExcel = '/lab/device/importExcel',
}

export const getExportUrl = Api.exportXls;
export const getImportUrl = Api.importExcel;

/** 分页查询设备台账 */
export const getDeviceList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/** 按实验室查询可用设备（预约表单选择设备用） */
export const getDeviceListByRoom = (params) => {
  return defHttp.get({ url: Api.listByRoom, params });
};

/** 保存或更新设备 */
export const saveOrUpdateDevice = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/** 查询设备详情 */
export const getDeviceById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/** 删除设备 */
export const deleteDevice = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 批量删除设备 */
export const batchDeleteDevice = (params, handleSuccess) => {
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
