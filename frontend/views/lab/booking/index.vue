<template>
  <div>
    <BasicTable @register="registerTable" :rowSelection="rowSelection">
      <template #tableTitle>
        <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleAdd" v-auth="'lab:booking:add'">提交预约申请</a-button>
        <a-button type="primary" preIcon="ant-design:export-outlined" @click="onExportXls" v-auth="'lab:booking:exportXls'">导出</a-button>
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
    <BookingModal @register="registerModal" @success="reload" />
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed, createVNode } from 'vue';
  import { Modal, Input } from 'ant-design-vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useModal } from '/@/components/Modal';
  import { useMethods } from '/@/hooks/system/useMethods';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { filterObj } from '/@/utils/common/compUtils';
  import BookingModal from './BookingModal.vue';
  import {
    getBookingList,
    deleteBooking,
    batchDeleteBooking,
    auditBooking,
    cancelBooking,
    getExportUrl,
  } from './booking.api';
  import { columns, searchFormSchema } from './booking.data';

  const { createMessage } = useMessage();
  const checkedKeys = ref<Array<string | number>>([]);
  const [registerModal, { openModal }] = useModal();
  const { handleExportXls } = useMethods();

  const [registerTable, { reload }] = useTable({
    title: '实验室预约管理',
    api: getBookingList,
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
      width: 220,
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
    handleExportXls('实验室预约单', getExportUrl, exportParams.value);
  }

  function onSelectChange(selectedRowKeys: (string | number)[]) {
    checkedKeys.value = selectedRowKeys;
  }

  /**
   * 操作列：按预约状态动态展示可执行的操作
   */
  function getTableAction(record) {
    const actions: any[] = [];
    if (record.bookingStatus === '0') {
      actions.push({
        label: '审批通过',
        auth: 'lab:booking:audit',
        onClick: handlePass.bind(null, record),
      });
      actions.push({
        label: '驳回',
        auth: 'lab:booking:audit',
        onClick: handleReject.bind(null, record),
      });
      actions.push({
        label: '编辑',
        auth: 'lab:booking:edit',
        onClick: handleEdit.bind(null, record),
      });
    }
    if (record.bookingStatus === '0' || record.bookingStatus === '1') {
      actions.push({
        label: '取消',
        auth: 'lab:booking:edit',
        popConfirm: {
          title: '确认取消该预约并释放时段？',
          confirm: handleCancel.bind(null, record),
        },
      });
    }
    actions.push({
      label: '删除',
      auth: 'lab:booking:delete',
      popConfirm: {
        title: '是否确认删除',
        confirm: handleDelete.bind(null, record),
      },
    });
    return actions;
  }

  /** 审批通过 */
  function handlePass(record) {
    Modal.confirm({
      title: '审批通过',
      content: `确认通过预约单【${record.bookingNo}】吗？通过后该时段将被占用。`,
      okText: '确认通过',
      cancelText: '取消',
      onOk: () => auditBooking({ id: record.id, bookingStatus: '1', auditRemark: '同意' }, reload),
    });
  }

  /** 审批驳回（必须填写理由） */
  function handleReject(record) {
    const remark = ref('');
    Modal.confirm({
      title: '审批驳回',
      content: () =>
        createVNode('div', {}, [
          createVNode('p', {}, `预约单：${record.bookingNo}，申请人：${record.applicantName}`),
          createVNode(Input.TextArea, {
            rows: 3,
            placeholder: '请填写驳回理由（必填）',
            'onUpdate:value': (val) => (remark.value = val),
          }),
        ]),
      okText: '确认驳回',
      cancelText: '取消',
      onOk: () => {
        if (!remark.value) {
          createMessage.error('请填写驳回理由！');
          return Promise.reject();
        }
        return auditBooking({ id: record.id, bookingStatus: '2', auditRemark: remark.value }, reload);
      },
    });
  }

  /** 取消预约 */
  async function handleCancel(record) {
    await cancelBooking({ id: record.id, remark: '申请人取消预约' }, reload);
  }

  function handleAdd() {
    openModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openModal(true, { record, isUpdate: true });
  }

  async function handleDelete(record) {
    await deleteBooking({ id: record.id }, reload);
  }

  async function batchHandleDelete() {
    await batchDeleteBooking({ ids: checkedKeys.value }, reload);
  }
</script>
