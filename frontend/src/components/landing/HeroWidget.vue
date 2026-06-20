<template>
    <div id="hero" class="relative pt-16 pb-20 px-6 lg:px-20 bg-gradient-to-br from-blue-50 to-white dark:from-surface-950 dark:to-surface-900 overflow-hidden">
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-12 items-center mx-6 md:mx-20">
            <div>
                <h1 class="text-6xl font-extrabold text-surface-900 dark:text-surface-0 leading-tight mb-6">
                    <span class="text-blue-600 block text-3xl font-semibold mb-2">Chào mừng bạn đến với</span>
                    Trường Đại học Công nghệ Sài Gòn
                </h1>
                <p class="text-xl text-surface-600 dark:text-surface-200 leading-relaxed mb-8">
                    STU là môi trường đào tạo đại học uy tín, nơi kết hợp giữa lý thuyết chuyên sâu và thực hành công nghệ hiện đại. Chúng tôi cam kết mang đến hành trình phát triển toàn diện cho thế hệ sinh viên năng động.
                </p>
                <div class="flex gap-4">
                    <Button label="Tìm hiểu thêm" as="a" href="https://stu.edu.vn/vi/2/gioi-thieu.html" target="_blank" rounded outlined class="px-6 py-3" />
                </div>
            </div>

            <div class="flex justify-center">
                <img 
                    src="@/assets/images/school.jpg" 
                    alt="Trường STU" 
                    class="w-full h-auto rounded-3xl shadow-2xl transition-transform hover:scale-[1.02] duration-500" 
                />
            </div>
        </div>
    </div>
</template>