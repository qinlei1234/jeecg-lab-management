import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '实验室编号',
    dataIndex: 'roomCode',
    width: 140,
    align: 'left',
  },
  {
    title: '实验室名称',
    dataIndex: 'roomName',
    width: 200,
    align: 'left',
  },
  {
    title: '位置',
    dataIndex: 'location',
    width: 160,
    align: 'left',
  },
  {
    title: '容纳人数',
    dataIndex: 'capacity',
    width: 100,
  },
  {
    title: '开放时段',
    dataIndex: 'openStartTime',
    width: 140,
    customRender: ({ record }) => {
      if (!record.openStartTime || !record.openEndTime) {
        return '-';
      }
      return `${record.openStartTime} ~ ${record.openEndTime}`;
    },
  },
  {
    title: '安全等级',
    dataIndex: 'safetyLevel',
    width: 150,
    customRender: ({ record }) => {
      return render.renderDict(record.safetyLevel, 'lab_safety_level', true);
    },
  },
  {
    title: '状态',
    dataIndex: 'roomStatus',
    width: 100,
    customRender: ({ record }) => {
      return render.renderDict(record.roomStatus, 'lab_room_status', true);
    },
  },
  {
    title: '责任人',
    dataIndex: 'managerName',
    width: 110,
  },
  {
    title: '联系电话',
    dataIndex: 'managerPhone',
    width: 140,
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
    field: 'roomCode',
    label: '实验室编号',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'roomName',
    label: '实验室名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'roomStatus',
    label: '状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_room_status',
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
    field: 'roomCode',
    label: '实验室编号',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入实验室编号，如 LAB-101',
    },
    colProps: { span: 12 },
  },
  {
    field: 'roomName',
    label: '实验室名称',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入实验室名称',
    },
    colProps: { span: 12 },
  },
  {
    field: 'location',
    label: '位置',
    component: 'Input',
    componentProps: {
      placeholder: '如：实验楼A 101',
    },
    colProps: { span: 12 },
  },
  {
    field: 'capacity',
    label: '容纳人数',
    component: 'InputNumber',
    defaultValue: 30,
    componentProps: {
      min: 1,
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'openStartTime',
    label: '开放开始时间',
    component: 'TimePicker',
    defaultValue: '08:00',
    componentProps: {
      valueFormat: 'HH:mm',
      format: 'HH:mm',
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'openEndTime',
    label: '开放结束时间',
    component: 'TimePicker',
    defaultValue: '22:00',
    componentProps: {
      valueFormat: 'HH:mm',
      format: 'HH:mm',
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'safetyLevel',
    label: '安全等级',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_safety_level',
      placeholder: '请选择安全等级',
    },
    colProps: { span: 12 },
  },
  {
    field: 'roomStatus',
    label: '状态',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_room_status',
      placeholder: '请选择状态',
    },
    colProps: { span: 12 },
  },
  {
    field: 'managerName',
    label: '责任人',
    component: 'Input',
    colProps: { span: 12 },
  },
  {
    field: 'managerPhone',
    label: '联系电话',
    component: 'Input',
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
