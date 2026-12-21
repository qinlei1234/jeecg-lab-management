import { defHttp } from '/@/utils/http/axios';
import { Modal } from 'ant-design-vue';

enum Api {
  list = '/lab/consumable/list',
  listAll = '/lab/consumable/listAll',
  save = '/lab/consumable/add',
  edit = '/lab/consumable/edit',
  get = '/lab/consumable/queryById',
  delete = '/lab/consumable/delete',
  deleteBatch = '/lab/consumable/deleteBatch',
  exportXls = '/lab/consumable/exportXls',
  importExcel = '/lab/consumable/importExcel',
  in = '/lab/consumable/in',
  out = '/lab/consumable/out',
  lowStock = '/lab/consumable/lowStock',
  recordList = '/lab/consumableRecord/list',
}

/** 导出地址 */
export const getExportUrl = Api.exportXls;
/** 导入地址 */
export const getImportUrl = Api.importExcel;

/**
 * 分页查询耗材台账
 */
export const getConsumableList = (params) => {
  return defHttp.get({ url: Api.list, params });
};

/**
 * 查询全部在库耗材（下拉选择用）
 */
export const getConsumableListAll = () => {
  return defHttp.get({ url: Api.listAll });
};

/**
 * 保存或更新耗材
 */
export const saveOrUpdateConsumable = (params, isUpdate) => {
  let url = isUpdate ? Api.edit : Api.save;
  return defHttp.post({ url: url, params });
};

/**
 * 查询耗材详情
 */
export const getConsumableById = (params) => {
  return defHttp.get({ url: Api.get, params });
};

/**
 * 删除耗材
 */
export const deleteConsumable = (params, handleSuccess) => {
  return defHttp.delete({ url: Api.delete, data: params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 批量删除耗材
 */
export const batchDeleteConsumable = (params, handleSuccess) => {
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

/**
 * 耗材入库
 */
export const stockInConsumable = (params, handleSuccess) => {
  return defHttp.post({ url: Api.in, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 耗材领用
 */
export const stockOutConsumable = (params, handleSuccess) => {
  return defHttp.post({ url: Api.out, params }, { joinParamsToUrl: true }).then(() => {
    handleSuccess();
  });
};

/**
 * 查询低库存（当前库存 < 安全库存）预警列表
 */
export const getLowStockList = () => {
  return defHttp.get({ url: Api.lowStock });
};

/**
 * 分页查询耗材出入库流水
 */
export const getConsumableRecordList = (params) => {
  return defHttp.get({ url: Api.recordList, params });
};
