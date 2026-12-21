import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '用户姓名',
    dataIndex: 'userName',
    width: 120,
  },
  {
    title: '分值变动',
    dataIndex: 'changeScore',
    width: 110,
    customRender: ({ record }) => {
      const v = Number(record.changeScore || 0);
      const color = v > 0 ? '#52c41a' : v < 0 ? '#f5222d' : '#666';
      const text = v > 0 ? `+${v}` : `${v}`;
      return text;
    },
  },
  {
    title: '变动后信用分',
    dataIndex: 'scoreAfter',
    width: 130,
  },
  {
    title: '业务类型',
    dataIndex: 'bizType',
    width: 130,
    customRender: ({ record }) => {
      return render.renderDict(record.bizType, 'lab_credit_biz', true);
    },
  },
  {
    title: '变动原因',
    dataIndex: 'reason',
    width: 300,
    align: 'left',
  },
  {
    title: '发生时间',
    dataIndex: 'recordTime',
    width: 170,
  },
  {
    title: '关联单据',
    dataIndex: 'bizId',
    width: 180,
    align: 'left',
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
    field: 'bizType',
    label: '业务类型',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_credit_biz',
      placeholder: '请选择业务类型',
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
    colProps: { span: 12 },
  },
  {
    field: 'userId',
    label: '用户ID',
    component: 'Input',
    colProps: { span: 12 },
  },
  {
    field: 'changeScore',
    label: '分值变动',
    component: 'InputNumber',
    required: true,
    defaultValue: 0,
    helpMessage: '正数为加分（如按时归还 +5），负数为扣分（如逾期未还 -5）',
    componentProps: {
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'bizType',
    label: '业务类型',
    component: 'JDictSelectTag',
    defaultValue: '6',
    componentProps: {
      dictCode: 'lab_credit_biz',
      placeholder: '请选择业务类型',
    },
    colProps: { span: 12 },
  },
  {
    field: 'bizId',
    label: '关联单据ID',
    component: 'Input',
    colProps: { span: 12 },
  },
  {
    field: 'recordTime',
    label: '发生时间',
    component: 'DatePicker',
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
    },
    colProps: { span: 12 },
  },
  {
    field: 'reason',
    label: '变动原因',
    component: 'InputTextArea',
    required: true,
    componentProps: {
      rows: 3,
      placeholder: '请说明加分或扣分原因',
    },
    colProps: { span: 24 },
  },
];
