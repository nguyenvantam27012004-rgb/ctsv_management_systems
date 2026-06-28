<script setup >

import img  from '@/assets/images/logo.png';
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import ForgotPasswordDialog from '@/views/pages/auth/ForgotPasswordDialog.vue';
const showForgot = ref(false);
const router = useRouter();
const forgotDialogRef = ref(null);
const username = ref('');
const password = ref('');
const checked = ref(false);
const errorMessage = ref('');
const openForgotDialog = () => {
    showForgot.value = true;
};
const handleLogin = async () => {
    if (!username.value || !password.value) {
        errorMessage.value = 'Vui lòng nhập đầy đủ tài khoản và mật khẩu';
        return;
    }
    try {
        errorMessage.value = '';   
        const response = await fetch('http://localhost:8080/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                username: username.value,
                password: password.value
            })
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || 'Đăng nhập thất bại');
        }
        if (result.status === 'success') {
            const authData = result.data; 
            
            localStorage.setItem('token', authData.token);
            localStorage.setItem('username', authData.username);
        
            let role = authData.role ? authData.role.toUpperCase().trim() : '';
            if (role.startsWith('ROLE_')) {
                role = role.replace('ROLE_', '');
            }
            
            localStorage.setItem('role', role);
            if (role === 'ADMIN') {
                router.push('/admin');
            } else if (role === 'STUDENT') {
                router.push('/student');
            } else if (role === 'STAFF') {
                router.push('/staff');
            } else {
                router.push('/dashboard');
            }
        }
    } catch (error) {
        errorMessage.value = error.message || 'Không thể kết nối đến máy chủ backend';
    }
};

</script>

<template>

    <div class="bg-surface-100 dark:bg-surface-950 flex flex-wrap items-center justify-center min-h-screen min-w-[100vw] overflow-hidden">
        <div class="flex flex-col items-center justify-center gap-8">
            <div style="border-radius: 56px; padding: 0.3rem; background: linear-gradient(180deg, var(--primary-color) 10%, rgba(33, 150, 243, 0) 30%)">

                <div class="w-full bg-surface-0 dark:bg-surface-900 py-20 px-8 sm:px-20" style="border-radius: 53px">
                    <div class="text-center mb-8">
                        <img :src="img" alt="Image" class="w-20 h-20 mx-auto mb-4">
                        <div class="text-surface-900 dark:text-surface-0 text-3xl font-medium mb-4">Hệ Thống Quản Lý Công Tác Sinh Viên</div>
                    </div>

                    <div>
                        <div v-if="errorMessage" class="mb-4 p-3 bg-red-100 text-red-700 rounded-lg text-sm font-medium text-center">
                            {{ errorMessage }}
                        </div>
                        <label for="username1" class="block text-surface-900 dark:text-surface-0 text-xl font-medium mb-2">User name</label>
                        <InputText id="username1" type="text" placeholder="Username" class="w-full md:w-[30rem] mb-8" v-model="username" />

                        <label for="password1" class="block text-surface-900 dark:text-surface-0 font-medium text-xl mb-2">Password</label>
                        <Password id="password1" v-model="password" placeholder="Password" :toggleMask="true" class="mb-4" fluid :feedback="false"></Password>

                        <div class="flex items-center justify-between mt-2 mb-8 gap-8">
                            <div class="flex items-center">
                                <Checkbox v-model="checked" id="rememberme1" binary class="mr-2"></Checkbox>
                                <label for="rememberme1">Remember me</label>
                            </div>
                            <span class="font-medium no-underline ml-2 text-right cursor-pointer text-primary" @click="showForgot = true">Forgot password?</span>
                        </div>
                        <ForgotPasswordDialog v-model:visible="showForgot" />
                        <Button label="Sign In" class="w-full" @click="handleLogin"></Button>
                    </div>
                </div>

            </div>
        </div>

        <div class="flex flex-wrap justify-center gap-8 bg-surface-100 mt-16 ">
            <div
                v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 slide-in-from-l-8 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="card flex justify-center w-full max-w-none
                 bg-surface-100">
                    <img src="@/assets/images/school.jpg" alt="image" width="1000" />
            </div>
            <div v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 slide-in-from-l-8 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex flex-col border border-surface shadow-lg justify-center items-center max-w-80 rounded-2xl p-8 gap-4 bg-white">
                <div class="rounded-full bg-primary text-primary-contrast w-12 h-12 flex items-center justify-center">
                <i class="pi pi-id-card !text-2xl"></i>
                </div>
                <span class="text-2xl font-bold font-sans">Tra cứu</span>
                <span class="text-muted-color text-center font-sans">Tra cứu điểm rèn luyện, lịch hoạt động và thông báo từ phòng Công tác Sinh viên.</span>
            </div>
            <div v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex flex-col border border-surface shadow-lg justify-center items-center max-w-80 rounded-2xl p-8 gap-4 bg-white">
                <div class="rounded-full bg-primary text-primary-contrast w-12 h-12 flex items-center justify-center">
                <i class="pi pi-file-edit !text-2xl"></i>
                </div>
                <span class="text-2xl font-bold font-sans">Thủ tục</span>
                <span class="text-muted-color text-center font-sans">Nộp và theo dõi trạng thái các đơn từ, thủ tục hành chính trực tuyến.</span>
            </div>
                <div v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 slide-in-from-r-8 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex flex-col border border-surface shadow-lg justify-center items-center max-w-80 rounded-2xl p-8 gap-4 bg-white">
                <div class="rounded-full bg-primary text-primary-contrast w-12 h-12 flex items-center justify-center">
                <i class="pi pi-bell !text-2xl"></i>
        </div>
        <span class="text-2xl font-bold font-sans">Tin tức</span>
        <span class="text-muted-color text-center font-sans">Cập nhật nhanh chóng thông tin học bổng, sự kiện và thông báo quan trọng.</span>
        </div>
        </div>
    </div>
</template>

<style scoped>
.pi-eye {
    transform: scale(1.6);
    margin-right: 1rem;
}

.pi-eye-slash {
    transform: scale(1.6);
    margin-right: 1rem;
}
</style>
