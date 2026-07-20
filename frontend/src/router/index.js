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
                    component: () => import('@/views/pages/Crud.vue')
                },
                {
                    path: 'faculty',
                    name: 'faculties',
                    component: () => import('@/views/pages/Faculty.vue')
                },
                {
                    path: 'classes',
                    name: 'classes',
                    component: () => import('@/views/pages/Class.vue')
                },
                {
                    path: 'activities',
                    name: 'activities',
                    component: () => import('@/views/uikit/ActivityList.vue')
                },
                {
                    path: 'administrative_Requestt',
                    name: 'administrative_Requestt',
                    component: () => import('@/views/uikit/AdminAdministrativeRequest.vue')
                },
                {
                    path: 'accommodation_list',
                    name: 'admin_accommodation_list',
                    component: () => import('@/views/uikit/AdminAccommodationList.vue')
                },
                {
                    path: 'academicyears',
                    name: 'academicyears',
                    component: () => import('@/views/pages/Academicyear.vue')
                },

                {
                    path: 'topics',
                    name: 'topics',
                    component: () => import('@/views/pages/Quizz_Topics.vue')
                },
                {
                    path: 'questions',
                    name: 'questions',
                    component: () => import('@/views/pages/Quizz_Question.vue')
                },
                {
                    path: 'quizzes',
                    name: 'quizzes',
                    component: () => import('@/views/pages/Quizzes.vue')
                },
                {
                    path: '/admin',
                    name: 'tonghop',
                    component: () => import('@/views/uikit/StudentFilterManage.vue')
                },
                {
                    path: 'input',
                    name: 'input',
                    component: () => import('@/views/uikit/InputDoc.vue')
                },
                {
                    path: 'button',
                    name: 'button',
                    component: () => import('@/views/uikit/ButtonDoc.vue')
                },
                {
                    path: 'table',
                    name: 'table',
                    component: () => import('@/views/uikit/TableDoc.vue')
                },
                {
                    path: 'list',
                    name: 'list',
                    component: () => import('@/views/uikit/ListDoc.vue')
                },
                {
                    path: 'staff',
                    name: 'staff',
                    component: () => import('@/views/pages/Crud_Staff.vue')
                },
                {
                    path: 'notifications',
                    name: 'notifications',
                    component: () => import('@/views/uikit/NotificationList.vue')
                },
                {
                    path: 'tree',
                    name: 'tree',
                    component: () => import('@/views/uikit/TreeDoc.vue')
                },
                {
                    path: 'panel',
                    name: 'panel',
                    component: () => import('@/views/uikit/PanelsDoc.vue')
                },
                {
                    path: 'overlay',
                    name: 'overlay',
                    component: () => import('@/views/uikit/OverlayDoc.vue')
                },
                {
                    path: 'media',
                    name: 'media',
                    component: () => import('@/views/uikit/MediaDoc.vue')
                },
                {
                    path: 'message',
                    name: 'message',
                    component: () => import('@/views/uikit/MessagesDoc.vue')
                },
                {
                    path: 'file',
                    name: 'file',
                    component: () => import('@/views/uikit/FileDoc.vue')
                },
                {
                    path: 'menu',
                    name: 'menu',
                    component: () => import('@/views/uikit/MenuDoc.vue')
                },
                {
                    path: 'charts',
                    name: 'charts',
                    component: () => import('@/views/uikit/ChartDoc.vue')
                },
                {
                    path: 'misc',
                    name: 'misc',
                    component: () => import('@/views/uikit/MiscDoc.vue')
                },
                {
                    path: 'timeline',
                    name: 'timeline',
                    component: () => import('@/views/uikit/TimelineDoc.vue')
                },
                {
                    path: 'empty',
                    name: 'empty',
                    component: () => import('@/views/pages/Empty.vue')
                }
            ]
        },
        {
            path: '/pages/notfound',
            name: 'notfound',
            component: () => import('@/views/pages/NotFound.vue')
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
