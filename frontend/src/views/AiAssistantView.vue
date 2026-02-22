<template>
  <div class="ai-container">
    <h2>检测分析助手</h2>
    <p class="subtitle">基于 DeepSeek：智能报告、结果解读与模型分析</p>

    <div v-if="!aiEnabled" class="notice notice-warn">
      当前未配置 DeepSeek API Key，AI 功能不可用。请在服务端配置 <code>app.deepseek.api-key</code> 或环境变量 <code>DEEPSEEK_API_KEY</code>。
    </div>

    <div v-else class="ai-layout">
      <!-- 智能报告：基于历史检测记录 -->
      <section class="report-section">
        <h3>智能报告</h3>
        <p class="section-desc">根据您最近的历史检测记录，生成各模型使用情况、检测效果与性能对比的简要报告。</p>
        <button
          type="button"
          class="btn btn-primary"
          :disabled="reportLoading"
          @click="generateReport"
        >
          {{ reportLoading ? '生成中...' : '生成报告' }}
        </button>
        <div v-if="reportContent" class="summary-result">
          <h4>报告内容</h4>
          <div class="summary-content">{{ reportContent }}</div>
        </div>
        <div v-if="reportError" class="error-message">{{ reportError }}</div>
      </section>

      <!-- 检测结果解读 -->
      <section class="summarize-section">
        <h3>检测结果解读</h3>
        <p class="section-desc">粘贴某次检测的详细结果（如检测列表、类别统计等），由 AI 做要点总结或解读。</p>
        <textarea
          v-model="summarizeText"
          placeholder="粘贴检测结果文本（如 Detected Objects、Statistics、classCounts 等）..."
          class="summarize-input"
          rows="4"
        />
        <div class="summarize-actions">
          <select v-model="summarizeStyle" class="style-select">
            <option value="brief">简洁</option>
            <option value="bullet points">要点列表</option>
            <option value="paragraph">段落总结</option>
          </select>
          <button
            type="button"
            class="btn btn-primary"
            :disabled="summarizing || !summarizeText.trim()"
            @click="doSummarize"
          >
            {{ summarizing ? '解读中...' : '生成解读' }}
          </button>
        </div>
        <div v-if="summaryResult" class="summary-result">
          <h4>解读结果</h4>
          <div class="summary-content">{{ summaryResult }}</div>
        </div>
      </section>

      <!-- 对话：模型对比、结果解读、使用建议 -->
      <section class="chat-section">
        <h3>对话</h3>
        <p class="section-desc">可询问各模型对比、检测结果解读、使用建议等。</p>
        <div class="chat-messages" ref="chatMessagesRef">
          <div v-if="messages.length === 0" class="chat-placeholder">
            输入消息与 AI 对话，例如：哪个模型更适合夜间场景？如何理解置信度？批量检测有什么建议？
          </div>
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            :class="['chat-message', msg.role]"
          >
            <span class="msg-role">{{ msg.role === 'user' ? '你' : 'AI' }}</span>
            <div class="msg-content">{{ msg.content }}</div>
          </div>
          <div v-if="chatLoading" class="chat-message assistant">
            <span class="msg-role">AI</span>
            <div class="msg-content typing">思考中...</div>
          </div>
        </div>
        <div class="chat-input-row">
          <textarea
            v-model="inputMessage"
            placeholder="输入消息..."
            class="chat-input"
            rows="2"
            @keydown.enter.exact.prevent="sendMessage"
          />
          <button
            type="button"
            class="btn btn-primary send-btn"
            :disabled="chatLoading || !inputMessage.trim()"
            @click="sendMessage"
          >
            发送
          </button>
        </div>
        <div v-if="chatError" class="error-message">{{ chatError }}</div>
      </section>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, nextTick } from 'vue'
import api from '../services/api'

export default {
  name: 'AiAssistantView',
  setup() {
    const aiEnabled = ref(false)
    const reportLoading = ref(false)
    const reportContent = ref('')
    const reportError = ref('')
    const summarizeText = ref('')
    const summarizeStyle = ref('brief')
    const summarizing = ref(false)
    const summaryResult = ref('')
    const messages = ref([])
    const inputMessage = ref('')
    const chatLoading = ref(false)
    const chatError = ref('')
    const chatMessagesRef = ref(null)

    const checkStatus = async () => {
      try {
        const res = await api.get('/ai/status')
        aiEnabled.value = res.data?.enabled === true
      } catch {
        aiEnabled.value = false
      }
    }

    const generateReport = async () => {
      reportError.value = ''
      reportContent.value = ''
      reportLoading.value = true
      try {
        const res = await api.post('/ai/detection-report', {})
        reportContent.value = res.data?.report ?? ''
      } catch (err) {
        reportError.value = err.response?.data || err.message || '生成失败'
      } finally {
        reportLoading.value = false
      }
    }

    const doSummarize = async () => {
      const text = summarizeText.value?.trim()
      if (!text) return
      summarizing.value = true
      summaryResult.value = ''
      try {
        const res = await api.post('/ai/summarize', { text, style: summarizeStyle.value })
        summaryResult.value = res.data?.summary ?? ''
      } catch (err) {
        summaryResult.value = '总结失败：' + (err.response?.data || err.message || '未知错误')
      } finally {
        summarizing.value = false
      }
    }

    const sendMessage = async () => {
      const content = inputMessage.value?.trim()
      if (!content || chatLoading.value) return
      messages.value.push({ role: 'user', content })
      inputMessage.value = ''
      chatError.value = ''
      chatLoading.value = true
      try {
        const apiMessages = messages.value.map(m => ({ role: m.role, content: m.content }))
        const res = await api.post('/ai/chat', {
          messages: apiMessages,
          systemPrompt: '你是多光谱检测系统的智能助手，帮助用户理解检测结果、模型和使用方法。回答简洁专业。'
        })
        const reply = res.data?.content ?? ''
        messages.value.push({ role: 'assistant', content: reply })
        await nextTick()
        if (chatMessagesRef.value) {
          chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
        }
      } catch (err) {
        chatError.value = err.response?.data || err.message || '请求失败'
        messages.value.push({
          role: 'assistant',
          content: '抱歉，当前无法回复：' + (err.response?.data || err.message || '网络错误')
        })
      } finally {
        chatLoading.value = false
      }
    }

    onMounted(() => {
      checkStatus()
    })

    return {
      aiEnabled,
      reportLoading,
      reportContent,
      reportError,
      summarizeText,
      summarizeStyle,
      summarizing,
      summaryResult,
      messages,
      inputMessage,
      chatLoading,
      chatError,
      chatMessagesRef,
      generateReport,
      doSummarize,
      sendMessage
    }
  }
}
</script>

<style scoped>
.ai-container {
  max-width: 900px;
  margin: 2rem auto;
  padding: 0 2rem;
}

.ai-container h2 {
  color: #e5e7eb;
  margin-bottom: 0.5rem;
  text-align: center;
  font-size: 2rem;
  text-shadow: 0 0 10px rgba(0, 150, 255, 0.5);
}

.subtitle {
  text-align: center;
  color: #9ca3af;
  margin-bottom: 2rem;
}

.notice {
  padding: 1rem 1.25rem;
  border-radius: 8px;
  color: #e5e7eb;
}

.notice-warn {
  background: rgba(234, 179, 8, 0.15);
  border: 1px solid rgba(234, 179, 8, 0.4);
}

.notice code {
  background: rgba(0, 0, 0, 0.3);
  padding: 0.2rem 0.4rem;
  border-radius: 4px;
  font-size: 0.9em;
}

.ai-layout {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.report-section,
.summarize-section,
.chat-section {
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(0, 150, 255, 0.3);
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.report-section h3,
.summarize-section h3,
.chat-section h3 {
  color: #60a5fa;
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
}

.section-desc {
  color: #9ca3af;
  font-size: 0.875rem;
  margin: 0 0 1rem 0;
}

.report-section .btn {
  margin-bottom: 1rem;
}

.report-section .error-message {
  margin-top: 0.5rem;
}

.summarize-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid rgba(75, 85, 99, 0.6);
  border-radius: 8px;
  background: rgba(15, 20, 25, 0.8);
  color: #e5e7eb;
  font-size: 0.95rem;
  resize: vertical;
  margin-bottom: 0.75rem;
}

.summarize-input::placeholder {
  color: #6b7280;
}

.summarize-actions {
  display: flex;
  gap: 0.75rem;
  align-items: center;
  margin-bottom: 1rem;
}

.style-select {
  padding: 0.5rem 0.75rem;
  border-radius: 6px;
  border: 1px solid rgba(75, 85, 99, 0.6);
  background: rgba(15, 20, 25, 0.8);
  color: #e5e7eb;
  font-size: 0.9rem;
}

.summary-result {
  margin-top: 1rem;
  padding: 1rem;
  background: rgba(0, 150, 255, 0.08);
  border-radius: 8px;
  border-left: 4px solid rgba(0, 150, 255, 0.6);
}

.summary-result h4 {
  color: #93c5fd;
  margin: 0 0 0.5rem 0;
  font-size: 0.95rem;
}

.summary-content {
  color: #d1d5db;
  white-space: pre-wrap;
  line-height: 1.5;
}

.chat-messages {
  min-height: 280px;
  max-height: 400px;
  overflow-y: auto;
  padding: 1rem;
  background: rgba(15, 20, 25, 0.6);
  border-radius: 8px;
  margin-bottom: 1rem;
}

.chat-placeholder {
  color: #6b7280;
  text-align: center;
  padding: 2rem;
}

.chat-message {
  margin-bottom: 1rem;
}

.chat-message .msg-role {
  font-size: 0.8rem;
  font-weight: 600;
  color: #9ca3af;
  display: block;
  margin-bottom: 0.25rem;
}

.chat-message.user .msg-role {
  color: #60a5fa;
}

.chat-message .msg-content {
  color: #e5e7eb;
  padding: 0.6rem 0.75rem;
  border-radius: 8px;
  line-height: 1.5;
}

.chat-message.user .msg-content {
  background: rgba(59, 130, 246, 0.2);
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.chat-message.assistant .msg-content {
  background: rgba(75, 85, 99, 0.3);
  border: 1px solid rgba(75, 85, 99, 0.4);
}

.msg-content.typing {
  color: #9ca3af;
}

.chat-input-row {
  display: flex;
  gap: 0.75rem;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  padding: 0.75rem;
  border: 1px solid rgba(75, 85, 99, 0.6);
  border-radius: 8px;
  background: rgba(15, 20, 25, 0.8);
  color: #e5e7eb;
  font-size: 0.95rem;
  resize: none;
  font-family: inherit;
}

.chat-input::placeholder {
  color: #6b7280;
}

.send-btn {
  flex-shrink: 0;
}

.chat-section .error-message {
  margin-top: 0.75rem;
  color: #f87171;
  font-size: 0.9rem;
}
</style>
