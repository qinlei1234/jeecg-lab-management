<template>
  <div>
    <BasicTable @register="registerTable" :rowSelection="rowSelection">
      <template #tableTitle>
        <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleAdd" v-auth="'lab:credit:add'">新增记录</a-button>
        <a-button type="primary" preIcon="ant-design:export-outlined" @click="onExportXls" v-auth="'lab:credit:exportXls'">导出</a-button>
        <a-button type="primary" preIcon="ant-design:bar-chart-outlined" @click="handleRanking">信用分排行</a-button>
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
    <CreditRecordModal @register="registerModal" @success="reload" />
    <BasicModal @register="registerRankModal" title="用户信用分排行（升序，靠前为信用风险用户）" :footer="null" width="50%">
      <a-table :dataSource="rankingData" :columns="rankingColumns" :pagination="false" size="small" rowKey="userId">
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'level'">
            <a-tag :color="record.score >= 100 ? 'green' : record.score >= 80 ? 'blue' : record.score >= 60 ? 'orange' : 'red'">
              {{ record.score >= 100 ? '优秀' : record.score >= 80 ? '良好' : record.score >= 60 ? '警告' : '黑名单' }}
            </a-tag>
          </template>
        </template>
      </a-table>
    </BasicModal>
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed } from 'vue';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { BasicModal, useModal } from '/@/components/Modal';
  import { useMethods } from '/@/hooks/system/useMethods';
  import { filterObj } from '/@/utils/common/compUtils';
  import CreditRecordModal from './CreditRecordModal.vue';
  import { getCreditList, deleteCredit, batchDeleteCredit, getCreditRanking, getExportUrl } from './credit.api';
  import { columns, searchFormSchema } from './credit.data';

  const checkedKeys = ref<Array<string | number>>([]);
  const [registerModal, { openModal }] = useModal();
  const [registerRankModal, { openModal: openRankModal }] = useModal();
  const { handleExportXls } = useMethods();

  const rankingData = ref<any[]>([]);
  const rankingColumns = [
    { title: '用户姓名', dataIndex: 'userName', width: 140 },
    { title: '当前信用分', dataIndex: 'score', width: 120 },
    { title: '信用等级', dataIndex: 'level', width: 120 },
  ];

  const [registerTable, { reload }] = useTable({
    title: '用户信用分与违规记录',
    api: getCreditList,
    columns,
    formConfig: {
      schemas: searchFormSchema,
      autoAdvancedCol: 2,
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
    handleExportXls('用户信用分记录', getExportUrl, exportParams.value);
  }

  function onSelectChange(selectedRowKeys: (string | number)[]) {
    checkedKeys.value = selectedRowKeys;
  }

  async function handleRanking() {
    const res = await getCreditRanking();
    rankingData.value = res || [];
    openRankModal(true);
  }

  function getTableAction(record) {
    return [
      {
        label: '编辑',
        onClick: handleEdit.bind(null, record),
        auth: 'lab:credit:add',
      },
      {
        label: '删除',
        auth: 'lab:credit:delete',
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
    await deleteCredit({ id: record.id }, reload);
  }

  async function batchHandleDelete() {
    await batchDeleteCredit({ ids: checkedKeys.value }, reload);
  }
</script>
