# Stats Page Design Specification

## 1. Page Overview

统计页面展示任务完成数据，采用仪表盘风格布局：
- 顶部：时间周期选择器 + 概览卡片
- 中部：每日完成率图表 + 标签分布

## 2. Layout Structure

```
┌─────────────────────────────────────────────────────────────┐
│ Header (固定, h-16)                                         │
├─────────────────────────────────────────────────────────────┤
│ Period Selector: [This Week] [This Month] [This Year]       │
├─────────────────────────────────────────────────────────────┤
│ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐           │
│ │ Completion  │ │ Total Tasks │ │ Tags Used   │           │
│ │ Rate        │ │             │ │             │           │
│ │ 85%         │ │ 42          │ │ 8           │           │
│ └─────────────┘ └─────────────┘ └─────────────┘           │
├─────────────────────────────────────────────────────────────┤
│ ┌───────────────────────────────┐ ┌───────────────────────┐│
│ │ Daily Completion Rate Chart   │ │ Tag Distribution      ││
│ │ (lg:col-span-2)              │ │                       ││
│ │                               │ │ ████████████ 12      ││
│ │  ▓▓▓                         │ │ ██████ 6             ││
│ │  ▓▓▓▓▓▓▓                     │ │ ████ 4              ││
│ │  ▓▓▓▓▓▓▓▓▓▓▓▓               │ │                       ││
│ └───────────────────────────────┘ └───────────────────────┘│
└─────────────────────────────────────────────────────────────┘
```

## 3. Stat Cards Specification

### Completion Rate Card
- 数字：text-4xl font-bold text-primary-600
- 百分比数字
- 下方显示 (completed/total)
- 进度条：h-2 bg-gray-200 rounded-full
- 进度条填充：h-full bg-primary-600 rounded-full

### Total Tasks Card
- 数字：text-4xl font-bold text-gray-900
- 下方小字显示 completed/pending
- 绿色：text-green-600 dark:text-green-400
- 橙色：text-orange-600 dark:text-orange-400

### Tags Used Card
- 数字：text-4xl font-bold text-gray-900

## 4. Charts Specification

### Daily Completion Rate Chart
- 类型：柱状图
- 柱子颜色：bg-primary-200 dark:bg-primary-800
- Hover：bg-primary-300 dark:bg-primary-700
- 高度：h-48 (192px)
- 柱子宽度：flex-1
- 柱子间距：gap-1
- X 轴日期：text-xs text-gray-500, rotate-45

### Tag Distribution Chart
- 类型：水平条形图 + 数字
- 标签颜色圆点：w-3 h-3 rounded-full
- 进度条：w-20 h-2 bg-gray-200 rounded-full

## 5. Period Selector

```vue
<div class="flex gap-2 mb-6">
  <button
    v-for="period in ['week', 'month', 'year']"
    :key="period"
    :class="[
      'px-4 py-2 rounded-lg text-sm font-medium transition-colors duration-200',
      selectedPeriod === period
        ? 'bg-primary-600 text-white'
        : 'bg-white dark:bg-gray-800 text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-700'
    ]"
  >
    {{ period === 'week' ? 'This Week' : period === 'month' ? 'This Month' : 'This Year' }}
  </button>
</div>
```

## 6. Animation & Transitions

| 元素 | 动画类型 | 时长 | Easing |
|------|----------|------|--------|
| Period 按钮切换 | background-color, color | 150ms | ease-out |
| 进度条填充 | width | 300ms | ease-in-out |
| 柱子 hover | background-color | 150ms | ease-out |

## 7. Icons (SVG - Required)

```vue
<!-- Check icon for completed -->
<svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
</svg>

<!-- Circle icon for pending -->
<svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
</svg>
```

## 8. Empty States

```vue
<div class="text-center py-8 text-gray-500 dark:text-gray-400">
  No tasks yet
</div>
```

## 9. Color Usage

- Primary: #4F46E5 (图表、选中状态)
- Success: #10B981 (已完成)
- Warning: #F59E0B (待办)
- Text Primary: #111827
- Text Secondary: #6B7280
- Border: #E5E7EB

## 10. Responsive Breakpoints

| Breakpoint | 布局 |
|------------|------|
| mobile (<768px) | 单列堆叠 |
| tablet (768px+) | 双列网格 |
| desktop (>1024px) | 三列 stat cards, 两列图表 |
