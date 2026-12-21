import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';
import { getRoomListAll } from '../room/room.api';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '用户姓名',
    dataIndex: 'userName',
    width: 120,
    align: 'left',
  },
  {
    title: '用户ID',
    dataIndex: 'userId',
    width: 130,
    align: 'left',
  },
  {
    title: '适用实验室',
    dataIndex: 'roomName',
    width: 200,
    align: 'left',
    customRender: ({ record }) => {
      // roomName 为空表示该资格全院通用
      return record.roomName ? record.roomName : '全院通用';
    },
  },
  {
    title: '准入等级',
    dataIndex: 'accessLevel',
    width: 110,
    customRender: ({ record }) => {
      return render.renderDict(record.accessLevel, 'lab_access_level', true);
    },
  },
  {
    title: '考试成绩',
    dataIndex: 'examScore',
    width: 100,
    align: 'right',
  },
  {
    title: '考试时间',
    dataIndex: 'examTime',
    width: 170,
  },
  {
    title: '有效期至',
    dataIndex: 'expireTime',
    width: 170,
  },
  {
    title: '状态',
    dataIndex: 'accessStatus',
    width: 100,
    customRender: ({ record }) => {
      return render.renderDict(record.accessStatus, 'lab_access_status', true);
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
    field: 'userName',
    label: '用户姓名',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'accessStatus',
    label: '状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_access_status',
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
    field: 'userName',
    label: '用户姓名',
    component: 'Input',
    required: true,
    componentProps: {
      placeholder: '请输入用户姓名',
    },
    colProps: { span: 12 },
  },
  {
    field: 'userId',
    label: '用户ID',
    component: 'Input',
    componentProps: {
      placeholder: '请输入用户ID，如 stu-001',
    },
    colProps: { span: 12 },
  },
  {
    field: 'roomId',
    label: '适用实验室',
    component: 'ApiSelect',
    componentProps: {
      api: getRoomListAll,
      labelField: 'roomName',
      valueField: 'id',
      placeholder: '留空表示全院通用',
      showSearch: true,
      allowClear: true,
      getPopupContainer: (node) => document.body,
    },
    colProps: { span: 12 },
  },
  {
    field: 'accessLevel',
    label: '准入等级',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_access_level',
      placeholder: '请选择准入等级',
    },
    colProps: { span: 12 },
  },
  {
    field: 'examScore',
    label: '考试成绩',
    component: 'InputNumber',
    componentProps: {
      min: 0,
      max: 100,
      precision: 0,
      style: { width: '100%' },
      placeholder: '请输入安全考试成绩（0~100）',
    },
    colProps: { span: 12 },
  },
  {
    field: 'examTime',
    label: '考试时间',
    component: 'DatePicker',
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择考试时间',
    },
    colProps: { span: 12 },
  },
  {
    field: 'expireTime',
    label: '有效期至',
    component: 'DatePicker',
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择有效期至',
    },
    colProps: { span: 12 },
  },
  {
    field: 'accessStatus',
    label: '状态',
    component: 'JDictSelectTag',
    defaultValue: '1',
    componentProps: {
      dictCode: 'lab_access_status',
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
