import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/room/list',
  listAll = '/lab/room/listAll',
  save = '/lab/room/add',
  edit = '/lab/room/edit',
  get = '/lab/room/queryById',
  delete = '/lab/room/delete',
  deleteBatch = '/lab/room/deleteBatch',
  exportXls = '/lab/room/exportXls',
  importExcel = '/lab/room/importExcel',
}

/** 导出地址 */
export const getExportUrl = Api.exportXls;
/** 导入地址 */
export const getImportUrl = Api.importExcel;

/**
 * 分页查询实验室台账
 */
export const getRoomList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/**
 * 查询全部启用实验室（下拉选择用）
 */
export const getRoomListAll = () => {
  return defHttp.get({ url: Api.listAll });
};

/**
 * 保存或更新实验室
 */
export const saveOrUpdateRoom = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/**
 * 查询实验室详情
 */
export const getRoomById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/**
 * 删除实验室
 */
export const deleteRoom = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 批量删除实验室
 */
export const batchDeleteRoom = (params, handleSuccess) => {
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
