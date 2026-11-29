<script setup>
import { nextTick, onMounted, onUnmounted, reactive, ref, shallowRef } from 'vue'
import { getStat } from '../api'
import * as echarts from 'echarts/core'
import { BarChart, PieChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TitleComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

// 按需注册，避免整包引入；条形图依赖 GridComponent（直角坐标系）
echarts.use([PieChart, BarChart, TooltipComponent, LegendComponent, TitleComponent, GridComponent, CanvasRenderer])

const stat = reactive({ total: 0, byStatus: {}, byCategory: {}, hotTitles: [] })
const statusRef = ref(null)
const categoryRef = ref(null)
const statusChart = shallowRef(null)
const categoryChart = shallowRef(null)

// 与系统主色一致：处理中沿用头部深青，未分类用灰色
const STATUS_COLORS = { 新建: '#409eff', 处理中: '#2b5d66', 已关闭: '#a8abb2' }
const CATEGORY_COLORS = ['#2b5d66', '#409eff', '#67c23a', '#e6a23c', '#a8abb2']

function renderStatus() {
  if (!statusRef.value) return
  if (!statusChart.value) statusChart.value = echarts.init(statusRef.value)
  const data = Object.entries(stat.byStatus).map(([name, value]) => ({
    name,
    value,
    itemStyle: { color: STATUS_COLORS[name] || '#a8abb2' },
  }))
  statusChart.value.setOption({
    animation: false,
    title: {
      text: String(stat.total),
      subtext: '工单总量',
      left: 'center',
      top: '34%',
      textStyle: { fontSize: 26, fontWeight: 'bold', color: '#303133' },
      subtextStyle: { fontSize: 12, color: '#909399' },
    },
    tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
    legend: { bottom: 0, icon: 'circle', itemWidth: 8, itemHeight: 8 },
    series: [{
      type: 'pie',
      radius: ['46%', '66%'],
      center: ['50%', '46%'],
      avoidLabelOverlap: true,
      label: { show: false },
      emphasis: { label: { show: false }, scaleSize: 6 },
      data,
    }],
  })
}

function renderCategory() {
  if (!categoryRef.value) return
  if (!categoryChart.value) categoryChart.value = echarts.init(categoryRef.value)
  const rows = Object.entries(stat.byCategory)
  categoryChart.value.setOption({
    animation: false,
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 8, right: 40, top: 8, bottom: 8, containLabel: true },
    xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#f0f2f5' } } },
    yAxis: { type: 'category', data: rows.map(([name]) => name), inverse: true, axisTick: { show: false } },
    series: [{
      type: 'bar',
      barMaxWidth: 24,
      itemStyle: { borderRadius: [0, 4, 4, 0] },
      label: { show: true, position: 'right', color: '#606266' },
      data: rows.map(([, value], index) => ({
        value,
        itemStyle: { color: CATEGORY_COLORS[index % CATEGORY_COLORS.length] },
      })),
    }],
  })
}

function resize() {
  statusChart.value?.resize()
  categoryChart.value?.resize()
}

onMounted(async () => {
  Object.assign(stat, await getStat())
  await nextTick()
  if (!stat.total) return
  renderStatus()
  renderCategory()
  window.addEventListener('resize', resize)
})

onUnmounted(() => {
  window.removeEventListener('resize', resize)
  statusChart.value?.dispose()
  categoryChart.value?.dispose()
})
</script>

<template>
  <el-card shadow="never">
    <template #header><strong>工单统计</strong></template>
    <el-empty v-if="!stat.total" description="暂无工单数据" />
    <div v-else class="charts">
      <div class="chart-box">
        <div class="chart-title">按状态</div>
        <div ref="statusRef" class="chart"></div>
      </div>
      <div class="chart-box">
        <div class="chart-title">按分类</div>
        <div ref="categoryRef" class="chart"></div>
      </div>
      <div v-if="stat.hotTitles.length" class="chart-box">
        <div class="chart-title">高频问题</div>
        <el-table :data="stat.hotTitles" size="small" style="margin-top: 8px">
          <el-table-column prop="title" label="问题标题" show-overflow-tooltip />
          <el-table-column prop="cnt" label="出现次数" width="100" align="center" />
        </el-table>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.charts { display: grid; grid-template-columns: 1fr; gap: 16px; }
.chart-box { border: 1px solid #ebeef5; border-radius: 6px; padding: 8px; }
.chart-title { font-size: 13px; color: #606266; padding: 4px 0 0 4px; }
.chart { width: 100%; height: 320px; }
</style>
