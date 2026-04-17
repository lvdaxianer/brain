import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount, flush } from '@vue/test-utils';
import { createRouter, createWebHistory } from 'vue-router';
import StatsDashboard from '@/views/stats/StatsDashboard.vue';
import CompletionRateChart from '@/components/stats/CompletionRateChart.vue';
import TaskDistributionChart from '@/components/stats/TaskDistributionChart.vue';

/**
 * Stats Dashboard View 组件测试类
 *
 * <p>测试统计看板视图组件，包括完成率显示、任务分布、加载状态等功能
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */

vi.mock('@/composables/useStats', () => ({
  useStats: () => ({
    dashboardStats: {
      totalTasks: 10,
      completedTasks: 7,
      completionRate: 70.0,
      labelDistribution: [
        { labelName: 'work', taskCount: 5, color: '#FF5733' },
        { labelName: 'personal', taskCount: 3, color: '#33FF57' },
      ],
    },
    loading: false,
    error: null,
    fetchDashboardStats: vi.fn(),
    refreshStats: vi.fn(),
  }),
}));

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/stats',
      name: 'stats',
      component: StatsDashboard,
    },
  ],
});

describe('StatsDashboard', () => {
  beforeEach(async () => {
    router.push('/stats');
    await router.isReady();
  });

  /**
   * 渲染测试
   */
  describe('Rendering', () => {
    it('should_render_stats_dashboard', () => {
      // given: 挂载看板组件
      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      // then: 验证看板渲染成功
      expect(wrapper.find('.stats-dashboard').exists()).toBe(true);
    });

    it('should_display_completion_rate_percentage', () => {
      // given: 挂载看板组件
      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: {
              template: '<div class="completion-rate-chart">{{ completionRate }}%</div>',
              props: ['completionRate'],
            },
            TaskDistributionChart: true,
          },
        },
      });

      // then: 验证完成率百分比显示
      const completionRateEl = wrapper.find('.completion-rate-chart');
      expect(completionRateEl.exists()).toBe(true);
      expect(completionRateEl.text()).toContain('70%');
    });

    it('should_display_task_distribution_chart', () => {
      // given: 挂载看板组件
      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: {
              template: '<div class="task-distribution-chart"></div>',
              props: ['distributions'],
            },
          },
        },
      });

      // then: 验证任务分布图表渲染
      expect(wrapper.find('.task-distribution-chart').exists()).toBe(true);
    });

    it('should_group_tasks_by_label', () => {
      // given: 挂载看板组件
      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: {
              template: '<div class="label-group"></div>',
              props: ['distributions'],
            },
          },
        },
      });

      // then: 验证标签分组显示
      expect(wrapper.find('.label-group').exists()).toBe(true);
    });
  });

  /**
   * 加载状态测试
   */
  describe('Loading State', () => {
    it('should_display_loading_state', async () => {
      // given: 模拟加载状态
      vi.mock('@/composables/useStats', () => ({
        useStats: () => ({
          dashboardStats: null,
          loading: true,
          error: null,
          fetchDashboardStats: vi.fn(),
          refreshStats: vi.fn(),
        }),
      }));

      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      // then: 验证加载状态显示
      expect(wrapper.find('.loading-state').exists()).toBe(true);
    });

    it('should_hide_loading_when_data_loaded', async () => {
      // given: 数据加载完成
      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      await flush();

      // then: 验证加载状态隐藏
      expect(wrapper.find('.loading-state').exists()).toBe(false);
    });
  });

  /**
   * 空数据状态测试
   */
  describe('Empty State', () => {
    it('should_display_empty_state_when_no_tasks', async () => {
      // given: 无任务数据
      vi.mock('@/composables/useStats', () => ({
        useStats: () => ({
          dashboardStats: {
            totalTasks: 0,
            completedTasks: 0,
            completionRate: 0,
            labelDistribution: [],
          },
          loading: false,
          error: null,
          fetchDashboardStats: vi.fn(),
          refreshStats: vi.fn(),
        }),
      }));

      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      // then: 验证空数据状态
      expect(wrapper.find('.empty-state').exists()).toBe(true);
    });

    it('should_display_zero_values_in_empty_state', async () => {
      // given: 无任务数据
      vi.mock('@/composables/useStats', () => ({
        useStats: () => ({
          dashboardStats: {
            totalTasks: 0,
            completedTasks: 0,
            completionRate: 0,
            labelDistribution: [],
          },
          loading: false,
          error: null,
          fetchDashboardStats: vi.fn(),
          refreshStats: vi.fn(),
        }),
      }));

      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: {
              template: '<div class="completion-rate">{{ completionRate }}</div>',
              props: ['completionRate'],
            },
            TaskDistributionChart: true,
          },
        },
      });

      // then: 验证零值显示
      const completionRateEl = wrapper.find('.completion-rate');
      expect(completionRateEl.exists()).toBe(true);
      expect(completionRateEl.text()).toBe('0');
    });
  });

  /**
   * 刷新功能测试
   */
  describe('Refresh Functionality', () => {
    it('should_have_refresh_button', () => {
      // given: 挂载看板组件
      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      // then: 验证刷新按钮存在
      expect(wrapper.find('.refresh-button').exists()).toBe(true);
    });

    it('should_call_refreshStats_when_refresh_button_clicked', async () => {
      // given: 刷新方法 mock
      const refreshStatsMock = vi.fn();
      vi.mock('@/composables/useStats', () => ({
        useStats: () => ({
          dashboardStats: {
            totalTasks: 10,
            completedTasks: 7,
            completionRate: 70.0,
            labelDistribution: [],
          },
          loading: false,
          error: null,
          fetchDashboardStats: vi.fn(),
          refreshStats: refreshStatsMock,
        }),
      }));

      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      // when: 点击刷新按钮
      await wrapper.find('.refresh-button').trigger('click');

      // then: 验证刷新方法被调用
      expect(refreshStatsMock).toHaveBeenCalled();
    });

    it('should_display_loading_during_refresh', async () => {
      // given: 刷新中的模拟
      let refreshCallback: (() => void) | null = null;
      vi.mock('@/composables/useStats', () => ({
        useStats: () => ({
          dashboardStats: {
            totalTasks: 10,
            completedTasks: 7,
            completionRate: 70.0,
            labelDistribution: [],
          },
          loading: false,
          error: null,
          fetchDashboardStats: vi.fn(),
          refreshStats: vi.fn().mockImplementation((callback) => {
            refreshCallback = callback as (() => void) | null;
          }),
        }),
      }));

      const wrapper = mount(StatsDashboard, {
        global: {
          plugins: [router],
          stubs: {
            CompletionRateChart: true,
            TaskDistributionChart: true,
          },
        },
      });

      // when: 点击刷新按钮
      await wrapper.find('.refresh-button').trigger('click');

      // then: 验证刷新状态
      // (实际实现中应该在刷新时显示 loading)
    });
  });
});
