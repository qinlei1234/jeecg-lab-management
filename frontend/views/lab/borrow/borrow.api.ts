import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/borrow/list',
  listBorrowing = '/lab/borrow/listBorrowing',
  save = '/lab/borrow/add',
  edit = '/lab/borrow/edit',
  get = '/lab/borrow/queryById',
  returnDevice = '/lab/borrow/return',
  delete = '/lab/borrow/delete',
  deleteBatch = '/lab/borrow/deleteBatch',
  exportXls = '/lab/borrow/exportXls',
  importExcel = '/lab/borrow/importExcel',
}

export const getExportUrl = Api.exportXls;
export const getImportUrl = Api.importExcel;

/** 分页查询借用单 */
export const getBorrowList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/** 查询所有"借用中"的单据（看板/选择用） */
export const getBorrowingList = (params) => {
  return defHttp.get({ url: Api.listBorrowing, params });
};

/** 保存或更新借用单 */
export const saveOrUpdateBorrow = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/** 查询借用单详情 */
export const getBorrowById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/** 归还验收（deviceCondition：1 完好，2 损坏，3 缺失） */
export const returnDevice = (params, handleSuccess) => {
  return defHttp.post({ url: Api.returnDevice, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 删除借用单 */
export const deleteBorrow = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 批量删除借用单 */
export const batchDeleteBorrow = (params, handleSuccess) => {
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
