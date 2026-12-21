<template>
  <BasicModal v-bind="$attrs" @register="registerModal" :title="title" @ok="handleSubmit" width="60%">
    <BasicForm @register="registerForm" />
    <div style="margin-top: 8px; color: #999">
      提示：提交时系统会自动检测该实验室在所选时段是否已被预约（待审核与已通过的预约均占用时段）。
    </div>
  </BasicModal>
</template>
<script lang="ts" setup>
  import { ref, computed, unref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form/index';
  import { formSchema } from './booking.data';
  import { saveOrUpdateBooking, getBookingById } from './booking.api';
  import { getDeviceListByRoom } from '../device/device.api';

  const emit = defineEmits(['register', 'success']);
  const isUpdate = ref(true);
  /** 可选设备缓存，用于提交时把设备ID翻译为设备明细 */
  const deviceOptions = ref<any[]>([]);

  const [registerForm, { resetFields, setFieldsValue, validate }] = useForm({
    labelWidth: 120,
    schemas: formSchema,
    showActionButtonGroup: false,
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    await resetFields();
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    // 加载可选设备（仅正常状态设备）
    deviceOptions.value = (await getDeviceListByRoom({})) || [];
    if (unref(isUpdate)) {
      const record = await getBookingById({ id: data.record.id });
      const deviceIds = (record.deviceList || []).map((item) => item.deviceId);
      await setFieldsValue({ ...record, deviceIds });
    }
  });

  const title = computed(() => (!unref(isUpdate) ? '提交实验室预约申请' : '编辑预约申请'));

  async function handleSubmit() {
    try {
      const values = await validate();
      // 设备明细：所选设备ID -》 子表数据
      const deviceList = (values.deviceIds || []).map((id) => {
        const device = deviceOptions.value.find((item) => item.id === id);
        return { deviceId: id, deviceName: device ? device.deviceName : '', num: 1 };
      });
      delete values.deviceIds;
      setModalProps({ confirmLoading: true });
      await saveOrUpdateBooking({ ...values, deviceList }, isUpdate.value);
      closeModal();
      emit('success');
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>
