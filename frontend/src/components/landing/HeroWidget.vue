<template>
    <div id="features" v-animateonscroll="{ enterClass: 'animate-fadein animate-duration-1000' }"class="py-16 w-full px-4 lg:px-10">
        <div id="hero" class="relative py-12 w-full px-4 lg:px-10">
            <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 items-stretch w-full">
                <!-- Khung chữ Kính mờ full width -->
                <div class="p-8 md:p-12 rounded-3xl bg-slate-900/80 backdrop-blur-xl border border-white/20 shadow-2xl text-white flex flex-col justify-center h-full">
                    <span class="text-sky-400 block text-xl md:text-2xl font-bold mb-3 tracking-wide drop-shadow-sm">
                        Chào mừng bạn đến với
                    </span>
                    
                    <h1 
                        class="text-3xl md:text-5xl font-black leading-tight mb-6 drop-shadow-md"
                        style="color: #ffffff !important;"
                    >
                        Trường Đại học Công nghệ Sài Gòn
                    </h1>

                    <p class="text-base md:text-lg text-slate-200 leading-relaxed mb-8">
                        STU là môi trường đào tạo đại học uy tín, nơi kết hợp giữa lý thuyết chuyên sâu và thực hành công nghệ hiện đại. Chúng tôi cam kết mang đến hành trình phát triển toàn diện cho thế hệ sinh viên năng động.
                    </p>

                    <div>
                        <a 
                            href="https://stu.edu.vn/vi/2/gioi-thieu.html" 
                            target="_blank" 
                            class="inline-block px-8 py-3.5 bg-blue-600 hover:bg-blue-500 text-white font-bold rounded-xl shadow-lg hover:shadow-blue-500/30 transition-all duration-300"
                        >
                            Tìm hiểu thêm
                        </a>
                    </div>
                </div>

                <!-- Khung ảnh tràn đều cột phải -->
                <div class="w-full h-full min-h-[380px]">
                    <img 
                        src="@/assets/images/school.jpg" 
                        alt="Trường STU" 
                        class="w-full h-full object-cover rounded-3xl shadow-2xl border border-white/20" 
                    />
                </div>
            </div>
        </div>
    </div>
</template>