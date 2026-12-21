import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';
import { getRoomListAll } from '../room/room.api';
import { getDeviceListByRoom } from '../device/device.api';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '预约单号',
    dataIndex: 'bookingNo',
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
    title: '申请人',
    dataIndex: 'applicantName',
    width: 100,
  },
  {
    title: '使用开始时间',
    dataIndex: 'startTime',
    width: 165,
  },
  {
    title: '使用结束时间',
    dataIndex: 'endTime',
    width: 165,
  },
  {
    title: '使用用途',
    dataIndex: 'purpose',
    width: 220,
    align: 'left',
  },
  {
    title: '人数',
    dataIndex: 'peopleNum',
    width: 80,
  },
  {
    title: '状态',
    dataIndex: 'bookingStatus',
    width: 100,
    customRender: ({ record }) => {
      return render.renderDict(record.bookingStatus, 'lab_booking_status', true);
    },
  },
  {
    title: '审批人',
    dataIndex: 'auditorName',
    width: 100,
  },
  {
    title: '审批意见',
    dataIndex: 'auditRemark',
    width: 180,
    align: 'left',
  },
];

/** 查询表单 */
export const searchFormSchema: FormSchema[] = [
  {
    field: 'bookingNo',
    label: '预约单号',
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
    field: 'applicantName',
    label: '申请人',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'bookingStatus',
    label: '状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_booking_status',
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
    field: 'roomId',
    label: '预约实验室',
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
    field: 'applicantName',
    label: '申请人',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入申请人姓名',
    },
    colProps: { span: 12 },
  },
  {
    field: 'startTime',
    label: '使用开始时间',
    component: 'DatePicker',
    required: true,
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择使用开始时间',
    },
    colProps: { span: 12 },
  },
  {
    field: 'endTime',
    label: '使用结束时间',
    component: 'DatePicker',
    required: true,
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择使用结束时间',
    },
    colProps: { span: 12 },
  },
  {
    field: 'peopleNum',
    label: '使用人数',
    component: 'InputNumber',
    defaultValue: 1,
    componentProps: {
      min: 1,
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'contactPhone',
    label: '联系电话',
    component: 'Input',
    colProps: { span: 12 },
  },
  {
    field: 'deviceIds',
    label: '所需设备',
    component: 'ApiSelect',
    componentProps: {
      api: getDeviceListByRoom,
      params: {},
      mode: 'multiple',
      labelField: 'deviceName',
      valueField: 'id',
      placeholder: '请选择需要使用的设备（可不选）',
      showSearch: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 24 },
  },
  {
    field: 'purpose',
    label: '使用用途',
    component: 'InputTextArea',
    required: true,
    componentProps: {
      rows: 3,
      placeholder: '请说明实验内容或用途，便于管理员审核',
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
