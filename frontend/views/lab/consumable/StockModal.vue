<template>
  <BasicModal v-bind="$attrs" @register="registerModal" :title="title" @ok="handleSubmit" width="500px">
    <BasicForm @register="registerForm" />
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form/index';
  import { stockFormSchema } from './consumable.data';
  import { stockInConsumable, stockOutConsumable } from './consumable.api';

  /** 模式：in 入库，out 领用 */
  const props = withDefaults(defineProps<{ mode?: 'in' | 'out' }>(), { mode: 'in' });

  const emit = defineEmits(['register', 'success']);

  const isIn = computed(() => props.mode === 'in');

  const [registerForm, { resetFields, setFieldsValue, validate, updateSchema }] = useForm({
    labelWidth: 110,
    schemas: stockFormSchema,
    showActionButtonGroup: false,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    setModalProps({ confirmLoading: false });
    // 领用才需要选择关联实验室，入库时隐藏该字段
    await updateSchema([
      {
        field: 'handlerName',
        label: unref(isIn) ? '经办人' : '领用人',
        componentProps: { placeholder: unref(isIn) ? '请输入经办人姓名' : '请输入领用人姓名' },
      },
      { field: 'roomId', show: !unref(isIn) },
      { field: 'remark', componentProps: { placeholder: unref(isIn) ? '请输入入库备注' : '请输入领用备注' } },
    ]);
    if (data?.record) {
      await setFieldsValue({
        consumableId: data.record.id,
        consumableName: data.record.consumableName,
        num: undefined,
        handlerName: '',
        // 默认带入耗材存放实验室，便于流水记录关联实验室
        roomId: data.record.roomId,
        remark: '',
      });
    }
  });

  const title = computed(() => (unref(isIn) ? '耗材入库' : '耗材领用'));

  async function handleSubmit() {
    try {
      const values = await validate();
      setModalProps({ confirmLoading: true });
      if (unref(isIn)) {
        delete values.roomId;
        delete values.consumableName;
        await stockInConsumable(values, () => {});
      } else {
        delete values.consumableName;
        await stockOutConsumable(values, () => {});
      }
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>
