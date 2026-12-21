<template>
  <div>
    <BasicTable @register="registerTable" :rowSelection="rowSelection">
      <template #tableTitle>
        <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleAdd" v-auth="'lab:access:add'">新增</a-button>
        <a-button type="primary" preIcon="ant-design:export-outlined" @click="onExportXls" v-auth="'lab:access:exportXls'">导出</a-button>
        <a-button type="primary" preIcon="ant-design:clock-circle-outlined" @click="handleExpiring" v-auth="'lab:access:add'">即将到期资格</a-button>
        <a-upload
          name="file"
          :showUploadList="false"
          :customRequest="(file) => handleImportXls(file, getImportUrl, reload)"
        >
          <a-button type="primary" preIcon="ant-design:import-outlined" v-auth="'lab:access:add'">导入</a-button>
        </a-upload>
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
    <AccessModal @register="registerModal" @success="reload" />
    <BasicModal
      @register="registerExpiringModal"
      title="30 天内即将到期的准入资格"
      :footer="null"
      :canFullscreen="false"
      width="70%"
    >
      <BasicTable @register="registerExpiringTable">
        <template #expiring-action="{ record }">
          <TableAction
            :actions="[
              {
                label: '查看',
                onClick: handleEdit.bind(null, record),
                auth: 'lab:access:edit',
              },
            ]"
          />
        </template>
      </BasicTable>
    </BasicModal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed } from 'vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { BasicModal, useModal } from '/@/components/Modal';
  import { useMethods } from '/@/hooks/system/useMethods';
  import { filterObj } from '/@/utils/common/compUtils';
  import { render } from '/@/utils/common/renderUtils';
  import AccessModal from './AccessModal.vue';
  import { getAccessList, deleteAccess, batchDeleteAccess, getExpiring, getExportUrl, getImportUrl } from './access.api';
  import { columns, searchFormSchema } from './access.data';

  const checkedKeys = ref<Array<string | number>>([]);
  const [registerModal, { openModal }] = useModal();
  const [registerExpiringModal, { openModal: openExpiringModal }] = useModal();
  const { handleExportXls, handleImportXls } = useMethods();

  const [registerTable, { reload }] = useTable({
    title: '实验室安全准入资格',
    api: getAccessList,
    columns,
    formConfig: {
      schemas: searchFormSchema,
      autoAdvancedCol: 3,
    },
    useSearchForm: true,
    showTableSetting: true,
    bordered: true,
    showIndexColumn: false,
    tableSetting: { fullScreen: true },
    canResize: false,
    rowKey: 'id',
    actionColumn: {
      width: 160,
      title: '操作',
      dataIndex: 'action',
      slots: { customRender: 'action' },
    },
  });

  /** 即将到期资格弹窗表格 */
  const [registerExpiringTable, { reload: reloadExpiring }] = useTable({
    api: async () => {
      const data = await getExpiring();
      let items = Array.isArray(data) ? data : (data?.records ?? data?.result ?? []);
      // 统一成 BasicTable 默认 fetchSetting 需要的 { records, total } 结构
      return { records: items, total: items.length };
    },
    columns: [
      { title: '用户姓名', dataIndex: 'userName', width: 120, align: 'left' },
      { title: '用户ID', dataIndex: 'userId', width: 120, align: 'left' },
      {
        title: '适用实验室',
        dataIndex: 'roomName',
        width: 180,
        align: 'left',
        customRender: ({ record }) => (record.roomName ? record.roomName : '全院通用'),
      },
      {
        title: '准入等级',
        dataIndex: 'accessLevel',
        width: 100,
        customRender: ({ record }) => render.renderDict(record.accessLevel, 'lab_access_level', true),
      },
      { title: '考试成绩', dataIndex: 'examScore', width: 90, align: 'right' },
      { title: '有效期至', dataIndex: 'expireTime', width: 170 },
      { title: '备注', dataIndex: 'remark', width: 160 },
    ],
    showIndexColumn: false,
    showTableSetting: false,
    bordered: true,
    canResize: false,
    rowKey: 'id',
    pagination: false,
    actionColumn: {
      width: 100,
      title: '操作',
      dataIndex: 'action',
      slots: { customRender: 'expiring-action' },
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
    handleExportXls('实验室安全准入资格', getExportUrl, exportParams.value);
  }

  function onSelectChange(selectedRowKeys: (string | number)[]) {
    checkedKeys.value = selectedRowKeys;
  }

  async function handleExpiring() {
    openExpiringModal(true, {});
    await reloadExpiring();
  }

  function getTableAction(record) {
    return [
      {
        label: '编辑',
        onClick: handleEdit.bind(null, record),
        auth: 'lab:access:edit',
      },
      {
        label: '删除',
        auth: 'lab:access:delete',
        popConfirm: {
          title: '是否确认删除',
          confirm: handleDelete.bind(null, record),
        },
      },
    ];
  }

  function handleAdd() {
    openModal(true, { isUpdate: false });
  }

  function handleEdit(record) {
    openModal(true, { record, isUpdate: true });
  }

  async function handleDelete(record) {
    await deleteAccess({ id: record.id }, reload);
  }

  async function batchHandleDelete() {
    await batchDeleteAccess({ ids: checkedKeys.value }, reload);
  }
</script>
