<template>
    <header class="fixed top-0 left-0 right-0 z-50 w-full bg-slate-900/90 backdrop-blur-md border-b border-white/20 shadow-2xl transition-all duration-300">
        <div class="w-full px-8 lg:px-16 py-5 flex items-center justify-between">
            
            <!-- Logo & Tên Trường -->
            <a class="flex items-center cursor-pointer gap-5 shrink-0" @click="scrollToSection('hero')">
                <img src="@/assets/images/logo.png" alt="Logo STU" class="h-16 md:h-20 w-auto drop-shadow-lg" />
                <span class="text-white font-black text-3xl lg:text-4xl tracking-tight uppercase drop-shadow-lg">
                    Phòng Công tác Sinh viên
                </span>
            </a>
            
            <!-- Menu Navigation & Nút Đăng nhập -->
            <div class="flex items-center gap-10">
                <ul class="list-none p-0 m-0 hidden xl:flex items-center gap-8">
                    <li>
                        <a @click="scrollToSection('hero')" class="cursor-pointer text-xl lg:text-2xl font-bold text-white hover:text-sky-300 transition-colors">
                            Trang chủ
                        </a>
                    </li>
                    <li>
                        <a @click="scrollToSection('features')" class="cursor-pointer text-xl lg:text-2xl font-bold text-white hover:text-sky-300 transition-colors">
                            Dịch vụ
                        </a>
                    </li>
                    <li>
                        <a @click="scrollToSection('highlights')" class="cursor-pointer text-xl lg:text-2xl font-bold text-white hover:text-sky-300 transition-colors">
                            Quy trình
                        </a>
                    </li>
                    <li>
                        <a @click="scrollToSection('news')" class="cursor-pointer text-xl lg:text-2xl font-bold text-white hover:text-sky-300 transition-colors">
                            Thông báo
                        </a>
                    </li>
                </ul>

                <Button 
                    label="Đăng nhập" 
                    as="router-link" 
                    to="/login" 
                    rounded 
                    class="px-8 py-3.5 bg-gradient-to-r from-pink-500 to-rose-600 border-none text-white font-extrabold text-xl shadow-lg hover:shadow-pink-500/50 hover:scale-105 transition-all duration-300 shrink-0"
                />
            </div>

        </div>
    </header>
</template>

<script setup>
function scrollToSection(id) {
    const element = document.getElementById(id);
    if (element) {
        const topbarOffset = 130; 
        const elementPosition = element.getBoundingClientRect().top + window.pageYOffset;
        const offsetPosition = elementPosition - topbarOffset;

        window.scrollTo({
            top: offsetPosition,
            behavior: 'smooth'
        });
    }
}
</script>