import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/hazard/list',
  save = '/lab/hazard/add',
  edit = '/lab/hazard/edit',
  get = '/lab/hazard/queryById',
  delete = '/lab/hazard/delete',
  deleteBatch = '/lab/hazard/deleteBatch',
  rectify = '/lab/hazard/rectify',
  review = '/lab/hazard/review',
  pending = '/lab/hazard/pending',
  exportXls = '/lab/hazard/exportXls',
  importExcel = '/lab/hazard/importExcel',
}

/** 导出地址 */
export const getExportUrl = Api.exportXls;
/** 导入地址 */
export const getImportUrl = Api.importExcel;

/**
 * 分页查询隐患
 */
export const getHazardList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/**
 * 查询所有未销号隐患（按等级降序、期限升序）
 */
export const getPendingHazardList = (params) => {
  return defHttp.get({ url: Api.pending, params });
};

/**
 * 保存或更新隐患
 */
export const saveOrUpdateHazard = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/**
 * 查询隐患详情
 */
export const getHazardById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/**
 * 提交整改（待整改/整改中 → 待复查）
 */
export const rectifyHazard = (params, handleSuccess) => {
  return defHttp.post({ url: Api.rectify, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 复查销号（reviewResult：1 通过，2 不通过）
 */
export const reviewHazard = (params, handleSuccess) => {
  return defHttp.post({ url: Api.review, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 删除隐患
 */
export const deleteHazard = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 批量删除隐患
 */
export const batchDeleteHazard = (params, handleSuccess) => {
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
