<template>
    <div 
        v-animateonscroll="{ enterClass: 'animate-fadein animate-duration-1000' }"
        class="relative py-16 px-6 lg:px-20 mt-12 text-white overflow-hidden"
    >
        <div class="absolute inset-0 z-0">
            <img src="@/assets/images/footer.png" class="w-full h-full object-cover" />
            <div class="absolute inset-0 bg-blue-950/85"></div> 
        </div>
        
        <div class="relative z-10 grid grid-cols-12 gap-8">
            <div class="col-span-12 md:col-span-4 flex flex-col items-center md:items-start">
                <img src="@/assets/images/logo.png" alt="Logo STU" class="h-24 mb-4 bg-white p-2 rounded-lg" />
                <p class="text-surface-200 text-center md:text-left text-lg">Hệ thống Quản lý Công tác Sinh viên</p>
            </div>
            
            <div class="col-span-12 md:col-span-8 flex flex-col items-center md:items-start">
                <h4 class="font-bold text-3xl mb-4">Liên hệ</h4>
                <p class="text-2xl mb-2 font-semibold">Trường Đại học Công nghệ Sài Gòn (STU)</p>
                <p class="text-xl mb-2"><i class="pi pi-map-marker mr-3 text-blue-300"></i> 180 Cao Lỗ, Q.8, TP.HCM</p>
                <p class="text-xl mb-2"><i class="pi pi-envelope mr-3 text-blue-300"></i> Email: contact@stu.edu.vn</p> 
                <p class="text-xl"><i class="pi pi-phone mr-3 text-blue-300"></i> Hotline: (028) 3850 6595</p>
            </div>
        </div>

        <div class="relative z-10 mt-12 pt-6 border-t border-white/20 text-center text-surface-300 text-sm">
            © 2026 Trường Đại học Công nghệ Sài Gòn - STU. All rights reserved.
        </div>
    </div>
</template>