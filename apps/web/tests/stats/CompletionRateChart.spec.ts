import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount } from '@vue/test-utils';
import CompletionRateChart from '@/components/stats/CompletionRateChart.vue';

/**
 * Completion Rate Chart 组件测试类
 *
 * <p>测试完成率环形图组件，包括百分比显示、完成/未完成数量、动画过渡等功能
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */

describe('CompletionRateChart', () => {
  const defaultProps = {
    completedTasks: 7,
    totalTasks: 10,
    completionRate: 70.0,
  };

  /**
   * 渲染测试
   */
  describe('Rendering', () => {
    it('should_render_donut_chart', () => {
      // given: 挂载环形图组件
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // then: 验证环形图渲染成功
      expect(wrapper.find('.completion-rate-chart').exists()).toBe(true);
      expect(wrapper.find('.donut-chart').exists()).toBe(true);
    });

    it('should_display_percentage_number', () => {
      // given: 挂载环形图组件
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // then: 验证百分比数字显示
      const percentageEl = wrapper.find('.percentage-value');
      expect(percentageEl.exists()).toBe(true);
      expect(percentageEl.text()).toBe('70%');
    });

    it('should_display_completed_tasks_count', () => {
      // given: 挂载环形图组件
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // then: 验证已完成任务数量显示
      const completedEl = wrapper.find('.completed-count');
      expect(completedEl.exists()).toBe(true);
      expect(completedEl.text()).toContain('7');
    });

    it('should_display_incomplete_tasks_count', () => {
      // given: 挂载环形图组件
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // then: 验证未完成任务数量显示
      const incompleteEl = wrapper.find('.incomplete-count');
      expect(incompleteEl.exists()).toBe(true);
      expect(incompleteEl.text()).toContain('3');
    });

    it('should_display_zero_tasks_empty_state', () => {
      // given: 零任务数据
      const zeroProps = {
        completedTasks: 0,
        totalTasks: 0,
        completionRate: 0,
      };

      const wrapper = mount(CompletionRateChart, {
        props: zeroProps,
      });

      // then: 验证空状态显示
      const emptyStateEl = wrapper.find('.empty-state');
      expect(emptyStateEl.exists()).toBe(true);
    });

    it('should_update_chart_when_rate_changes', async () => {
      // given: 初始完成率
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // when: 更新完成率
      await wrapper.setProps({ completionRate: 85.0, completedTasks: 17, totalTasks: 20 });

      // then: 验证图表更新
      const percentageEl = wrapper.find('.percentage-value');
      expect(percentageEl.text()).toBe('85%');
    });
  });

  /**
   * 动画过渡测试
   */
  describe('Animation', () => {
    it('should_have_animation_on_initial_render', () => {
      // given: 挂载环形图组件
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // then: 验证动画类名存在
      const donutChart = wrapper.find('.donut-chart');
      expect(donutChart.classes()).toContain('animate');
    });

    it('should_animate_progress_fill', async () => {
      // given: 挂载环形图组件
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // then: 验证进度填充动画
      const progressFill = wrapper.find('.progress-fill');
      expect(progressFill.exists()).toBe(true);
    });

    it('should_have_smooth_transition_on_rate_update', async () => {
      // given: 初始挂载
      const wrapper = mount(CompletionRateChart, {
        props: defaultProps,
      });

      // when: 更新数据
      await wrapper.setProps({ completionRate: 90.0 });

      // then: 验证平滑过渡（通过 CSS transition 类）
      const chartContainer = wrapper.find('.chart-container');
      expect(chartContainer.classes()).toContain('transition');
    });
  });

  /**
   * 边界情况测试
   */
  describe('Edge Cases', () => {
    it('should_handle_100_percent_completion', () => {
      // given: 100% 完成率
      const fullCompletionProps = {
        completedTasks: 10,
        totalTasks: 10,
        completionRate: 100.0,
      };

      const wrapper = mount(CompletionRateChart, {
        props: fullCompletionProps,
      });

      // then: 验证显示
      const percentageEl = wrapper.find('.percentage-value');
      expect(percentageEl.text()).toBe('100%');
    });

    it('should_handle_0_percent_completion', () => {
      // given: 0% 完成率
      const zeroCompletionProps = {
        completedTasks: 0,
        totalTasks: 10,
        completionRate: 0.0,
      };

      const wrapper = mount(CompletionRateChart, {
        props: zeroCompletionProps,
      });

      // then: 验证显示
      const percentageEl = wrapper.find('.percentage-value');
      expect(percentageEl.text()).toBe('0%');
    });

    it('should_handle_large_numbers', () => {
      // given: 大数量任务
      const largeNumberProps = {
        completedTasks: 9999,
        totalTasks: 10000,
        completionRate: 99.99,
      };

      const wrapper = mount(CompletionRateChart, {
        props: largeNumberProps,
      });

      // then: 验证大数字显示正常
      const completedEl = wrapper.find('.completed-count');
      expect(completedEl.text()).toContain('9999');
    });
  });
});
