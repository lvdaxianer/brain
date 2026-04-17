import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flush } from '@vue/test-utils'
import { ref } from 'vue'

/**
 * NoteEditor 组件测试类
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
describe('NoteEditor', () => {
    // ==================== 常量 ====================
    const MAX_CONTENT_LENGTH = 5000

    // ==================== 测试数据 ====================
    const mockNote = {
        id: '1',
        content: 'Existing note content',
        date: '2026-04-17',
        userId: 'user-1',
        createdAt: '2026-04-17T10:00:00',
        updatedAt: '2026-04-17T10:00:00',
        labels: ['work']
    }

    // ==================== 渲染测试 ====================
    describe('渲染测试', () => {
        it('should_render_edit_form', () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 编辑表单正确渲染
            const form = wrapper.find('[data-testid="note-editor-form"]')
            expect(form.exists()).toBe(true)
        })

        it('should_render_with_existing_note_data', () => {
            // given: 带有便签数据的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: mockNote
                }
            })

            // then: 表单预填充现有数据
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            expect((contentInput.element as HTMLTextAreaElement).value).toBe('Existing note content')
        })

        it('should_render_empty_form_when_no_note', () => {
            // given: 不带便签数据的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 表单为空
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            expect((contentInput.element as HTMLTextAreaElement).value).toBe('')
        })
    })

    // ==================== 内容输入测试 ====================
    describe('内容输入测试', () => {
        it('should_allow_content_input', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 输入内容
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('New note content')

            // then: 内容已更新
            expect(wrapper.vm.content).toBe('New note content')
        })

        it('should_update_content_reactively', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 逐步输入内容
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('First line')
            await contentInput.setValue('Second line')

            // then: 内容实时更新
            expect(wrapper.vm.content).toBe('Second line')
        })
    })

    // ==================== 日期选择器测试 ====================
    describe('日期选择器测试', () => {
        it('should_render_date_picker', () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 日期选择器存在
            const datePicker = wrapper.find('input[data-testid="note-date-picker"]')
            expect(datePicker.exists()).toBe(true)
        })

        it('should_set_date_correctly', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 选择日期
            const datePicker = wrapper.find('input[data-testid="note-date-picker"]')
            await datePicker.setValue('2026-04-20')

            // then: 日期已设置
            expect(wrapper.vm.selectedDate).toBe('2026-04-20')
        })

        it('should_initialize_with_existing_date', () => {
            // given: 带日期的便签
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: mockNote
                }
            })

            // then: 日期选择器预填充日期
            const datePicker = wrapper.find('input[data-testid="note-date-picker"]')
            expect((datePicker.element as HTMLInputElement).value).toBe('2026-04-17')
        })

        it('should_allow_clearing_date', async () => {
            // given: 带日期的便签
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: mockNote
                }
            })

            // when: 清除日期
            const datePicker = wrapper.find('input[data-testid="note-date-picker"]')
            await datePicker.setValue('')

            // then: 日期已清除
            expect(wrapper.vm.selectedDate).toBeNull()
        })
    })

    // ==================== 标签测试 ====================
    describe('标签测试', () => {
        it('should_render_label_input', () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 标签输入框存在
            const labelInput = wrapper.find('input[data-testid="note-labels-input"]')
            expect(labelInput.exists()).toBe(true)
        })

        it('should_add_labels', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 添加标签
            const labelInput = wrapper.find('input[data-testid="note-labels-input"]')
            await labelInput.setValue('work')
            await labelInput.trigger('keydown.enter')

            // then: 标签已添加
            expect(wrapper.vm.labels).toContain('work')
        })

        it('should_remove_labels', async () => {
            // given: 带标签的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: mockNote
                }
            })

            // when: 移除标签
            const removeLabelBtn = wrapper.find('[data-testid="remove-label-btn"]')
            await removeLabelBtn.trigger('click')

            // then: 标签已移除
            expect(wrapper.vm.labels).not.toContain('work')
        })
    })

    // ==================== 保存按钮测试 ====================
    describe('保存按钮测试', () => {
        it('should_render_save_button', () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 保存按钮存在
            const saveButton = wrapper.find('button[data-testid="save-btn"]')
            expect(saveButton.exists()).toBe(true)
        })

        it('should_emit_save_event_with_note_data', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 输入内容并点击保存
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('New note content')

            const saveButton = wrapper.find('button[data-testid="save-btn"]')
            await saveButton.trigger('click')

            // then: 触发 save 事件
            expect(wrapper.emitted('save')).toBeTruthy()
            const saveEvent = wrapper.emitted('save')[0][0]
            expect(saveEvent.content).toBe('New note content')
        })

        it('should_be_disabled_when_content_empty', async () => {
            // given: 空内容的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 保存按钮禁用
            const saveButton = wrapper.find('button[data-testid="save-btn"]')
            expect(saveButton.attributes('disabled')).toBeDefined()
        })

        it('should_be_enabled_when_content_filled', async () => {
            // given: 有内容的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 输入内容
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('Valid content')

            // then: 保存按钮启用
            const saveButton = wrapper.find('button[data-testid="save-btn"]')
            expect(saveButton.attributes('disabled')).toBeUndefined()
        })
    })

    // ==================== 取消按钮测试 ====================
    describe('取消按钮测试', () => {
        it('should_render_cancel_button', () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // then: 取消按钮存在
            const cancelButton = wrapper.find('button[data-testid="cancel-btn"]')
            expect(cancelButton.exists()).toBe(true)
        })

        it('should_emit_cancel_event_when_clicked', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 点击取消
            const cancelButton = wrapper.find('button[data-testid="cancel-btn"]')
            await cancelButton.trigger('click')

            // then: 触发 cancel 事件
            expect(wrapper.emitted('cancel')).toBeTruthy()
        })

        it('should_not_emit_save_event_when_cancelled', async () => {
            // given: 有内容的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 输入内容并取消
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('Some content')

            const cancelButton = wrapper.find('button[data-testid="cancel-btn"]')
            await cancelButton.trigger('click')

            // then: 不触发 save 事件
            expect(wrapper.emitted('save')).toBeFalsy()
        })
    })

    // ==================== 验证测试 ====================
    describe('验证测试', () => {
        it('should_show_content_required_validation', async () => {
            // given: 空内容的编辑器
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 尝试保存
            const saveButton = wrapper.find('button[data-testid="save-btn"]')
            await saveButton.trigger('click')

            // then: 显示验证错误
            const errorMsg = wrapper.find('[data-testid="content-error-msg"]')
            expect(errorMsg.exists()).toBe(true)
            expect(errorMsg.text()).toBe('Content is required')
        })

        it('should_show_max_length_hint', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 输入内容接近最大长度
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('a'.repeat(4900))

            // then: 显示剩余字符提示
            const lengthHint = wrapper.find('[data-testid="length-hint"]')
            expect(lengthHint.exists()).toBe(true)
            expect(lengthHint.text()).toContain('100')
        })

        it('should_prevent_exceeding_max_length', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 尝试输入超过最大长度的内容
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            const longContent = 'a'.repeat(MAX_CONTENT_LENGTH + 100)

            // 使用 JavaScript 直接设置值来模拟用户输入
            const textarea = contentInput.element as HTMLTextAreaElement
            textarea.value = longContent
            await contentInput.trigger('input')

            // then: 内容被截断到最大长度
            expect(wrapper.vm.content.length).toBeLessThanOrEqual(MAX_CONTENT_LENGTH)
        })

        it('should_show_error_when_exceeding_max_length', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 尝试输入超过最大长度的内容
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            await contentInput.setValue('a'.repeat(MAX_CONTENT_LENGTH + 1))

            // then: 显示错误提示
            const errorMsg = wrapper.find('[data-testid="content-error-msg"]')
            expect(errorMsg.exists()).toBe(true)
            expect(errorMsg.text()).toContain('5000')
        })
    })

    // ==================== 状态测试 ====================
    describe('状态测试', () => {
        it('should_show_loading_state_when_saving', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 设置保存中状态
            await wrapper.setData({ isSaving: true })

            // then: 显示保存中状态
            const savingIndicator = wrapper.find('[data-testid="saving-indicator"]')
            expect(savingIndicator.exists()).toBe(true)
        })

        it('should_disable_inputs_when_saving', async () => {
            // given: 编辑器组件
            const wrapper = mount(NoteEditorComponent, {
                props: {
                    note: null
                }
            })

            // when: 设置保存中状态
            await wrapper.setData({ isSaving: true })

            // then: 输入框被禁用
            const contentInput = wrapper.find('textarea[data-testid="note-content-input"]')
            expect(contentInput.attributes('disabled')).toBeDefined()
        })
    })
})

// ==================== Mock 组件（测试用） ====================

/**
 * NoteEditor 组件（测试用 Mock）
 * 实际项目中应从 @/components/note/NoteEditor.vue 导入
 */
const NoteEditorComponent = {
    name: 'NoteEditor',
    props: {
        note: {
            type: Object,
            default: null
        }
    },
    emits: ['save', 'cancel'],
    template: `
        <form @submit.prevent="handleSubmit" data-testid="note-editor-form">
            <textarea
                data-testid="note-content-input"
                v-model="content"
                :disabled="isSaving"
                @input="validateContent"
            ></textarea>
            <div v-if="contentError" data-testid="content-error-msg">{{ contentError }}</div>
            <div v-if="content.length > 4900" data-testid="length-hint">
                {{ 5000 - content.length }} characters remaining
            </div>

            <input
                type="date"
                data-testid="note-date-picker"
                v-model="selectedDate"
                :disabled="isSaving"
            />

            <input
                type="text"
                data-testid="note-labels-input"
                v-model="labelInput"
                placeholder="Add labels"
                @keydown.enter.prevent="addLabel"
            />
            <div v-for="(label, index) in labels" :key="label">
                <span>{{ label }}</span>
                <button
                    type="button"
                    data-testid="remove-label-btn"
                    @click="removeLabel(index)"
                >x</button>
            </div>

            <div v-if="isSaving" data-testid="saving-indicator">Saving...</div>

            <button
                type="submit"
                data-testid="save-btn"
                :disabled="!isValid || isSaving"
            >Save</button>
            <button
                type="button"
                data-testid="cancel-btn"
                :disabled="isSaving"
                @click="$emit('cancel')"
            >Cancel</button>
        </form>
    `,
    data() {
        return {
            content: this.note?.content || '',
            selectedDate: this.note?.date || null,
            labels: this.note?.labels || [],
            labelInput: '',
            isSaving: false,
            contentError: ''
        }
    },
    computed: {
        isValid(): boolean {
            return this.content.trim().length > 0 && this.content.length <= 5000
        }
    },
    methods: {
        handleSubmit() {
            if (!this.isValid) return

            this.$emit('save', {
                id: this.note?.id,
                content: this.content,
                date: this.selectedDate,
                labels: this.labels
            })
        },
        validateContent() {
            if (!this.content.trim()) {
                this.contentError = 'Content is required'
            } else if (this.content.length > 5000) {
                this.contentError = 'Content exceeds 5000 characters'
            } else {
                this.contentError = ''
            }
        },
        addLabel() {
            if (this.labelInput.trim() && !this.labels.includes(this.labelInput.trim())) {
                this.labels.push(this.labelInput.trim())
                this.labelInput = ''
            }
        },
        removeLabel(index: number) {
            this.labels.splice(index, 1)
        }
    }
}
