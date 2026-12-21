import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/credit/list',
  save = '/lab/credit/add',
  edit = '/lab/credit/edit',
  get = '/lab/credit/queryById',
  delete = '/lab/credit/delete',
  deleteBatch = '/lab/credit/deleteBatch',
  score = '/lab/credit/score',
  ranking = '/lab/credit/ranking',
  exportXls = '/lab/credit/exportXls',
  importExcel = '/lab/credit/importExcel',
}

export const getExportUrl = Api.exportXls;
export const getImportUrl = Api.importExcel;

/** 分页查询信用变动记录 */
export const getCreditList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/** 查询某用户当前信用分 */
export const getUserCreditScore = (params) => {
  return defHttp.get({ url: Api.score, params });
};

/** 用户信用分排行 */
export const getCreditRanking = () => {
  return defHttp.get({ url: Api.ranking });
};

/** 保存或更新信用记录 */
export const saveOrUpdateCredit = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/** 查询详情 */
export const getCreditById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/** 删除 */
export const deleteCredit = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/** 批量删除 */
export const batchDeleteCredit = (params, handleSuccess) => {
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
