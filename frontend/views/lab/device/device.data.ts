import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';
import { getRoomListAll } from '../room/room.api';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '设备编号',
    dataIndex: 'deviceCode',
    width: 130,
    align: 'left',
  },
  {
    title: '设备名称',
    dataIndex: 'deviceName',
    width: 200,
    align: 'left',
  },
  {
    title: '规格型号',
    dataIndex: 'deviceModel',
    width: 200,
    align: 'left',
  },
  {
    title: '设备类型',
    dataIndex: 'deviceType',
    width: 120,
    customRender: ({ record }) => {
      return render.renderDict(record.deviceType, 'lab_device_type');
    },
  },
  {
    title: '所属实验室',
    dataIndex: 'roomName',
    width: 180,
    align: 'left',
  },
  {
    title: '设备原值(元)',
    dataIndex: 'price',
    width: 130,
    align: 'right',
  },
  {
    title: '购置日期',
    dataIndex: 'purchaseDate',
    width: 120,
  },
  {
    title: '设备状态',
    dataIndex: 'deviceStatus',
    width: 110,
    customRender: ({ record }) => {
      return render.renderDict(record.deviceStatus, 'lab_device_status', true);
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
    field: 'deviceCode',
    label: '设备编号',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'deviceName',
    label: '设备名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'deviceStatus',
    label: '设备状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_device_status',
      placeholder: '请选择设备状态',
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
    field: 'deviceCode',
    label: '设备编号',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入设备编号，如 DEV-0001',
    },
    colProps: { span: 12 },
  },
  {
    field: 'deviceName',
    label: '设备名称',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入设备名称',
    },
    colProps: { span: 12 },
  },
  {
    field: 'deviceModel',
    label: '规格型号',
    component: 'Input',
    colProps: { span: 12 },
  },
  {
    field: 'deviceType',
    label: '设备类型',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_device_type',
      placeholder: '请选择设备类型',
    },
    colProps: { span: 12 },
  },
  {
    field: 'roomId',
    label: '所属实验室',
    component: 'ApiSelect',
    required: true,
    componentProps: {
      api: getRoomListAll,
      labelField: 'roomName',
      valueField: 'id',
      placeholder: '请选择所属实验室',
      showSearch: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 12 },
  },
  {
    field: 'deviceStatus',
    label: '设备状态',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_device_status',
      placeholder: '请选择设备状态',
    },
    colProps: { span: 12 },
  },
  {
    field: 'price',
    label: '设备原值(元)',
    component: 'InputNumber',
    componentProps: {
      min: 0,
      precision: 2,
      style: { width: '100%' },
      placeholder: '请输入设备原值',
    },
    colProps: { span: 12 },
  },
  {
    field: 'purchaseDate',
    label: '购置日期',
    component: 'DatePicker',
    componentProps: {
      valueFormat: 'YYYY-MM-DD',
      style: { width: '100%' },
      placeholder: '请选择购置日期',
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
