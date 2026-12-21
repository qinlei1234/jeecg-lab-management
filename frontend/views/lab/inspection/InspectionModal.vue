<template>
  <BasicModal v-bind="$attrs" @register="registerModal" :title="title" @ok="handleSubmit" width="60%">
    <BasicForm @register="registerForm" />
    <div style="margin-top: 8px; color: #999">
      提示：巡检结果选择“发现隐患”时，隐患数量可先填 0，之后到“隐患整改”页面登记具体隐患并跟踪整改闭环。
    </div>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form/index';
  import { formSchema } from './inspection.data';
  import { saveOrUpdateInspection, getInspectionById } from './inspection.api';
  import { getRoomListAll } from '../room/room.api';

  const emit = defineEmits(['register', 'success']);
  const isUpdate = ref(true);
  /** 实验室下拉缓存，用于提交时把实验室ID翻译为实验室名称 */
  const roomOptions = ref<any[]>([]);

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    labelWidth: 120,
    schemas: formSchema,
    showActionButtonGroup: false,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    roomOptions.value = (await getRoomListAll()) || [];
    if (unref(isUpdate)) {
      const record = await getInspectionById({ id: data.record.id });
      await setFieldsValue({ ...record });
    }
  });

  const title = computed(() => (!unref(isUpdate) ? '新增巡检记录' : '编辑巡检记录'));

  async function handleSubmit() {
    try {
      const values = await validate();
      // 实验室名称由所选实验室回填，避免更换实验室后列表名称与ID不一致
      const room = roomOptions.value.find((item) => item.id === values.roomId);
      setModalProps({ confirmLoading: true });
      await saveOrUpdateInspection({ ...values, roomName: room ? room.roomName : values.roomName }, isUpdate.value);
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>
