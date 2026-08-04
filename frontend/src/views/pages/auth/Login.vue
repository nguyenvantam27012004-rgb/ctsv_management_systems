<script setup >

import img  from '@/assets/images/logo.png';
import schoolBg from '@/assets/images/ảnh_trường.jpg';
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import ForgotPasswordDialog from '@/views/pages/auth/ForgotPasswordDialog.vue';
const snowflakes = ref(
    Array.from({ length: 40 }).map(() => ({
        left: Math.random() * 100 + '%',
        animationDuration: Math.random() * 5 + 5 + 's', // Tốc độ rơi 5s - 10s
        animationDelay: Math.random() * 5 + 's',
        fontSize: Math.random() * 10 + 10 + 'px', // Kích thước hạt 10px - 20px
        opacity: Math.random() * 0.7 + 0.3
    }))
);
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
    <!-- THẺ CHÍNH: Đặt relative & hiển thị ảnh nền nét căng gốc -->
    <div class="relative min-h-screen min-w-[100vw] overflow-hidden flex flex-col items-center justify-center py-12">
        
        <!-- 1. HÌNH NỀN RÕ NÉT VÀ NGUYÊN BẢN (Không dùng overlay mờ) -->
        <div class="absolute inset-0 z-0">
            <img :src="schoolBg" class="w-full h-full object-cover" />
            <!-- Lớp dải gradient nhẹ ở chân trang nếu muốn đọc chữ rõ hơn (Tùy chọn) -->
            <div class="absolute inset-0 bg-gradient-to-b from-black/20 via-transparent to-black/30"></div>
        </div>

        <!-- 2. HIỆU ỨNG TUYẾT RƠI -->
        <div class="snow-container">
            <div 
                v-for="(flake, index) in snowflakes" 
                :key="index" 
                class="snowflake"
                :style="{
                    left: flake.left,
                    animationDuration: flake.animationDuration,
                    animationDelay: flake.animationDelay,
                    fontSize: flake.fontSize,
                    opacity: flake.opacity
                }"
            >
                ❄
            </div>
        </div>

        <!-- 3. NỘI DUNG CHÍNH (FORM ĐĂNG NHẬP) -->
        <div class="relative z-10 flex flex-col items-center justify-center gap-8">
            <div style="border-radius: 56px; padding: 0.3rem; background: linear-gradient(180deg, var(--primary-color) 10%, rgba(33, 150, 243, 0) 30%)">

                <div class="w-full bg-surface-0/95 dark:bg-surface-900/95 py-20 px-8 sm:px-20 backdrop-blur-md" style="border-radius: 53px">
                    <div class="text-center mb-8">
                        <img :src="img" alt="Image" class="w-20 h-20 mx-auto mb-4">
                        <div class="text-surface-900 dark:text-surface-0 text-3xl font-medium mb-4">Hệ Thống Quản Lý Công Tác Sinh Viên</div>
                    </div>

                    <div>
                        <div v-if="errorMessage" class="mb-4 p-3 bg-red-100 text-red-700 rounded-lg text-sm font-medium text-center">
                            {{ errorMessage }}
                        </div>
                        <label for="username1" class="block text-surface-900 dark:text-surface-0 text-xl font-medium mb-2">Username</label>
                        <InputText id="username1" type="text" placeholder="Username" class="w-full md:w-[30rem] mb-8" v-model="username" />

                        <label for="password1" class="block text-surface-900 dark:text-surface-0 font-medium text-xl mb-2">Password</label>
                        <Password id="password1" v-model="password" placeholder="Password" :toggleMask="true" class="mb-4" fluid :feedback="false"></Password>

                        <div class="flex items-center justify-between mt-2 mb-8 gap-8">
                            <span class="font-medium no-underline ml-2 text-right cursor-pointer text-primary" @click="showForgot = true">Quên mật khẩu?</span>
                        </div>
                        <ForgotPasswordDialog v-model:visible="showForgot" />
                        <Button label="Đăng nhập" class="w-full" @click="handleLogin"></Button>
                    </div>
                </div>

            </div>
        </div>

        <!-- NỘI DUNG BÊN DƯỚI GIỮ NGUYÊN HOÀN TOÀN -->
        <div class="relative z-10 flex flex-wrap justify-center gap-8 mt-16">
            <div
                v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 slide-in-from-l-8 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex justify-center w-full max-w-none bg-transparent rounded-2xl p-2">
                    <img src="@/assets/images/school.jpg" alt="image" width="1000" class="rounded-xl border-4 border-white shadow-2xl" />
            </div>
            <div v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 slide-in-from-l-8 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex flex-col border border-surface shadow-lg justify-center items-center max-w-80 rounded-2xl p-8 gap-4 bg-white/95">
                <div class="rounded-full bg-primary text-primary-contrast w-12 h-12 flex items-center justify-center">
                <i class="pi pi-id-card !text-2xl"></i>
                </div>
                <span class="text-2xl font-bold font-sans">Tra cứu</span>
                <span class="text-muted-color text-center font-sans">Tra cứu điểm rèn luyện, lịch hoạt động và thông báo từ phòng Công tác Sinh viên.</span>
            </div>
            <div v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex flex-col border border-surface shadow-lg justify-center items-center max-w-80 rounded-2xl p-8 gap-4 bg-white/95">
                <div class="rounded-full bg-primary text-primary-contrast w-12 h-12 flex items-center justify-center">
                <i class="pi pi-file-edit !text-2xl"></i>
                </div>
                <span class="text-2xl font-bold font-sans">Thủ tục</span>
                <span class="text-muted-color text-center font-sans">Nộp và theo dõi trạng thái các đơn từ, thủ tục hành chính trực tuyến.</span>
            </div>
            <div v-animateonscroll="{ enterClass: 'animate-enter fade-in-10 slide-in-from-r-8 animate-duration-1000', leaveClass: 'animate-leave fade-out-0' }"
                class="flex flex-col border border-surface shadow-lg justify-center items-center max-w-80 rounded-2xl p-8 gap-4 bg-white/95">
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
.snow-container {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none; /* Không cản trở click chuột vào form hay nút bấm */
    z-index: 1;
    overflow: hidden;
}

.snowflake {
    position: absolute;
    top: -10px;
    color: #ffffff;
    font-size: 1rem;
    user-select: none;
    pointer-events: none;
    animation: fall linear infinite;
    text-shadow: 0 0 5px rgba(255, 255, 255, 0.8);
}

@keyframes fall {
    0% {
        transform: translateY(0) rotate(0deg);
        opacity: 1;
    }
    100% {
        transform: translateY(105vh) rotate(360deg);
        opacity: 0.2;
    }
}
</style>
