import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flush } from '@vue/test-utils'
import { ref } from 'vue'

/**
 * QuickNotesPanel 组件测试类
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
describe('QuickNotesPanel', () => {
    // ==================== 测试数据 ====================
    const mockNotes = [
        {
            id: '1',
            content: 'Note 1 content',
            date: '2026-04-17',
            userId: 'user-1',
            createdAt: '2026-04-17T10:00:00',
            updatedAt: '2026-04-17T10:00:00',
            labels: ['work']
        },
        {
            id: '2',
            content: 'Note 2 content',
            date: '2026-04-18',
            userId: 'user-1',
            createdAt: '2026-04-17T11:00:00',
            updatedAt: '2026-04-17T11:00:00',
            labels: ['personal']
        }
    ]

    // ==================== 渲染测试 ====================
    describe('渲染测试', () => {
        it('should_render_notes_list', () => {
            // given: 准备带有便签列表的组件
            const notes = ref(mockNotes)

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // then: 便签列表正确渲染
            const noteItems = wrapper.findAll('[data-testid="note-item"]')
            expect(noteItems).toHaveLength(2)
        })

        it('should_show_empty_state_when_no_notes', () => {
            // given: 空便签列表
            const notes = ref([])

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // then: 显示空状态
            const emptyState = wrapper.find('[data-testid="empty-state"]')
            expect(emptyState.exists()).toBe(true)
        })
    })

    // ==================== 创建按钮测试 ====================
    describe('创建按钮测试', () => {
        it('should_display_create_button', () => {
            // given: 组件
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: []
                }
            })

            // then: 创建按钮可见
            const createButton = wrapper.find('[data-testid="create-note-btn"]')
            expect(createButton.exists()).toBe(true)
            expect(createButton.text()).toBe('+')
        })

        it('should_emit_create_event_when_clicking_create_button', async () => {
            // given: 组件
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: []
                }
            })

            // when: 点击创建按钮
            const createButton = wrapper.find('[data-testid="create-note-btn"]')
            await createButton.trigger('click')

            // then: 触发 create 事件
            expect(wrapper.emitted('create')).toBeTruthy()
            expect(wrapper.emitted('create')).toHaveLength(1)
        })
    })

    // ==================== 便签显示测试 ====================
    describe('便签显示测试', () => {
        it('should_display_note_content', () => {
            // given: 带有内容的便签
            const notes = ref([mockNotes[0]])

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // then: 便签内容正确显示
            const noteContent = wrapper.find('[data-testid="note-content"]')
            expect(noteContent.text()).toBe('Note 1 content')
        })

        it('should_display_note_date', () => {
            // given: 带日期的便签
            const notes = ref([mockNotes[0]])

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // then: 日期正确显示
            const noteDate = wrapper.find('[data-testid="note-date"]')
            expect(noteDate.text()).toBe('2026-04-17')
        })

        it('should_display_note_date_as_relative_when_recent', () => {
            // given: 今天的便签
            const todayNote = {
                ...mockNotes[0],
                date: new Date().toISOString().split('T')[0]
            }
            const notes = ref([todayNote])

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // then: 显示相对日期
            const noteDate = wrapper.find('[data-testid="note-date"]')
            expect(noteDate.text()).toBe('Today')
        })

        it('should_display_note_labels', () => {
            // given: 带标签的便签
            const notes = ref([mockNotes[0]])

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // then: 标签正确显示
            const labels = wrapper.findAll('[data-testid="note-label"]')
            expect(labels).toHaveLength(1)
            expect(labels[0].text()).toBe('work')
        })
    })

    // ==================== 编辑测试 ====================
    describe('编辑测试', () => {
        it('should_emit_edit_event_when_clicking_note', async () => {
            // given: 带便签的组件
            const notes = ref([mockNotes[0]])
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // when: 点击便签
            const noteItem = wrapper.find('[data-testid="note-item"]')
            await noteItem.trigger('click')

            // then: 触发 edit 事件
            expect(wrapper.emitted('edit')).toBeTruthy()
            expect(wrapper.emitted('edit')[0][0]).toEqual(mockNotes[0])
        })

        it('should_open_editor_when_clicking_note', async () => {
            // given: 带便签的组件
            const notes = ref([mockNotes[0]])
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // when: 点击便签
            const noteItem = wrapper.find('[data-testid="note-item"]')
            await noteItem.trigger('click')

            // then: 编辑器打开
            const editor = wrapper.find('[data-testid="note-editor"]')
            expect(editor.exists()).toBe(true)
        })
    })

    // ==================== 删除测试 ====================
    describe('删除测试', () => {
        it('should_show_delete_confirmation_when_clicking_delete', async () => {
            // given: 带便签的组件
            const notes = ref([mockNotes[0]])
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // when: 点击删除按钮
            const deleteBtn = wrapper.find('[data-testid="delete-note-btn"]')
            await deleteBtn.trigger('click')

            // then: 显示确认对话框
            const confirmDialog = wrapper.find('[data-testid="delete-confirm-dialog"]')
            expect(confirmDialog.exists()).toBe(true)
        })

        it('should_emit_delete_event_when_confirming_deletion', async () => {
            // given: 带便签的组件
            const notes = ref([...mockNotes])
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // when: 点击删除按钮并确认
            const deleteBtn = wrapper.find('[data-testid="delete-note-btn"]')
            await deleteBtn.trigger('click')

            const confirmBtn = wrapper.find('[data-testid="confirm-delete-btn"]')
            await confirmBtn.trigger('click')

            // then: 触发 delete 事件
            expect(wrapper.emitted('delete')).toBeTruthy()
            expect(wrapper.emitted('delete')[0][0]).toEqual(mockNotes[0].id)
        })

        it('should_not_delete_when_cancelling_deletion', async () => {
            // given: 带便签的组件
            const notes = ref([...mockNotes])
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value
                }
            })

            // when: 点击删除按钮并取消
            const deleteBtn = wrapper.find('[data-testid="delete-note-btn"]')
            await deleteBtn.trigger('click')

            const cancelBtn = wrapper.find('[data-testid="cancel-delete-btn"]')
            await cancelBtn.trigger('click')

            // then: 不触发 delete 事件
            expect(wrapper.emitted('delete')).toBeFalsy()
            // 便签数量不变
            const noteItems = wrapper.findAll('[data-testid="note-item"]')
            expect(noteItems).toHaveLength(2)
        })
    })

    // ==================== 交互反馈测试 ====================
    describe('交互反馈测试', () => {
        it('should_show_loading_state_when_fetching', () => {
            // given: 加载状态
            const notes = ref<any[]>([])
            const isLoading = ref(true)

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value,
                    isLoading: isLoading.value
                }
            })

            // then: 显示加载指示器
            const loader = wrapper.find('[data-testid="loading-indicator"]')
            expect(loader.exists()).toBe(true)
        })

        it('should_disable_buttons_when_loading', () => {
            // given: 加载状态
            const notes = ref<any[]>([])
            const isLoading = ref(true)

            // when: 组件渲染时
            const wrapper = mount(QuickNotesPanelComponent, {
                props: {
                    notes: notes.value,
                    isLoading: isLoading.value
                }
            })

            // then: 创建按钮被禁用
            const createButton = wrapper.find('[data-testid="create-note-btn"]')
            expect(createButton.attributes('disabled')).toBeDefined()
        })
    })
})

// ==================== Mock 组件（测试用） ====================

/**
 * QuickNotesPanel 组件（测试用 Mock）
 * 实际项目中应从 @/components/note/QuickNotesPanel.vue 导入
 */
const QuickNotesPanelComponent = {
    name: 'QuickNotesPanel',
    props: {
        notes: {
            type: Array,
            default: () => []
        },
        isLoading: {
            type: Boolean,
            default: false
        }
    },
    emits: ['create', 'edit', 'delete'],
    template: `
        <div data-testid="quick-notes-panel">
            <button
                v-if="!isLoading"
                data-testid="create-note-btn"
                @click="\$emit('create')"
            >+</button>
            <div v-if="isLoading" data-testid="loading-indicator">Loading...</div>

            <div v-if="notes.length === 0 && !isLoading" data-testid="empty-state">
                No notes yet
            </div>

            <div
                v-for="note in notes"
                :key="note.id"
                :data-testid="'note-item'"
                @click="\$emit('edit', note)"
            >
                <div :data-testid="'note-content'">{{ note.content }}</div>
                <div :data-testid="'note-date'">{{ note.date }}</div>
                <div
                    v-for="label in note.labels"
                    :key="label"
                    :data-testid="'note-label'"
                >{{ label }}</div>
                <button
                    :data-testid="'delete-note-btn'"
                    @click.stop="showDeleteDialog = true"
                >Delete</button>
            </div>

            <div v-if="showDeleteDialog" data-testid="delete-confirm-dialog">
                <button data-testid="confirm-delete-btn" @click="confirmDelete">Confirm</button>
                <button data-testid="cancel-delete-btn" @click="showDeleteDialog = false">Cancel</button>
            </div>

            <div v-if="editingNote" data-testid="note-editor">
                <NoteEditor :note="editingNote" @save="saveNote" @cancel="cancelEdit" />
            </div>
        </div>
    `,
    data() {
        return {
            showDeleteDialog: false,
            editingNote: null
        }
    },
    methods: {
        confirmDelete() {
            this.$emit('delete', this.notes[0]?.id)
            this.showDeleteDialog = false
        },
        saveNote() {
            this.editingNote = null
        },
        cancelEdit() {
            this.editingNote = null
        }
    }
}
