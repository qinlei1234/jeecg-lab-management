import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/access/list',
  check = '/lab/access/check',
  expiring = '/lab/access/expiring',
  save = '/lab/access/add',
  edit = '/lab/access/edit',
  get = '/lab/access/queryById',
  delete = '/lab/access/delete',
  deleteBatch = '/lab/access/deleteBatch',
  exportXls = '/lab/access/exportXls',
  importExcel = '/lab/access/importExcel',
}

export const getExportUrl = Api.exportXls;
export const getImportUrl = Api.importExcel;

/** 分页查询准入资格 */
export const getAccessList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/** 准入校验：判断用户是否具备指定实验室的准入资格 */
export const checkAccess = (params) => {
  return defHttp.get({ url: Api.check, params });
};

/** 查询 30 天内即将到期的有效资格 */
export const getExpiring = () => {
  return defHttp.get({ url: Api.expiring });
};

/** 保存或更新准入资格 */
export const saveOrUpdateAccess = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/** 查询准入资格详情 */
export const getAccessById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/** 删除准入资格 */
export const deleteAccess = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 批量删除准入资格 */
export const batchDeleteAccess = (params, handleSuccess) => {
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
