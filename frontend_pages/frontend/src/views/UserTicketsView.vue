<script setup>
import { computed, onMounted, ref } from 'vue'
import { getTicket, listTickets } from '../api'
import TicketSubmitUI from '../components/TicketSubmitUI.vue'
import TicketListUI from '../components/TicketListUI.vue'
import TicketSearchUI from '../components/TicketSearchUI.vue'
import MessagePanelUI from '../components/MessagePanelUI.vue'

// 用户工作台：组合 TicketSubmitUI / TicketListUI / TicketSearchUI / MessagePanelUI
const tickets = ref([])
const current = ref(null)
const me = computed(() => JSON.parse(localStorage.getItem('user') || 'null'))

async function load() {
  tickets.value = await listTickets('mine')
}

async function open(row) {
  current.value = await getTicket(row.ticketId)
}

async function onSubmitted(created) {
  await load()
  await open(created)
}

onMounted(load)
</script>

<template>
  <div class="grid">
    <TicketSubmitUI @submitted="onSubmitted" />
    <TicketListUI :tickets="tickets" @open="open" />
  </div>
  <TicketSearchUI style="margin-top: 16px" @open="open" />
  <el-card v-if="current" shadow="never" style="margin-top: 16px">
    <template #header><strong>{{ current.ticketNo }} · {{ current.title }}</strong>（{{ current.categoryName }}）</template>
    <p class="desc">{{ current.description }}</p>
    <MessagePanelUI :ticket-id="current.ticketId" :status="current.status" :current-user-id="me?.id" />
  </el-card>
</template>

<style scoped>
.grid { display: grid; grid-template-columns: 1fr 1.2fr; gap: 16px; }
.desc { color: #606266; }
</style>
