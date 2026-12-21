import { h } from 'vue';
import { Tag } from 'ant-design-vue';
import { BasicColumn, FormSchema } from '/@/components/Table';
import { getRoomListAll } from '../room/room.api';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '巡检单号',
    dataIndex: 'inspectionNo',
    width: 170,
    align: 'left',
  },
  {
    title: '实验室',
    dataIndex: 'roomName',
    width: 180,
    align: 'left',
  },
  {
    title: '巡检人',
    dataIndex: 'inspectorName',
    width: 100,
  },
  {
    title: '巡检时间',
    dataIndex: 'inspectTime',
    width: 165,
  },
  {
    title: '巡检结果',
    dataIndex: 'inspectResult',
    width: 110,
    customRender: ({ record }) => {
      if (record.inspectResult === '2') {
        return h(Tag, { color: 'error' }, () => '发现隐患');
      }
      return h(Tag, { color: 'success' }, () => '正常');
    },
  },
  {
    title: '隐患数量',
    dataIndex: 'hazardCount',
    width: 90,
  },
  {
    title: '巡检项',
    dataIndex: 'inspectItems',
    width: 240,
    align: 'left',
  },
  {
    title: '备注',
    dataIndex: 'remark',
    width: 180,
    align: 'left',
  },
];

/** 查询表单 */
export const searchFormSchema: FormSchema[] = [
  {
    field: 'inspectionNo',
    label: '巡检单号',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'roomName',
    label: '实验室',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'inspectorName',
    label: '巡检人',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'inspectResult',
    label: '巡检结果',
    component: 'Select',
    componentProps: {
      placeholder: '请选择巡检结果',
      options: [
        { label: '正常', value: '1' },
        { label: '发现隐患', value: '2' },
      ],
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
    field: 'roomId',
    label: '实验室',
    component: 'ApiSelect',
    required: true,
    componentProps: {
      api: getRoomListAll,
      labelField: 'roomName',
      valueField: 'id',
      placeholder: '请选择实验室',
      showSearch: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 12 },
  },
  {
    field: 'inspectorName',
    label: '巡检人',
    component: 'Input',
    componentProps: {
      placeholder: '不填则自动取当前登录用户',
    },
    colProps: { span: 12 },
  },
  {
    field: 'inspectTime',
    label: '巡检时间',
    component: 'DatePicker',
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '不填则取当前时间',
    },
    colProps: { span: 12 },
  },
  {
    field: 'inspectResult',
    label: '巡检结果',
    component: 'Select',
    defaultValue: '1',
    required: true,
    componentProps: {
      placeholder: '请选择巡检结果',
      options: [
        { label: '正常', value: '1' },
        { label: '发现隐患', value: '2' },
      ],
    },
    colProps: { span: 12 },
  },
  {
    field: 'hazardCount',
    label: '隐患数量',
    component: 'InputNumber',
    defaultValue: 0,
    componentProps: {
      min: 0,
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'inspectItems',
    label: '巡检项',
    component: 'Input',
    componentProps: {
      placeholder: '如：用电安全、消防设施、卫生状况、设备运行',
    },
    colProps: { span: 12 },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: {
      rows: 2,
      placeholder: '请输入备注',
    },
    colProps: { span: 24 },
  },
];
