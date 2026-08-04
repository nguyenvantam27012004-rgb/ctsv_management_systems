<script setup>
import { ref, onMounted, onUnmounted } from 'vue';

// Import 3 hình ảnh của bạn
import img1 from '@/assets/images/landing1.jpg';
import img2 from '@/assets/images/landing2.jpg'; 
import img3 from '@/assets/images/landing3.webp'; 

const images = [img1, img2, img3];
const activeIndex = ref(0);
let timer = null;

// Tự động chuyển slide sau mỗi 3.5 giây
const startTimer = () => {
    stopTimer();
    timer = setInterval(() => {
        activeIndex.value = (activeIndex.value + 1) % images.length;
    }, 3500);
};

const stopTimer = () => {
    if (timer) clearInterval(timer);
};

// Chuyển ảnh ngay lập tức khi rê chuột (hover) vào dấu chấm
const onHoverDot = (index) => {
    activeIndex.value = index;
    startTimer();
};

onMounted(() => {
    startTimer();
});

onUnmounted(() => {
    stopTimer();
});
</script>

<template>
    <div v-animateonscroll="{ enterClass: 'animate-scalein animate-duration-1000' }"class="py-10 px-6 lg:px-20 mx-auto max-w-6xl">
        <div class="py-10 px-6 lg:px-20 mx-auto max-w-6xl">
            <div class="relative overflow-hidden rounded-3xl shadow-2xl border-4 border-white/80 bg-black/20 group">
                
                <!-- Khung slide hiển thị ảnh -->
                <div 
                    class="flex transition-transform duration-700 ease-in-out"
                    :style="{ transform: `translateX(-${activeIndex * 100}%)` }"
                >
                    <div 
                        v-for="(img, index) in images" 
                        :key="index"
                        class="w-full flex-shrink-0 h-[400px] md:h-[500px]"
                    >
                        <img 
                            :src="img" 
                            alt="STU Gallery"
                            class="w-full h-full object-cover"
                        />
                    </div>
                </div>

                <!-- 3 DẤU CHẤM TRẮNG PHÂN TRANG (Hover để chuyển ảnh) -->
                <div class="absolute bottom-6 left-1/2 -translate-x-1/2 flex items-center gap-3 bg-black/40 px-4 py-2 rounded-full backdrop-blur-md z-10">
                    <button
                        v-for="(img, index) in images"
                        :key="index"
                        @mouseenter="onHoverDot(index)"
                        @click="onHoverDot(index)"
                        :class="[
                            'rounded-full transition-all duration-300 cursor-pointer',
                            activeIndex === index 
                                ? 'bg-white w-8 h-3 shadow-lg' 
                                : 'bg-white/50 hover:bg-white/80 w-3 h-3'
                        ]"
                        :aria-label="`Slide ${index + 1}`"
                    ></button>
                </div>

            </div>
        </div>
    </div>
</template>