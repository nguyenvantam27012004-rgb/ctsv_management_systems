<script setup>
import { ref } from 'vue';
import schoolBg from '@/assets/images/school.jpg';
import FeaturesWidget from '@/components/landing/FeaturesWidget.vue';
import FooterWidget from '@/components/landing/FooterWidget.vue';
import HeroWidget from '@/components/landing/HeroWidget.vue';
import HighlightsWidget from '@/components/landing/HighlightsWidget.vue';
import NewsWidget from '@/components/landing/NewsWidget.vue';
import TopbarWidget from '@/components/landing/TopbarWidget.vue';
import ImageGalleryWidget from '@/components/landing/ImageGalleryWidget.vue';

const snowflakes = ref(
    Array.from({ length: 45 }).map(() => ({
        left: Math.random() * 100 + '%',
        animationDuration: Math.random() * 6 + 5 + 's',
        animationDelay: Math.random() * 5 + 's',
        fontSize: Math.random() * 12 + 10 + 'px',
        opacity: Math.random() * 0.8 + 0.2
    }))
);
</script>

<template>
    <div 
        class="relative min-h-screen bg-cover bg-center bg-fixed"
        :style="{ backgroundImage: `url(${schoolBg})` }"
    >
        <!-- Layer phủ tối mờ để giữ nền nhưng rõ chữ -->
        <div class="fixed inset-0 bg-slate-950/50 pointer-events-none z-0"></div>

        <!-- Tuyết rơi -->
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

        <!-- Topbar đặt trực tiếp ở ngoài cùng để đảm bảo tràn full 100% màn hình -->
        <TopbarWidget />

        <!-- Phần Nội dung chính: Đã thêm pt-24 để không bị Topbar che mất -->
        <main id="home" class="relative z-10 landing-wrapper pt-36 md:pt-28">
            <HeroWidget />
            <ImageGalleryWidget />
            <FeaturesWidget />
            <HighlightsWidget />
            <NewsWidget />
            <FooterWidget />
        </main>
    </div>
</template>

<style scoped>
.snow-container {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
    z-index: 1;
    overflow: hidden;
}

.snowflake {
    position: absolute;
    top: -10px;
    color: #ffffff;
    user-select: none;
    pointer-events: none;
    animation: fall linear infinite;
    text-shadow: 0 0 5px rgba(255, 255, 255, 0.8);
}

@keyframes fall {
    0% { transform: translateY(0) rotate(0deg); opacity: 1; }
    100% { transform: translateY(105vh) rotate(360deg); opacity: 0.2; }
}
</style>