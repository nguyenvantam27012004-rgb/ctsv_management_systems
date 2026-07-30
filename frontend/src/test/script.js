import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';
import { check, sleep } from 'k6';
import { SharedArray } from 'k6/data';
import http from 'k6/http';

// Hàm đọc CSV thuần JS
function parseCSV(filePath) {
    const fileContent = open(filePath);
    const lines = fileContent.trim().split('\n');
    if (lines.length <= 1) return [];

    const headers = lines[0].trim().split(',');
    const data = [];

    for (let i = 1; i < lines.length; i++) {
        const values = lines[i].trim().split(',');
        if (values.length === headers.length) {
            let row = {};
            headers.forEach((header, index) => {
                row[header.trim()] = values[index].trim();
            });
            data.push(row);
        }
    }
    return data;
}

// 1. Đọc file CSV
const users = new SharedArray('users_data', function () {
    return parseCSV('./user_accounts_100.csv');
});

// 2. Cấu hình Load Test cho 500 SV
export const options = {
    vus: users.length > 0 ? users.length : 500,
    iterations: users.length > 0 ? users.length : 500,
    maxDuration: '5m'
};

const BASE_URL = 'http://localhost:8080';

export default function () {
    const user = users[(__VU - 1) % users.length];
    if (!user || !user.username) return;

    const headers = { 'Content-Type': 'application/json' };

    // 00 - Login
    const loginPayload = JSON.stringify({
        username: user.username,
        password: user.password
    });

    const resLogin = http.post(`${BASE_URL}/auth/login`, loginPayload, { headers });
    const loginSuccess = check(resLogin, { '00 - Login status 200': (r) => r.status === 200 });

    if (!loginSuccess) return;

    let token = '';
    try {
        // JMeter path: $.data.token
        token = resLogin.json().data.token;
    } catch (e) {
        return;
    }

    if (!token) return;

    const authHeaders = {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`
    };

    sleep(1);

    // 01 - Xem danh sách bài thi
    const resQuizzes = http.get(`${BASE_URL}/student/quizzes`, { headers: authHeaders });
    check(resQuizzes, { '01 - Xem danh sách status 200': (r) => r.status === 200 });

    sleep(1);

    // 02 - Bắt đầu làm bài (Đã đổi ID bài thi thành 15 theo JMeter)
    const resStart = http.post(`${BASE_URL}/student/quizzes/16/start`, {}, { headers: authHeaders });
    const startSuccess = check(resStart, { '02 - Bắt đầu status 200/201': (r) => r.status === 200 || r.status === 201 });

    let resultId = null;
    if (startSuccess) {
        try {
            // JMeter path: $.id
            resultId = resStart.json().id;
        } catch (e) {
            resultId = null;
        }
    }

    // Kiểm tra an toàn: Nếu không lấy được resultId thì dừng, không gọi tiếp bước 03 & 04
    if (!resultId) return;

    sleep(1);

    // 03 - Lấy danh sách câu hỏi
    const resQuestions = http.get(`${BASE_URL}/student/quizzes/attempts/${resultId}/questions`, { headers: authHeaders });
    check(resQuestions, { '03 - Lấy câu hỏi status 200': (r) => r.status === 200 });

    sleep(1);

    // 04 - Nộp bài thi
    const submitPayload = JSON.stringify({
        resultId: Number(resultId), // Đảm bảo truyền dạng số (Long)
        studentAnswers: {
            1: 'A',
            2: 'B',
            3: 'C',
            4: 'D',
            5: 'A',
            6: 'B',
            7: 'C',
            8: 'D',
            9: 'A',
            10: 'B',
            11: 'C',
            12: 'D',
            13: 'A',
            14: 'B',
            15: 'C'
        }
    });

    const resSubmit = http.post(`${BASE_URL}/student/quizzes/submit`, submitPayload, { headers: authHeaders });
    check(resSubmit, { '04 - Nộp bài status 200': (r) => r.status === 200 });

    sleep(1);
}

export function handleSummary(data) {
    return {
        'summary.html': htmlReport(data)
    };
}
