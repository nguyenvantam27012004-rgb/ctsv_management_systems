<script setup>
import { ref } from 'vue';

const props = defineProps({
    visible: Boolean
});
const emit = defineEmits(['update:visible', 'success']);

const oldPassword = ref('');
const newPassword = ref('');
const confirmPassword = ref('');
const loading = ref(false);
const errorMessage = ref('');

const handleChangePassword = async () => {
    if (newPassword.value !== confirmPassword.value) {
        errorMessage.value = 'Mật khẩu mới không khớp';
        return;
    }
    
    loading.value = true;
    errorMessage.value = '';

    try {
        const response = await fetch('http://localhost:8080/auth/change-password', {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify({
                oldPassword: oldPassword.value,
                newPassword: newPassword.value
            })
        });

        const result = await response.json();

        if (!response.ok) throw new Error(result.message || 'Thay đổi mật khẩu thất bại');

        emit('success');
        emit('update:visible', false);
        oldPassword.value = '';
        newPassword.value = '';
        confirmPassword.value = '';
    } catch (error) {
        errorMessage.value = error.message;
    } finally {
        loading.value = false;
    }
};
</script>

<template>
    <Dialog :visible="visible" @update:visible="$emit('update:visible', $event)" appendTo="body" header="Đổi mật khẩu" modal style="width: 400px">
        <div class="flex flex-col gap-4">
            <div v-if="errorMessage" class="p-2 bg-red-100 text-red-600 text-sm rounded">{{ errorMessage }}</div>
            
            <div class="field">
                <label class="block mb-1">Mật khẩu cũ</label>
                <Password v-model="oldPassword" toggleMask fluid :feedback="false" />
            </div>
            <div class="field">
                <label class="block mb-1">Mật khẩu mới</label>
                <Password v-model="newPassword" toggleMask fluid />
            </div>
            <div class="field">
                <label class="block mb-1">Xác nhận mật khẩu</label>
                <Password v-model="confirmPassword" toggleMask fluid :feedback="false" />
            </div>
        </div>
        <template #footer>
            <Button label="Hủy" text @click="$emit('update:visible', false)" />
            <Button label="Lưu" :loading="loading" @click="handleChangePassword" />
        </template>
    </Dialog>
</template>