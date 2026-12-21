<template>
  <div>
    <BasicTable @register="registerTable" :rowSelection="rowSelection">
      <template #tableTitle>
        <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleAdd" v-auth="'lab:hazard:add'">登记隐患</a-button>
        <a-button type="primary" preIcon="ant-design:export-outlined" @click="onExportXls" v-auth="'lab:hazard:exportXls'">导出</a-button>
        <a-dropdown v-if="checkedKeys.length > 0">
          <template #overlay>
            <a-menu>
              <a-menu-item key="1" @click="batchHandleDelete">
                <Icon icon="ant-design:delete-outlined" />
                删除
              </a-menu-item>
            </a-menu>
          </template>
          <a-button>
            批量操作
            <Icon style="font-size: 12px" icon="ant-design:down-outlined" />
          </a-button>
        </a-dropdown>
      </template>
      <template #action="{ record }">
        <TableAction :actions="getTableAction(record)" />
      </template>
    </BasicTable>
    <HazardModal @register="registerModal" @success="reload" />
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed, createVNode } from 'vue';
  import { Modal, Input, Select } from 'ant-design-vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useModal } from '/@/components/Modal';
  import { useMethods } from '/@/hooks/system/useMethods';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { filterObj } from '/@/utils/common/compUtils';
  import HazardModal from './HazardModal.vue';
  import { getHazardList, deleteHazard, batchDeleteHazard, rectifyHazard, reviewHazard, getExportUrl } from './hazard.api';
  import { columns, searchFormSchema } from './hazard.data';

  const { createMessage } = useMessage();
  const checkedKeys = ref<Array<string | number>>([]);
  const [registerModal, { openModal }] = useModal();
  const { handleExportXls } = useMethods();

  const [registerTable, { reload }] = useTable({
    title: '实验室隐患整改',
    api: getHazardList,
    columns,
    formConfig: {
      schemas: searchFormSchema,
      autoAdvancedCol: 4,
    },
    useSearchForm: true,
    showTableSetting: true,
    bordered: true,
    showIndexColumn: false,
    tableSetting: { fullScreen: true },
    canResize: false,
    rowKey: 'id',
    actionColumn: {
      width: 240,
      title: '操作',
      dataIndex: 'action',
      slots: { customRender: 'action' },
    },
  });

  const rowSelection = {
    type: 'checkbox',
    columnWidth: 40,
    selectedRowKeys: checkedKeys,
    onChange: onSelectChange,
  };

  const exportParams = computed(() => {
    let paramsForm = {};
    if (checkedKeys.value && checkedKeys.value.length > 0) {
      paramsForm['selections'] = checkedKeys.value.join(',');
    }
    return filterObj(paramsForm);
  });

  function onExportXls() {
    handleExportXls('实验室隐患整改', getExportUrl, exportParams.value);
  }

  function onSelectChange(selectedRowKeys: (string | number)[]) {
    checkedKeys.value = selectedRowKeys;
  }

  /**
   * 操作列：按隐患状态动态展示可执行的操作
   * 1 待整改 / 2 整改中 → 可提交整改；3 待复查 → 可复查销号；编辑、删除始终可用
   */
  function getTableAction(record) {
    const actions: any[] = [];
    if (record.hazardStatus === '1' || record.hazardStatus === '2') {
      actions.push({
        label: '提交整改',
        auth: 'lab:hazard:rectify',
        onClick: handleRectify.bind(null, record),
      });
    }
    if (record.hazardStatus === '3') {
      actions.push({
        label: '复查',
        auth: 'lab:hazard:review',
        onClick: handleReview.bind(null, record),
      });
    }
    actions.push({
      label: '编辑',
      auth: 'lab:hazard:edit',
      onClick: handleEdit.bind(null, record),
    });
    actions.push({
      label: '删除',
      auth: 'lab:hazard:delete',
      popConfirm: {
        title: '是否确认删除',
        confirm: handleDelete.bind(null, record),
      },
    });
    return actions;
  }

  /** 提交整改：弹窗收集整改说明（必填） */
  function handleRectify(record) {
    const rectifyDesc = ref('');
    Modal.confirm({
      title: '提交整改',
      width: 560,
      content: () =>
        createVNode('div', {}, [
          createVNode('p', {}, `隐患编号：${record.hazardNo}，实验室：${record.roomName}`),
          createVNode('p', {}, `隐患描述：${record.hazardDesc}`),
          createVNode(Input.TextArea, {
            rows: 3,
            placeholder: '请填写整改说明（必填），如：已更换破损插座并复查合格',
            'onUpdate:value': (val) => (rectifyDesc.value = val),
          }),
        ]),
      okText: '提交整改',
      cancelText: '取消',
      onOk: () => {
        if (!rectifyDesc.value) {
          createMessage.error('请填写整改说明！');
          return Promise.reject();
        }
        return rectifyHazard({ id: record.id, rectifyDesc: rectifyDesc.value }, reload);
      },
    });
  }

  /** 复查销号：弹窗选择通过/不通过并填写复查意见（不通过必填） */
  function handleReview(record) {
    const reviewResult = ref('1');
    const reviewRemark = ref('');
    Modal.confirm({
      title: '隐患复查销号',
      width: 560,
      content: () =>
        createVNode('div', {}, [
          createVNode('p', {}, `隐患编号：${record.hazardNo}，实验室：${record.roomName}`),
          createVNode('p', {}, `整改说明：${record.rectifyDesc || '（无）'}`),
          createVNode(Select, {
            value: reviewResult.value,
            style: { width: '100%', marginBottom: '8px' },
            options: [
              { label: '复查通过（销号）', value: '1' },
              { label: '复查不通过（退回整改）', value: '2' },
            ],
            onChange: (val) => (reviewResult.value = val),
          }),
          createVNode(Input.TextArea, {
            rows: 3,
            placeholder: '请填写复查意见（复查不通过时必填）',
            'onUpdate:value': (val) => (reviewRemark.value = val),
          }),
        ]),
      okText: '确认复查',
      cancelText: '取消',
      onOk: () => {
        if (reviewResult.value === '2' && !reviewRemark.value) {
          createMessage.error('复查不通过必须填写意见！');
          return Promise.reject();
        }
        return reviewHazard({ id: record.id, reviewResult: reviewResult.value, reviewRemark: reviewRemark.value }, reload);
      },
    });
  }

  function handleAdd() {
    openModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openModal(true, { record, isUpdate: true });
  }

  async function handleDelete(record) {
    await deleteHazard({ id: record.id }, reload);
  }

  async function batchHandleDelete() {
    await batchDeleteHazard({ ids: checkedKeys.value }, reload);
  }
</script>
