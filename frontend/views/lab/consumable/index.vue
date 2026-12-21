<template>
  <div>
    <BasicTable @register="registerTable" :rowSelection="rowSelection">
      <template #tableTitle>
        <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleAdd" v-auth="'lab:consumable:add'">新增</a-button>
        <a-button type="primary" preIcon="ant-design:export-outlined" @click="onExportXls" v-auth="'lab:consumable:exportXls'">导出</a-button>
        <a-upload
          name="file"
          :showUploadList="false"
          :customRequest="(file) => handleImportXls(file, getImportUrl, reload)"
        >
          <a-button type="primary" preIcon="ant-design:import-outlined" v-auth="'lab:consumable:add'">导入</a-button>
        </a-upload>
        <a-button type="primary" preIcon="ant-design:alert-outlined" @click="handleLowStock">低库存预警</a-button>
        <a-button type="primary" preIcon="ant-design:profile-outlined" @click="handleRecord">库存流水</a-button>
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
    <ConsumableModal @register="registerModal" @success="reload" />
    <!-- 入库（mode=in）与领用（mode=out）共用一个弹窗组件 -->
    <StockModal mode="in" @register="registerInModal" @success="reload" />
    <StockModal mode="out" @register="registerOutModal" @success="reload" />
    <!-- 库存流水弹窗：展示 lab_consumable_record 列表 -->
    <BasicModal
      v-bind="$attrs"
      @register="registerRecordModal"
      title="库存流水"
      :showOkBtn="false"
      width="1100px"
      destroyOnClose
    >
      <BasicTable @register="registerRecordTable" :scroll="{ y: 420 }" />
    </BasicModal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed, createVNode } from 'vue';
  import { Modal } from 'ant-design-vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { BasicModal, useModal } from '/@/components/Modal';
  import { useMethods } from '/@/hooks/system/useMethods';
  import { filterObj } from '/@/utils/common/compUtils';
  import ConsumableModal from './ConsumableModal.vue';
  import StockModal from './StockModal.vue';
  import {
    getConsumableList,
    deleteConsumable,
    batchDeleteConsumable,
    getLowStockList,
    getConsumableRecordList,
    getExportUrl,
    getImportUrl,
  } from './consumable.api';
  import { columns, searchFormSchema, recordColumns, recordSearchFormSchema } from './consumable.data';

  const checkedKeys = ref<Array<string | number>>([]);
  const [registerModal, { openModal }] = useModal();
  const [registerInModal, { openModal: openInModal }] = useModal();
  const [registerOutModal, { openModal: openOutModal }] = useModal();
  const [registerRecordModal, { openModal: openRecordModal }] = useModal();
  const { handleExportXls, handleImportXls } = useMethods();

  const [registerTable, { reload }] = useTable({
    title: '耗材台账',
    api: getConsumableList,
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
      width: 270,
      title: '操作',
      dataIndex: 'action',
      slots: { customRender: 'action' },
    },
  });

  // 库存流水表格：随弹窗 destroyOnClose 重建，打开时自动按 consumableId 拉取流水
  const recordConsumableId = ref('');
  const [registerRecordTable] = useTable({
    title: '耗材出入库流水',
    api: getConsumableRecordList,
    columns: recordColumns,
    // 打开弹窗时传入的耗材ID作为固定过滤条件
    beforeFetch: (params) => {
      if (recordConsumableId.value) {
        params.consumableId = recordConsumableId.value;
      }
      return params;
    },
    formConfig: {
      schemas: recordSearchFormSchema,
      autoAdvancedCol: 2,
    },
    useSearchForm: true,
    showTableSetting: false,
    bordered: true,
    showIndexColumn: false,
    canResize: false,
    rowKey: 'id',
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
    handleExportXls('耗材台账', getExportUrl, exportParams.value);
  }

  function onSelectChange(selectedRowKeys: (string | number)[]) {
    checkedKeys.value = selectedRowKeys;
  }

  function getTableAction(record) {
    return [
      {
        label: '入库',
        auth: 'lab:consumable:in',
        onClick: handleIn.bind(null, record),
      },
      {
        label: '领用',
        auth: 'lab:consumable:out',
        onClick: handleOut.bind(null, record),
      },
      {
        label: '流水',
        onClick: handleRecord.bind(null, record),
      },
      {
        label: '编辑',
        auth: 'lab:consumable:edit',
        onClick: handleEdit.bind(null, record),
      },
      {
        label: '删除',
        auth: 'lab:consumable:delete',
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

  /** 入库 */
  function handleIn(record) {
    openInModal(true, { record });
  }

  /** 领用 */
  function handleOut(record) {
    openOutModal(true, { record });
  }

  async function handleDelete(record) {
    await deleteConsumable({ id: record.id }, reload);
  }

  async function batchHandleDelete() {
    await batchDeleteConsumable({ ids: checkedKeys.value }, reload);
  }

  /** 打开库存流水弹窗（携带耗材ID，只展示该耗材的出入库记录） */
  function handleRecord(record?) {
    recordConsumableId.value = record?.id || '';
    openRecordModal(true, { consumableId: record?.id });
  }

  /** 低库存预警：当前库存 < 安全库存 的耗材清单 */
  async function handleLowStock() {
    const list = (await getLowStockList()) || [];
    if (list.length === 0) {
      Modal.info({ title: '低库存预警', content: '当前没有低于安全库存的耗材，库存充足。' });
      return;
    }
    const nodes = list.map((item, index) =>
      createVNode('div', { style: 'margin-bottom: 6px' }, [
        createVNode('span', { style: 'color: #f5222d; font-weight: bold' }, `${index + 1}. ${item.consumableName}`),
        createVNode('span', {}, `　编号：${item.consumableCode}　当前库存：${item.stockNum ?? 0}　安全库存：${item.safetyStock ?? 0}`),
      ])
    );
    Modal.info({
      title: `低库存预警（共 ${list.length} 项）`,
      width: 640,
      content: createVNode('div', {}, nodes),
    });
  }
</script>
