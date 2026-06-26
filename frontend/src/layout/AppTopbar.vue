<script setup>
import { ref } from 'vue';
import { useLayout } from '@/layout/composables/layout';
import Avatar from 'primevue/avatar';
import OverlayPanel from 'primevue/overlaypanel';
import UserMenu from '@/components/usermenu/UserMenu.vue';
const { toggleMenu, toggleDarkMode, isDarkTheme } = useLayout();
const showPasswordDialog = ref(false);
const op = ref();
const handleOpenPassword = () => {
    op.value.hide(); 
    showPasswordDialog.value = true; 
};
const toggleProfileMenu = (event) => {
    op.value.toggle(event);
};

</script>

<template>
    <div class="layout-topbar">
        <div class="layout-topbar-logo-container">
            <button class="layout-menu-button layout-topbar-action" @click="toggleMenu">
                <i class="pi pi-bars"></i>
            </button>
            <router-link to="/" class="layout-topbar-logo">
                <span class="font-bold">Admin Portal</span>
            </router-link>
        </div>
        <div class="layout-topbar-actions">
            <div class="layout-config-menu">
                <button type="button" class="layout-topbar-action" @click="toggleDarkMode">
                    <i :class="['pi', { 'pi-moon': isDarkTheme, 'pi-sun': !isDarkTheme }]"></i>
                </button>
            </div>

            <button
                class="layout-topbar-menu-button layout-topbar-action"
                v-styleclass="{ selector: '@next', enterFromClass: 'hidden', enterActiveClass: 'p-anchored-overlay-enter-active', leaveToClass: 'hidden', leaveActiveClass: 'p-anchored-overlay-leave-active', hideOnOutsideClick: true }"
            >
                <i class="pi pi-ellipsis-v"></i>
            </button>

            <div class="layout-topbar-menu hidden lg:block">
                <div class="layout-topbar-menu-content flex align-items-center gap-2">
                    <Avatar 
                        icon="pi pi-user" 
                        class="cursor-pointer" 
                        style="background-color: #2196F3; color: #ffffff" 
                        shape="circle" 
                        @click="toggleProfileMenu" 
                    />
                    <OverlayPanel ref="op">
                        <UserMenu @open-password-dialog="handleOpenPassword" />
                    </OverlayPanel>
                    <ChangePasswordDialog v-model:visible="showPasswordDialog" />
                </div>
            </div>
        </div>
    </div>
</template>
