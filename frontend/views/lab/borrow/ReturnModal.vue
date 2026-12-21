<template>
  <BasicModal v-bind="$attrs" @register="registerModal" :title="title" @ok="handleSubmit" width="55%">
    <BasicForm @register="registerForm" />
    <div style="margin-top: 8px; color: #999">
      提示：完好性为「损坏」或「缺失」时必须填写说明，并按实际情况登记赔偿金额与扣减信用分；完好归还时系统自动为借用人加信用分。
    </div>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form/index';
  import { returnFormSchema } from './borrow.data';
  import { returnDevice } from './borrow.api';

  const emit = defineEmits(['register', 'success']);
  const isUpdate = ref(true);

  const [registerForm, { resetFields, setFieldsValue, updateSchema, getFieldsValue, validate }] = useForm({
    labelWidth: 120,
    schemas: returnFormSchema,
    showActionButtonGroup: false,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    const record = data.record || {};
    await setFieldsValue({ id: record.id });
    // 完好性为「损坏」或「缺失」时，损坏说明必填
    await updateSchema([
      {
        field: 'damageRemark',
        rules: [
          {
            required: true,
            validator: async (_rule, value) => {
              const formModel = getFieldsValue() || {};
              const condition = formModel.deviceCondition;
              if ((condition === '2' || condition === '3') && !value) {
                return Promise.reject('设备损坏或缺失时必须填写说明！');
              }
              return Promise.resolve();
            },
          },
        ],
      },
    ]);
  });

  const title = computed(() => '设备归还验收');

  async function handleSubmit() {
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      await returnDevice(values, () => {
        closeModal();
        emit('success');
      });
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>
