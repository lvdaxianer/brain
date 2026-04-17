import { describe, it, expect, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import TaskDistributionChart from '@/components/stats/TaskDistributionChart.vue';

/**
 * Task Distribution Chart 组件测试类
 *
 * <p>测试任务分布图表组件，包括柱状图/饼图渲染、标签分组、筛选功能等
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */

describe('TaskDistributionChart', () => {
  const defaultDistributions = [
    { labelName: 'work', taskCount: 5, color: '#FF5733' },
    { labelName: 'personal', taskCount: 3, color: '#33FF57' },
    { labelName: 'urgent', taskCount: 2, color: '#3357FF' },
  ];

  /**
   * 渲染测试
   */
  describe('Rendering', () => {
    it('should_render_bar_or_pie_chart', () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
        },
      });

      // then: 验证图表渲染成功
      expect(wrapper.find('.task-distribution-chart').exists()).toBe(true);
      expect(
        wrapper.find('.bar-chart').exists() || wrapper.find('.pie-chart').exists()
      ).toBe(true);
    });

    it('should_display_task_count_for_each_label', () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
        },
      });

      // then: 验证每个标签的任务数量显示
      const labelItems = wrapper.findAll('.label-item');
      expect(labelItems.length).toBe(3);

      // 验证 work 标签显示 5 个任务
      const workItem = wrapper.find('.label-item[data-label="work"]');
      expect(workItem.exists()).toBe(true);
      expect(workItem.text()).toContain('5');
    });

    it('should_display_label_names', () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
        },
      });

      // then: 验证标签名称显示
      expect(wrapper.text()).toContain('work');
      expect(wrapper.text()).toContain('personal');
      expect(wrapper.text()).toContain('urgent');
    });

    it('should_display_label_colors', () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
        },
      });

      // then: 验证标签颜色显示
      const workItem = wrapper.find('.label-item[data-label="work"]');
      const colorIndicator = workItem.find('.color-indicator');
      expect(colorIndicator.exists()).toBe(true);
      expect(colorIndicator.attributes('style')).toContain('#FF5733');
    });
  });

  /**
   * 标签分组测试
   */
  describe('Label Grouping', () => {
    it('should_group_tasks_by_label', () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
        },
      });

      // then: 验证标签分组
      const labelGroups = wrapper.findAll('.label-group');
      expect(labelGroups.length).toBe(3);
    });

    it('should_calculate_correct_percentages', () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
        },
      });

      // then: 验证百分比计算 (work: 5/10 = 50%, personal: 3/10 = 30%, urgent: 2/10 = 20%)
      const workItem = wrapper.find('.label-item[data-label="work"]');
      const percentageEl = workItem.find('.percentage-value');
      expect(percentageEl.text()).toBe('50%');
    });

    it('should_sort_labels_by_task_count_descending', () => {
      // given: 乱序的标签数据
      const unsortedDistributions = [
        { labelName: 'small', taskCount: 1, color: '#AAAAAA' },
        { labelName: 'large', taskCount: 10, color: '#BBBBBB' },
        { labelName: 'medium', taskCount: 5, color: '#CCCCCC' },
      ];

      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: unsortedDistributions,
          sortByCount: true,
        },
      });

      // then: 验证按数量降序排列
      const labelItems = wrapper.findAll('.label-item');
      expect(labelItems[0].attributes('data-label')).toBe('large');
      expect(labelItems[1].attributes('data-label')).toBe('medium');
      expect(labelItems[2].attributes('data-label')).toBe('small');
    });
  });

  /**
   * 无标签任务测试
   */
  describe('Unlabeled Tasks', () => {
    it('should_display_tasks_without_labels', () => {
      // given: 包含无标签任务的分布
      const distributionsWithUnlabeled = [
        ...defaultDistributions,
        { labelName: 'unlabeled', taskCount: 2, color: '#CCCCCC' },
      ];

      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: distributionsWithUnlabeled,
        },
      });

      // then: 验证无标签任务显示
      const unlabeledItem = wrapper.find('.label-item[data-label="unlabeled"]');
      expect(unlabeledItem.exists()).toBe(true);
      expect(unlabeledItem.text()).toContain('2');
    });

    it('should_handle_empty_label_name', () => {
      // given: 空标签名称
      const distributionsWithEmpty = [
        { labelName: '', taskCount: 3, color: '#DDDDDD' },
      ];

      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: distributionsWithEmpty,
        },
      });

      // then: 验证空标签名称处理
      const emptyLabelItem = wrapper.find('.label-item[data-label="empty"]');
      expect(emptyLabelItem.exists()).toBe(true);
    });
  });

  /**
   * 点击筛选测试
   */
  describe('Click Filter', () => {
    it('should_emit_filter_event_when_label_clicked', async () => {
      // given: 挂载分布图表组件
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
          clickable: true,
        },
      });

      // when: 点击标签
      const workItem = wrapper.find('.label-item[data-label="work"]');
      await workItem.trigger('click');

      // then: 验证筛选事件
      expect(wrapper.emitted('filter')).toBeTruthy();
      expect(wrapper.emitted('filter')?.[0]).toEqual(['work']);
    });

    it('should_highlight_selected_label', async () => {
      // given: 可点击的分布图表
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
          clickable: true,
        },
      });

      // when: 点击标签
      const workItem = wrapper.find('.label-item[data-label="work"]');
      await workItem.trigger('click');

      // then: 验证标签高亮
      expect(workItem.classes()).toContain('selected');
    });

    it('should_toggle_filter_when_same_label_clicked_again', async () => {
      // given: 可点击的分布图表
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: defaultDistributions,
          clickable: true,
        },
      });

      // when: 重复点击同一标签
      const workItem = wrapper.find('.label-item[data-label="work"]');
      await workItem.trigger('click');
      await workItem.trigger('click');

      // then: 验证切换效果
      expect(wrapper.emitted('filter')).toHaveLength(2);
      expect(wrapper.emitted('filter')?.[1]).toEqual([null]); // null 表示取消筛选
    });
  });

  /**
   * 空数据状态测试
   */
  describe('Empty State', () => {
    it('should_display_empty_state_when_no_distributions', () => {
      // given: 空分布数据
      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: [],
        },
      });

      // then: 验证空状态显示
      expect(wrapper.find('.empty-state').exists()).toBe(true);
      expect(wrapper.text()).toContain('No tasks');
    });

    it('should_display_zero_for_all_labels_when_no_tasks', () => {
      // given: 全零数据
      const zeroDistributions = [
        { labelName: 'work', taskCount: 0, color: '#FF5733' },
      ];

      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: zeroDistributions,
        },
      });

      // then: 验证零值显示
      const workItem = wrapper.find('.label-item[data-label="work"]');
      expect(workItem.text()).toContain('0');
    });
  });

  /**
   * 边界情况测试
   */
  describe('Edge Cases', () => {
    it('should_handle_single_label', () => {
      // given: 单个标签
      const singleDistribution = [
        { labelName: 'only', taskCount: 10, color: '#FF5733' },
      ];

      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: singleDistribution,
        },
      });

      // then: 验证单个标签显示 100%
      const onlyItem = wrapper.find('.label-item[data-label="only"]');
      const percentageEl = onlyItem.find('.percentage-value');
      expect(percentageEl.text()).toBe('100%');
    });

    it('should_handle_many_labels', () => {
      // given: 大量标签
      const manyDistributions = Array.from({ length: 20 }, (_, i) => ({
        labelName: `label-${i}`,
        taskCount: Math.floor(Math.random() * 100),
        color: `#${Math.floor(Math.random() * 16777215).toString(16)}`,
      }));

      const wrapper = mount(TaskDistributionChart, {
        props: {
          distributions: manyDistributions,
        },
      });

      // then: 验证大量标签渲染正常
      const labelItems = wrapper.findAll('.label-item');
      expect(labelItems.length).toBe(20);
    });
  });
});
