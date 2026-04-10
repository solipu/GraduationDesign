<template>
  <!-- 数据表格包装器：包含工具栏、表格主体和分页 -->
  <div class="data-table-wrapper">
    <!-- 工具栏区域：左侧放置筛选条件，右侧放置操作按钮 -->
    <div class="table-toolbar">
      <!-- 左侧工具栏：通过插槽接收父组件传入的筛选组件 -->
      <div class="toolbar-left">
        <slot name="filter" />
      </div>
      <!-- 右侧工具栏：通过插槽接收父组件传入的操作按钮 -->
      <div class="toolbar-right">
        <slot name="actions" />
      </div>
    </div>

    <!-- 数据表格主体：使用 Element UI 的 el-table 组件 -->
    <el-table
        v-loading="loading"
        :data="data"
        :row-key="rowKey"
        element-loading-background="rgba(11,17,32,0.8)"
        element-loading-text="加载中..."
        @selection-change="$emit('selection-change', $event)"
        style="width:100%"
        stripe>
      <!-- 选择列：当 selectable 属性为 true 时显示多选框列 -->
      <el-table-column v-if="selectable" type="selection" width="44" />
      <!-- 默认插槽：允许父组件自定义表格列的内容和结构 -->
      <slot />
    </el-table>


    <!-- 分页区域：当总记录数大于 0 时显示 -->
    <div class="table-pagination" v-if="total > 0">
      <!-- 总记录数显示 -->
      <span class="total-text">共 {{ total }} 条记录</span>
      <!-- 分页控件：包含页码切换和每页条数选择 -->
      <el-pagination
        :current-page="page"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, sizes"
        :page-sizes="[10, 20, 50]"
        @current-change="$emit('page-change', $event)"
        @size-change="$emit('size-change', $event)" />
    </div>
  </div>
</template>

<script>
/**
 * DataTable 组件
 * 通用数据表格组件，封装了表格、工具栏和分页功能
 * 支持自定义筛选条件、操作按钮和表格列
 */
export default {
  name: 'DataTable',
  props: {
    // 表格数据数组
    data: Array,
    // 加载状态标识
    loading: Boolean,
    // 数据总条数，用于分页显示
    total: { type: Number, default: 0 },
    // 当前页码，默认为第 1 页
    page: { type: Number, default: 1 },
    // 每页显示条数，默认为 10 条
    pageSize: { type: Number, default: 10 },
    // 行数据的 Key，用于优化虚拟滚动和保持选中状态
    rowKey: { type: String, default: 'id' },
    // 是否显示多选框列
    selectable: { type: Boolean, default: false }
  }
}
</script>

<style lang="scss" scoped>
/* 数据表格包装器：整体容器样式 */
.data-table-wrapper {
  background: $bg-card;
  border: 1px solid $bg-border;
  border-radius: $radius-lg;
  overflow: hidden;
}

/* 工具栏样式：横向布局，分隔线设计 */
.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid $bg-border;
  gap: 12px;
  flex-wrap: wrap;
}

/* 工具栏左右两侧区域：flex 布局，支持自动换行 */
.toolbar-left, .toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

/* 分页区域样式：位于表格底部，与工具栏对称 */
.table-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-top: 1px solid $bg-border;
}

/* 总记录数文本：使用等宽字体，小字号，浅色文字 */
.total-text {
  font-family: $font-mono;
  font-size: 12px;
  color: $text-muted;
}
</style>
