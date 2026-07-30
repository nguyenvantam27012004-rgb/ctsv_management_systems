import AppLayout from '@/layout/AppLayout.vue';
import SV_Layout from '@/layout/Student/S_Layout.vue';
import { createRouter, createWebHistory } from 'vue-router';
const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            name: 'landing',
            component: () => import('@/views/pages/Landing.vue')
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('@/views/pages/auth/Login.vue')
        },
        {
            path: '/student',
            component: SV_Layout,
            meta: { requiresAuth: true },
            children: [
                {
                    path: '/student',
                    alias: 'dashboard',
                    name: 'dashboard_SV',
                    component: () => import('@/views/student/New_SV.vue')
                },
                {
                    path: 'profile',
                    name: 'profile_SV',
                    component: () => import('@/views/student/Profile_SV.vue')
                },
                {
                    path: 'affairs_Points',
                    name: 'affairs_Points',
                    component: () => import('@/views/student/Affairs_Points.vue')
                },
                {
                    path: 'register_Activity',
                    name: 'register_Activity',
                    component: () => import('@/views/student/Register_Activity.vue')
                },
                {
                    path: 'administrative_Request',
                    name: 'administrative_Request',
                    component: () => import('@/views/student/StudentAdministrativeRequest.vue')
                },
                {
                    path: 'accommodation',
                    name: 'student_accommodation',
                    component: () => import('@/views/student/StudentAccommodation.vue')
                },
                {
                    path: 'quiz',
                    name: 'student_quiz',
                    component: () => import('@/views/student/StudentQuizList.vue')
                },
                {
                    path: '/student/quiz_Detail',
                    name: 'ExamRoom',
                    component: () => import('@/views/student/StudentQuizDetail.vue')
                },
                {
                    path: 'quizzes/result',
                    name: 'StudentQuizResult',
                    component: () => import('@/views/student/StudentQuizResult.vue')
                },
                {
                    path: 'quizzes/quiz_History',
                    name: 'StudentQuizHistory',
                    component: () => import('@/views/student/StudentQuizHistory.vue')
                }

            ]
        },
        {
            path: '/admin',
            component: AppLayout,
            meta: { requiresAuth: true },
            children: [
                {
                    path: 'news',
                    name: 'admin-dashboard',
                    component: () => import('@/views/Dashboard.vue')
                },
                {
                    path: 'crud',
                    name: 'crud',
                    component: () => import('@/views/admin/Crud.vue')
                },
                {
                    path: 'faculty',
                    name: 'faculties',
                    component: () => import('@/views/admin/Faculty.vue')
                },
                {
                    path: 'classes',
                    name: 'classes',
                    component: () => import('@/views/admin/Class.vue')
                },
                {
                    path: 'activities',
                    name: 'activities',
                    component: () => import('@/views/admin/ActivityList.vue')
                },
                {
                    path: 'administrative_Requestt',
                    name: 'administrative_Requestt',
                    component: () => import('@/views/admin/AdminAdministrativeRequest.vue')
                },
                {
                    path: 'accommodation_list',
                    name: 'admin_accommodation_list',
                    component: () => import('@/views/admin/AdminAccommodationList.vue')
                },
                {
                    path: 'academicyears',
                    name: 'academicyears',
                    component: () => import('@/views/admin/Academicyear.vue')
                },

                {
                    path: 'topics',
                    name: 'topics',
                    component: () => import('@/views/admin/Quizz_Topics.vue')
                },
                {
                    path: 'questions',
                    name: 'questions',
                    component: () => import('@/views/admin/Quizz_Question.vue')
                },
                {
                    path: 'quizzes',
                    name: 'quizzes',
                    component: () => import('@/views/admin/Quizzes.vue')
                },
                {
                    path: '/admin',
                    name: 'tonghop',
                    component: () => import('@/views/admin/StudentFilterManage.vue')
                },
                {
                    path: 'staff',
                    name: 'staff',
                    component: () => import('@/views/admin/Crud_Staff.vue')
                },
                {
                    path: 'notifications',
                    name: 'notifications',
                    component: () => import('@/views/admin/NotificationList.vue')
                },

            ]
        },
        {
            path: '/pages/notfound',
            name: 'notfound',
            component: () => import('@/views/admin/NotFound.vue')
        },

        // {
        //     path: '/auth/login',
        //     name: 'login',
        //     component: () => import('@/views/pages/auth/Login.vue')
        // },
        {
            path: '/auth/access',
            name: 'accessDenied',
            component: () => import('@/views/pages/auth/Access.vue')
        },
        {
            path: '/auth/error',
            name: 'error',
            component: () => import('@/views/pages/auth/Error.vue')
        }
    ]
});

router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');
    if (to.meta.requiresAuth && !token) {
        return next({ name: 'login' });
    }
    if (token) {
        if (to.path.startsWith('/admin') && role !== 'ADMIN') {
            return next({ name: 'accessDenied' });
        }

        if (to.path.startsWith('/student') && role !== 'STUDENT') {
            return next({ name: 'accessDenied' });
        }

        if (to.path.startsWith('/staff') && role !== 'STAFF') {
            return next({ name: 'accessDenied' });
        }
    }

    next();
});

export default router;
