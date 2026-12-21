import { h } from 'vue';
import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';
import { getRoomListAll } from '../room/room.api';

/**
 * 是否处于低库存状态：当前库存 < 安全库存
 */
function isLowStock(record): boolean {
  const stockNum = Number(record?.stockNum ?? 0);
  const safetyStock = Number(record?.safetyStock ?? 0);
  return stockNum < safetyStock;
}

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '耗材编号',
    dataIndex: 'consumableCode',
    width: 140,
    align: 'left',
  },
  {
    title: '耗材名称',
    dataIndex: 'consumableName',
    width: 200,
    align: 'left',
  },
  {
    title: '规格型号',
    dataIndex: 'spec',
    width: 160,
    align: 'left',
  },
  {
    title: '计量单位',
    dataIndex: 'unit',
    width: 90,
  },
  {
    title: '当前库存',
    dataIndex: 'stockNum',
    width: 110,
    customRender: ({ record }) => {
      const stockNum = Number(record?.stockNum ?? 0);
      // 当前库存低于安全库存时标红加粗，便于一眼识别需要补货的耗材
      if (isLowStock(record)) {
        return h('span', { style: 'color: #f5222d; font-weight: bold' }, `${stockNum}`);
      }
      return `${stockNum}`;
    },
  },
  {
    title: '安全库存',
    dataIndex: 'safetyStock',
    width: 110,
    customRender: ({ record }) => {
      const safetyStock = Number(record?.safetyStock ?? 0);
      return `${safetyStock}`;
    },
  },
  {
    title: '单价(元)',
    dataIndex: 'unitPrice',
    width: 110,
    align: 'right',
  },
  {
    title: '存放实验室',
    dataIndex: 'roomName',
    width: 180,
    align: 'left',
  },
  {
    title: '状态',
    dataIndex: 'consumableStatus',
    width: 100,
    customRender: ({ record }) => {
      return render.renderDict(record.consumableStatus, 'lab_consumable_status', true);
    },
  },
  {
    title: '备注',
    dataIndex: 'remark',
    width: 180,
  },
];

/** 查询表单 */
export const searchFormSchema: FormSchema[] = [
  {
    field: 'consumableCode',
    label: '耗材编号',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'consumableName',
    label: '耗材名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'consumableStatus',
    label: '状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_consumable_status',
      placeholder: '请选择状态',
    },
    colProps: { span: 6 },
  },
];

/** 编辑表单 */
export const formSchema: FormSchema[] = [
  {
    field: 'id',
    label: 'id',
    component: 'Input',
    show: false,
  },
  {
    field: 'consumableCode',
    label: '耗材编号',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入耗材编号，如 CS-0001',
    },
    colProps: { span: 12 },
  },
  {
    field: 'consumableName',
    label: '耗材名称',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入耗材名称',
    },
    colProps: { span: 12 },
  },
  {
    field: 'spec',
    label: '规格型号',
    component: 'Input',
    componentProps: {
      placeholder: '如：500ml/瓶',
    },
    colProps: { span: 12 },
  },
  {
    field: 'unit',
    label: '计量单位',
    component: 'Input',
    componentProps: {
      placeholder: '如：瓶、盒、个',
    },
    colProps: { span: 12 },
  },
  {
    field: 'stockNum',
    label: '当前库存',
    component: 'InputNumber',
    defaultValue: 0,
    // 库存由「入库 / 领用」操作自动维护，编辑表单只读展示
    dynamicDisabled: true,
    componentProps: {
      min: 0,
      precision: 0,
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'safetyStock',
    label: '安全库存',
    component: 'InputNumber',
    defaultValue: 0,
    componentProps: {
      min: 0,
      precision: 0,
      style: { width: '100%' },
      placeholder: '低于该值触发低库存预警',
    },
    colProps: { span: 12 },
  },
  {
    field: 'unitPrice',
    label: '单价(元)',
    component: 'InputNumber',
    componentProps: {
      min: 0,
      precision: 2,
      style: { width: '100%' },
      placeholder: '请输入单价',
    },
    colProps: { span: 12 },
  },
  {
    field: 'roomId',
    label: '存放实验室',
    component: 'ApiSelect',
    componentProps: {
      api: getRoomListAll,
      labelField: 'roomName',
      valueField: 'id',
      placeholder: '请选择存放实验室',
      showSearch: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 12 },
  },
  {
    field: 'consumableStatus',
    label: '状态',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_consumable_status',
      placeholder: '请选择状态',
    },
    colProps: { span: 12 },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: {
      rows: 3,
      placeholder: '请输入备注',
    },
    colProps: { span: 24 },
  },
];

/** 入库 / 领用弹窗表单 */
export const stockFormSchema: FormSchema[] = [
  {
    field: 'consumableId',
    label: '耗材ID',
    component: 'Input',
    show: false,
  },
  {
    field: 'consumableName',
    label: '耗材名称',
    component: 'Input',
    dynamicDisabled: true,
    colProps: { span: 24 },
  },
  {
    field: 'num',
    label: '数量',
    component: 'InputNumber',
    required: true,
    componentProps: {
      min: 1,
      precision: 0,
      style: { width: '100%' },
      placeholder: '请输入数量',
    },
    colProps: { span: 24 },
  },
  {
    field: 'handlerName',
    label: '经办人',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入经办人姓名',
    },
    colProps: { span: 24 },
  },
  {
    field: 'roomId',
    label: '关联实验室',
    component: 'ApiSelect',
    componentProps: {
      api: getRoomListAll,
      labelField: 'roomName',
      valueField: 'id',
      placeholder: '请选择关联实验室',
      showSearch: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 24 },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: {
      rows: 3,
      placeholder: '请输入备注',
    },
    colProps: { span: 24 },
  },
];

/** 出入库流水列定义 */
export const recordColumns: BasicColumn[] = [
  {
    title: '发生时间',
    dataIndex: 'recordTime',
    width: 170,
  },
  {
    title: '耗材名称',
    dataIndex: 'consumableName',
    width: 180,
    align: 'left',
  },
  {
    title: '类型',
    dataIndex: 'recordType',
    width: 90,
    customRender: ({ record }) => {
      return render.renderDict(record.recordType, 'lab_record_type', true);
    },
  },
  {
    title: '数量',
    dataIndex: 'num',
    width: 80,
  },
  {
    title: '操作前库存',
    dataIndex: 'beforeNum',
    width: 110,
  },
  {
    title: '操作后库存',
    dataIndex: 'afterNum',
    width: 110,
  },
  {
    title: '经办人/领用人',
    dataIndex: 'handlerName',
    width: 130,
  },
  {
    title: '关联实验室',
    dataIndex: 'roomName',
    width: 160,
    align: 'left',
  },
  {
    title: '备注',
    dataIndex: 'remark',
    width: 180,
  },
];

/** 出入库流水查询表单 */
export const recordSearchFormSchema: FormSchema[] = [
  {
    field: 'recordType',
    label: '类型',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_record_type',
      placeholder: '请选择类型',
    },
    colProps: { span: 8 },
  },
  {
    field: 'handlerName',
    label: '经办人',
    component: 'Input',
    colProps: { span: 8 },
  },
];
