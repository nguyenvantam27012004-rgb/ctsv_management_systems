<script setup>
import { ref } from 'vue';

const visible = ref(false);
const step = ref(1); 
const exam = ref(''); 
const otp = ref('');
const newPassword = ref('');
const loading = ref(false);
defineExpose({ visible });
const handleStep1 = async () => {
    loading.value = true;
    const res = await fetch('http://localhost:8080/auth/forgot-password', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ exam: exam.value })
    });
    if (res.ok) step.value = 2;
    loading.value = false;
};

const handleStep2 = async () => {
    loading.value = true;
    const res = await fetch('http://localhost:8080/auth/reset-password', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ exam: exam.value, resetToken: otp.value, newPassword: newPassword.value })
    });
    if (res.ok) {
        visible.value = false;
        step.value = 1;
        alert("Khôi phục mật khẩu thành công!");
    }
    loading.value = false;
};
</script>

<template>
    <Dialog v-model:visible="visible" modal header="Khôi phục mật khẩu" style="width: 400px">
        <div v-if="step === 1" class="flex flex-col gap-4">
            <InputText v-model="exam" placeholder="Nhập Email hoặc Username" fluid />
            <Button label="Gửi mã OTP" :loading="loading" @click="handleStep1" />
        </div>
        <div v-else class="flex flex-col gap-4">
            <InputText v-model="otp" placeholder="Nhập mã OTP" fluid />
            <Password v-model="newPassword" placeholder="Mật khẩu mới" fluid />
            <Button label="Xác nhận" :loading="loading" @click="handleStep2" />
        </div>
    </Dialog>
</template>