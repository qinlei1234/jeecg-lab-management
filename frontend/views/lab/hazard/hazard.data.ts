import { h } from 'vue';
import { BasicColumn, FormSchema } from '/@/components/Table';
import { render } from '/@/utils/common/renderUtils';
import { getRoomListAll } from '../room/room.api';

/** 列表列定义 */
export const columns: BasicColumn[] = [
  {
    title: '隐患编号',
    dataIndex: 'hazardNo',
    width: 170,
    align: 'left',
  },
  {
    title: '实验室',
    dataIndex: 'roomName',
    width: 170,
    align: 'left',
  },
  {
    title: '隐患描述',
    dataIndex: 'hazardDesc',
    width: 240,
    align: 'left',
  },
  {
    title: '等级',
    dataIndex: 'hazardLevel',
    width: 90,
    customRender: ({ record }) => {
      return render.renderDict(record.hazardLevel, 'lab_hazard_level', true);
    },
  },
  {
    title: '状态',
    dataIndex: 'hazardStatus',
    width: 100,
    customRender: ({ record }) => {
      return render.renderDict(record.hazardStatus, 'lab_hazard_status', true);
    },
  },
  {
    title: '责任人',
    dataIndex: 'dutyPerson',
    width: 100,
  },
  {
    title: '整改期限',
    dataIndex: 'deadline',
    width: 165,
  },
  {
    title: '是否逾期',
    dataIndex: 'overdueFlag',
    width: 100,
    customRender: ({ record }) => {
      // 逾期用红色文字醒目提示
      if (record.overdueFlag === '1') {
        return h('span', { style: { color: '#f5222d' } }, '已逾期');
      }
      return '未逾期';
    },
  },
  {
    title: '复查人',
    dataIndex: 'reviewPerson',
    width: 100,
  },
];

/** 查询表单 */
export const searchFormSchema: FormSchema[] = [
  {
    field: 'hazardNo',
    label: '隐患编号',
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
    field: 'hazardLevel',
    label: '隐患等级',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_hazard_level',
      placeholder: '请选择隐患等级',
    },
    colProps: { span: 6 },
  },
  {
    field: 'hazardStatus',
    label: '状态',
    component: 'JDictSelectTag',
    componentProps: {
      dictCode: 'lab_hazard_status',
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
    field: 'hazardLevel',
    label: '隐患等级',
    component: 'JDictSelectTag',
    required: true,
    componentProps: {
      dictCode: 'lab_hazard_level',
      placeholder: '请选择隐患等级',
    },
    colProps: { span: 12 },
  },
  {
    field: 'hazardDesc',
    label: '隐患描述',
    component: 'InputTextArea',
    required: true,
    componentProps: {
      rows: 3,
      placeholder: '请描述发现的隐患，如：实验台电源插座破损、消防通道堆放杂物等',
    },
    colProps: { span: 24 },
  },
  {
    field: 'dutyPerson',
    label: '整改责任人',
    component: 'Input',
    componentProps: {
      placeholder: '请输入整改责任人姓名',
    },
    colProps: { span: 12 },
  },
  {
    field: 'deadline',
    label: '整改期限',
    component: 'DatePicker',
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      style: { width: '100%' },
      placeholder: '请选择整改期限',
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
