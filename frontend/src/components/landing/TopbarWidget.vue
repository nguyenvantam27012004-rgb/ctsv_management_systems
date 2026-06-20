<template>
    <a class="flex items-center cursor-pointer gap-4" @click="smoothScroll('hero')">
        <img src="@/assets/images/logo.png" alt="Logo STU" class="h-16 w-auto" />
        <span class="text-white font-extrabold text-3xl tracking-tight uppercase">Phòng Công tác Sinh viên</span>
    </a>
    
    <div class="flex items-center grow justify-end gap-8">
        <ul class="list-none p-0 m-0 flex items-center gap-6">
            <li><a @click="smoothScroll('hero')" class="cursor-pointer text-xl font-medium text-white hover:text-blue-200 transition-colors">Trang chủ</a></li>
            <li><a @click="smoothScroll('features')" class="cursor-pointer text-xl font-medium text-white hover:text-blue-200 transition-colors">Dịch vụ</a></li>
            <!-- Thêm mới -->
            <li><a @click="smoothScroll('highlights')" class="cursor-pointer text-xl font-medium text-white hover:text-blue-200 transition-colors">Quy trình</a></li>
            <li><a @click="smoothScroll('news')" class="cursor-pointer text-xl font-medium text-white hover:text-blue-200 transition-colors">Thông báo</a></li>
        </ul>
        <Button label="Đăng nhập" as="router-link" to="/login" rounded class="px-6 py-2 bg-white text-blue-900 font-bold"></Button>
    </div>
</template>

<script setup>
function smoothScroll(id) {
    const element = document.getElementById(id);
    element?.scrollIntoView({ behavior: 'smooth' });
}
</script>