import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';
import { getDeviceListByRoom } from '../device/device.api';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '借用单号',
    dataIndex: 'borrowNo',
    width: 170,
    align: 'left',
  },
  {
    title: '设备名称',
    dataIndex: 'deviceName',
    width: 180,
    align: 'left',
  },
  {
    title: '设备编号',
    dataIndex: 'deviceCode',
    width: 130,
  },
  {
    title: '借用人',
    dataIndex: 'borrowerName',
    width: 100,
  },
  {
    title: '联系电话',
    dataIndex: 'contactPhone',
    width: 130,
  },
  {
    title: '所属实验室',
    dataIndex: 'roomName',
    width: 180,
    align: 'left',
  },
  {
    title: '借出时间',
    dataIndex: 'borrowTime',
    width: 165,
  },
  {
    title: '应归还时间',
    dataIndex: 'dueTime',
    width: 165,
  },
  {
    title: '实际归还时间',
    dataIndex: 'returnTime',
    width: 165,
  },
  {
    title: '状态',
    dataIndex: 'borrowStatus',
    width: 100,
    customRender: ({ record }) => {
      return render.renderDict(record.borrowStatus, 'lab_borrow_status', true);
    },
  },
  {
    title: '赔偿金额',
    dataIndex: 'compensation',
    width: 110,
  },
];

/** 查询表单 */
export const searchFormSchema: FormSchema[] = [
  {
    field: 'borrowNo',
    label: '借用单号',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'borrowerName',
    label: '借用人',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'borrowStatus',
    label: '状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_borrow_status',
      placeholder: '请选择状态',
    },
    colProps: { span: 6 },
  },
];

/** 新增/编辑表单 */
export const formSchema: FormSchema[] = [
  {
    field: 'id',
    label: 'id',
    component: 'Input',
    show: false,
  },
  {
    field: 'borrowerName',
    label: '借用人',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入借用人姓名',
    },
    colProps: { span: 12 },
  },
  {
    field: 'contactPhone',
    label: '联系电话',
    component: 'Input',
    componentProps: {
      placeholder: '请输入联系电话',
    },
    colProps: { span: 12 },
  },
  {
    field: 'deviceId',
    label: '借用设备',
    component: 'ApiSelect',
    required: true,
    componentProps: {
      api: getDeviceListByRoom,
      params: {},
      labelField: 'deviceName',
      valueField: 'id',
      placeholder: '请选择要借用的设备（仅正常状态设备）',
      showSearch: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 12 },
  },
  {
    field: 'borrowTime',
    label: '借出时间',
    component: 'DatePicker',
    required: true,
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择借出时间',
    },
    colProps: { span: 12 },
  },
  {
    field: 'dueTime',
    label: '应归还时间',
    component: 'DatePicker',
    required: true,
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择应归还时间',
    },
    colProps: { span: 12 },
  },
  {
    field: 'purpose',
    label: '借用用途',
    component: 'InputTextArea',
    required: true,
    componentProps: {
      rows: 3,
      placeholder: '请说明借用用途，便于管理员掌握设备去向',
    },
    colProps: { span: 24 },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: {
      rows: 2,
    },
    colProps: { span: 24 },
  },
];

/** 归还验收表单 */
export const returnFormSchema: FormSchema[] = [
  {
    field: 'id',
    label: 'id',
    component: 'Input',
    show: false,
  },
  {
    field: 'deviceCondition',
    label: '归还完好性',
    component: 'JDictSelectTag',
    required: true,
    componentProps: {
      dictCode: 'lab_device_condition',
      placeholder: '请选择归还完好性',
    },
    colProps: { span: 12 },
  },
  {
    field: 'returnHandler',
    label: '验收人',
    component: 'Input',
    componentProps: {
      placeholder: '请输入验收人姓名',
    },
    colProps: { span: 12 },
  },
  {
    field: 'compensation',
    label: '赔偿金额(元)',
    component: 'InputNumber',
    defaultValue: 0,
    componentProps: {
      min: 0,
      precision: 2,
      style: { width: '100%' },
      placeholder: '损坏/缺失时填写赔偿金额',
    },
    colProps: { span: 12 },
  },
  {
    field: 'creditDeduct',
    label: '扣减信用分',
    component: 'InputNumber',
    defaultValue: 0,
    componentProps: {
      min: 0,
      precision: 0,
      style: { width: '100%' },
      placeholder: '损坏/缺失时填写扣减分值',
    },
    colProps: { span: 12 },
  },
  {
    field: 'damageRemark',
    label: '损坏/缺失说明',
    component: 'InputTextArea',
    componentProps: {
      rows: 3,
      placeholder: '完好性为「损坏」或「缺失」时必填',
    },
    colProps: { span: 24 },
  },
];
