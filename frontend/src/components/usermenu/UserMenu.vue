<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
const router = useRouter();
const showChangePassword = ref(false);
const logout = () => {
    localStorage.clear();
    router.push('/login');
};
const emit = defineEmits(['open-password-dialog']);
</script>

<template>
    <div class="p-2">
        <div class="flex flex-col gap-1">
            <Button label="Đổi mật khẩu" icon="pi pi-key" text @click="emit('open-password-dialog')" />
            <Button label="Đăng xuất" icon="pi pi-sign-out" text severity="danger" @click="logout" />
        </div>
    </div>
</template>