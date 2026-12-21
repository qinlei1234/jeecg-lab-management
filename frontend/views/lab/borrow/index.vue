<template>
  <div>
    <BasicTable @register="registerTable" :rowSelection="rowSelection">
      <template #tableTitle>
        <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleAdd" v-auth="'lab:borrow:add'">新增借用</a-button>
        <a-button type="primary" preIcon="ant-design:export-outlined" @click="onExportXls" v-auth="'lab:borrow:exportXls'">导出</a-button>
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
    <BorrowModal @register="registerModal" @success="reload" />
    <ReturnModal @register="registerReturnModal" @success="reload" />
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed } from 'vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useModal } from '/@/components/Modal';
  import { useMethods } from '/@/hooks/system/useMethods';
  import { filterObj } from '/@/utils/common/compUtils';
  import BorrowModal from './BorrowModal.vue';
  import ReturnModal from './ReturnModal.vue';
  import { getBorrowList, deleteBorrow, batchDeleteBorrow, getExportUrl } from './borrow.api';
  import { columns, searchFormSchema } from './borrow.data';

  const checkedKeys = ref<Array<string | number>>([]);
  const [registerModal, { openModal }] = useModal();
  const [registerReturnModal, { openModal: openReturnModal }] = useModal();
  const { handleExportXls } = useMethods();

  const [registerTable, { reload }] = useTable({
    title: '设备借用管理',
    api: getBorrowList,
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
      width: 200,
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
    handleExportXls('设备借用单', getExportUrl, exportParams.value);
  }

  function onSelectChange(selectedRowKeys: (string | number)[]) {
    checkedKeys.value = selectedRowKeys;
  }

  /**
   * 操作列：仅「借用中」「已逾期」的单据显示归还按钮
   */
  function getTableAction(record) {
    const actions: any[] = [];
    if (record.borrowStatus === '1' || record.borrowStatus === '3') {
      actions.push({
        label: '归还',
        auth: 'lab:borrow:return',
        onClick: handleReturn.bind(null, record),
      });
      actions.push({
        label: '编辑',
        auth: 'lab:borrow:edit',
        onClick: handleEdit.bind(null, record),
      });
    }
    actions.push({
      label: '删除',
      auth: 'lab:borrow:delete',
      popConfirm: {
        title: '是否确认删除',
        confirm: handleDelete.bind(null, record),
      },
    });
    return actions;
  }

  /** 归还验收 */
  function handleReturn(record) {
    openReturnModal(true, { record, isUpdate: true });
  }

  function handleAdd() {
    openModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openModal(true, { record, isUpdate: true });
  }

  async function handleDelete(record) {
    await deleteBorrow({ id: record.id }, reload);
  }

  async function batchHandleDelete() {
    await batchDeleteBorrow({ ids: checkedKeys.value }, reload);
  }
</script>
