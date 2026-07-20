 <Dialog v-model:visible="quizDialog" :header="isEdit ? 'Sửa bài thi' : 'Thêm bài thi'" :modal="true" :style="{ width: '650px' }" class="custom-dialog">
            <div v-if="currentStep === 1" class="form-container p-fluid bg-gray-50 p-4 border-round">
                <h5 class="mt-0 mb-3 text-blue-600 border-bottom-1 pb-2 border-blue-200">1. Thông tin chung</h5>
                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-2 text-gray-700">Tên bài thi <span class="text-red-500">*</span></label>
                    <input type="text" class="custom-input p-inputtext w-full" v-model="quizData.title" placeholder="Nhập tên bài thi..." />
                </div>
                <div class="grid">
                    <div class="field col-6 mb-3">
                        <label class="font-bold block text-sm mb-2 text-gray-700">Thời lượng (phút) <span class="text-red-500">*</span></label>
                        <InputNumber v-model="quizData.duration" class="custom-input w-full" placeholder="Ví dụ: 45" />
                    </div>
                    <div class="field col-6 mb-3">
                        <label class="font-bold block text-sm mb-2 text-gray-700">Số lần thi tối đa</label>
                        <InputNumber v-model="quizData.maxAttempts" class="custom-input w-full" />
                    </div>
                    <div class="field col-6 mb-3">
                        <label class="font-bold block text-sm mb-2 text-gray-700">Năm học</label>
                        <InputNumber v-model="quizData.schoolYear" :useGrouping="false" class="custom-input w-full" />
                    </div>
                </div>
                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-2 text-gray-700">Danh sách Lớp</label>
                    <div class="border-1 border-gray-300 p-2 bg-white" style="max-height: 100px; overflow-y: auto;">
                        <div v-for="cls in mockClasses" :key="cls.id" class="flex align-items-center mb-1">
                            <input type="checkbox" :value="cls.id" v-model="quizData.classIds">
                            <label class="ml-2 text-sm">{{ cls.code }} - {{ cls.name }}</label>
                        </div>
                    </div>
                </div>
            </div>

            <div v-if="currentStep === 2" class="form-container p-fluid bg-gray-50 p-4 border-round">
                <h5 class="mt-0 mb-3 text-blue-600 border-bottom-1 pb-2 border-blue-200">2. Chọn câu hỏi từ Ngân hàng</h5>
                <div class="field mb-3">
                    <label class="font-bold block text-sm mb-2 text-gray-700">Danh sách câu hỏi</label>
                    <div class="border-1 border-gray-300 p-2 bg-white" style="max-height: 200px; overflow-y: auto;">
                        <div v-for="question in filteredQuestions" :key="question.id" class="flex align-items-start mb-2">
                            <input type="checkbox" :value="question.id" v-model="quizData.questionIds" class="mt-1">
                            <label class="ml-2 text-sm">{{ question.content }}</label>
                        </div>
                    </div>
                </div>
            </div>
