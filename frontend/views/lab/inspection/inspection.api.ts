import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/inspection/list',
  save = '/lab/inspection/add',
  edit = '/lab/inspection/edit',
  get = '/lab/inspection/queryById',
  delete = '/lab/inspection/delete',
  deleteBatch = '/lab/inspection/deleteBatch',
  exportXls = '/lab/inspection/exportXls',
  importExcel = '/lab/inspection/importExcel',
}

/** 导出地址 */
export const getExportUrl = Api.exportXls;
/** 导入地址 */
export const getImportUrl = Api.importExcel;

/**
 * 分页查询巡检记录
 */
export const getInspectionList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/**
 * 保存或更新巡检记录
 */
export const saveOrUpdateInspection = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/**
 * 查询巡检记录详情
 */
export const getInspectionById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/**
 * 删除巡检记录
 */
export const deleteInspection = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 批量删除巡检记录
 */
export const batchDeleteInspection = (params, handleSuccess) => {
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
