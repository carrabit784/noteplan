<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()

const tagList = ref([])
const noteList = ref([])
const scheduleList = ref([])
const searchKeyword = ref('')

onMounted(async () => {
  await fetchHomeData()
})

const fetchHomeData = async (keyword = null) => {
  try {
    const url = keyword 
      ? `http://localhost:8080/api/home/search?keyword=${encodeURIComponent(keyword)}`
      : 'http://localhost:8080/api/home'
    const res = await axios.get(url)
    if (res.data.code === 200) {
      tagList.value = res.data.data.tags || []
      noteList.value = res.data.data.notes || []
      scheduleList.value = res.data.data.schedules || []
    }
  } catch (e) {
    console.error(e)
  }
}

const getTagName = (tagId) => {
  if (!tagId) return null
  const tag = tagList.value.find(t => t.id === tagId)
  return tag ? tag.name : null
}

const getNoteCountByTag = (tagId) => {
  return noteList.value.filter(n => n.tagId === tagId).length
}

const getScheduleCountByTag = (tagId) => {
  return scheduleList.value.filter(s => s.tagId === tagId).length
}

const totalNotes = computed(() => noteList.value.length)
const totalSchedules = computed(() => scheduleList.value.length)

let searchTimer = null
watch(searchKeyword, (newVal) => {
  if (searchTimer) {
    clearTimeout(searchTimer)
  }
  searchTimer = setTimeout(() => {
    fetchHomeData(newVal.trim() || null)
  }, 300)
})

const allEntries = computed(() => {
  const entries = []

  noteList.value.forEach(note => {
    entries.push({
      id: `note-${note.id}`,
      type: 'note',
      title: note.title || '无标题',
      content: note.content,
      date: note.updateTime || note.createTime,
      tagId: note.tagId,
      tagName: getTagName(note.tagId)
    })
  })

  scheduleList.value.forEach(schedule => {
    entries.push({
      id: `schedule-${schedule.id}`,
      type: 'schedule',
      title: schedule.title,
      content: schedule.remark,
      date: schedule.endTime || schedule.startTime,
      tagId: schedule.tagId,
      tagName: getTagName(schedule.tagId)
    })
  })

  return entries.sort((a, b) => new Date(b.date) - new Date(a.date))
})

const groupedEntries = computed(() => {
  const groups = {}
  allEntries.value.forEach(entry => {
    const dateStr = new Date(entry.date).toDateString()
    if (!groups[dateStr]) {
      groups[dateStr] = { date: new Date(entry.date), entries: [] }
    }
    groups[dateStr].entries.push(entry)
  })
  return Object.values(groups).sort((a, b) => b.date - a.date)
})

const formatDateTitle = (date) => {
  const d = new Date(date)
  const today = new Date()
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)

  if (d.toDateString() === today.toDateString()) {
    return '今天'
  }
  if (d.toDateString() === yesterday.toDateString()) {
    return '昨天'
  }

  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const month = d.getMonth() + 1
  const day = d.getDate()
  const weekDay = weekDays[d.getDay()]

  return `${weekDay}, ${month}月${day}日`
}

const formatTime = (dateStr) => {
  const d = new Date(dateStr)
  return `${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}

const openEntry = (entry) => {
  if (entry.type === 'note') {
    const noteId = entry.id.replace('note-', '')
    router.push({ path: '/note' })
  } else {
    const scheduleId = entry.id.replace('schedule-', '')
    router.push({ path: '/schedule/detail', query: { id: scheduleId } })
  }
}

const quickAddNote = () => {
  router.push({ path: '/note' })
}
</script>

<template>
  <div class="home-container">
    <div class="left-sidebar">
      <div class="stats-cards">
        <div class="stat-card insights-card">
          <div class="stat-title">Insights</div>
          <div class="stat-main">
            <div class="stat-value">{{ totalNotes + totalSchedules }}</div>
            <div class="stat-label">
              <div>Entries</div>
              <div>This Year</div>
            </div>
          </div>
        </div>
      </div>

      <div class="tags-section">
        <div class="section-header">
          <span>Tags</span>
        </div>
        <div class="tags-list">
          <div class="tag-item all-tag" @click="searchKeyword = ''">
            <div class="tag-icon all-icon">📝</div>
            <span>All Entries</span>
            <span class="tag-count">{{ totalNotes + totalSchedules }}</span>
          </div>
          <div
              v-for="tag in tagList"
              :key="tag.id"
              class="tag-item"
              @click="searchKeyword = tag.name"
          >
            <div class="tag-icon" :style="{ backgroundColor: tag.rank === 1 ? '#ef4444' : '#6366f1' }"></div>
            <span>{{ tag.name }}</span>
            <span class="tag-count">{{ getNoteCountByTag(tag.id) + getScheduleCountByTag(tag.id) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="content-header">
        <h1>All Entries</h1>
        <div class="search-box">
          <el-icon><Search /></el-icon>
          <input
              v-model="searchKeyword"
              type="text"
              placeholder="Search entries..."
          />
        </div>
      </div>

      <div class="entries-list">
        <div
            v-for="group in groupedEntries"
            :key="group.date.toDateString()"
            class="date-group"
        >
          <div class="date-title">{{ formatDateTitle(group.date) }}</div>
          <div
              v-for="entry in group.entries"
              :key="entry.id"
              class="entry-card"
              @click="openEntry(entry)"
          >
            <div class="entry-header">
              <div class="entry-title">{{ entry.title }}</div>
              <div class="entry-time">{{ formatTime(entry.date) }}</div>
            </div>
            <div v-if="entry.content" class="entry-preview">
              {{ entry.content.slice(0, 100) }}{{ entry.content.length > 100 ? '...' : '' }}
            </div>
            <div v-if="entry.tagName" class="entry-tags">
              <span class="tag-badge">{{ entry.tagName }}</span>
              <span v-if="entry.type === 'schedule'" class="type-badge">⏰</span>
              <span v-else class="type-badge">📄</span>
            </div>
          </div>
        </div>
        <div v-if="allEntries.length === 0" class="empty-state">
          暂无内容，点击右下角按钮添加
        </div>
      </div>

      <button class="floating-add-btn" @click="quickAddNote">
        <el-icon :size="24"><Plus /></el-icon>
      </button>
    </div>
  </div>
</template>

<style scoped>
.home-container {
  display: flex;
  height: calc(100vh - 64px);
  background-color: #faf8f6;
}

.left-sidebar {
  width: 300px;
  padding: 24px 20px;
  border-right: 1px solid #e8e4df;
  overflow-y: auto;
}

.stats-cards {
  margin-bottom: 28px;
}

.stat-card {
  border-radius: 12px;
  padding: 16px 18px;
  margin-bottom: 12px;
}

.insights-card {
  background: linear-gradient(135deg, #8b5cf6, #6366f1);
  color: white;
}

.stat-title {
  font-size: 13px;
  font-weight: 600;
  opacity: 0.9;
  margin-bottom: 10px;
}

.stat-main {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
}

.stat-label {
  font-size: 12px;
  opacity: 0.85;
  line-height: 1.4;
}

.section-header {
  font-size: 13px;
  font-weight: 600;
  color: #78716c;
  margin-bottom: 12px;
}

.tags-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: background-color 0.15s;
}

.tag-item:hover {
  background-color: #f5f3ef;
}

.all-tag {
  background-color: #f5f3ef;
}

.tag-icon {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background-color: #d6d3d1;
}

.all-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.tag-item span:nth-child(2) {
  flex: 1;
  font-size: 14px;
  font-weight: 500;
  color: #44403c;
}

.tag-count {
  font-size: 13px;
  color: #78716c;
  font-weight: 500;
}

.main-content {
  flex: 1;
  padding: 28px 32px;
  overflow-y: auto;
  position: relative;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.content-header h1 {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
  color: #292524;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  background-color: white;
  border: 1px solid #e8e4df;
  border-radius: 50px;
  padding: 10px 16px;
  width: 280px;
}

.search-box input {
  border: none;
  outline: none;
  flex: 1;
  font-size: 14px;
  background: transparent;
}

.search-box .el-icon {
  color: #78716c;
}

.entries-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.date-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.date-title {
  font-size: 14px;
  font-weight: 600;
  color: #78716c;
}

.entry-card {
  background-color: white;
  border: 1px solid #e8e4df;
  border-radius: 12px;
  padding: 16px 18px;
  cursor: pointer;
  transition: box-shadow 0.15s, border-color 0.15s;
}

.entry-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.04);
  border-color: #d6d3d1;
}

.entry-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.entry-title {
  font-size: 16px;
  font-weight: 600;
  color: #292524;
}

.entry-time {
  font-size: 13px;
  color: #a8a29e;
  white-space: nowrap;
  margin-left: 12px;
}

.entry-preview {
  font-size: 14px;
  color: #57534e;
  line-height: 1.6;
  margin-bottom: 10px;
}

.entry-tags {
  display: flex;
  gap: 8px;
  align-items: center;
}

.tag-badge {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 6px;
  background-color: #f5f3ef;
  color: #57534e;
}

.type-badge {
  font-size: 13px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #a8a29e;
  font-size: 15px;
}

.floating-add-btn {
  position: fixed;
  right: 40px;
  bottom: 40px;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  border: none;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(245,158,11,0.35);
  transition: transform 0.15s, box-shadow 0.15s;
}

.floating-add-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 18px rgba(245,158,11,0.45);
}
</style>
