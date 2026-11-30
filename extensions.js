import { api, labels } from './api.js';

const { ref, computed, watch, onMounted } = Vue;

export const calendar = {
  setup() {
    const now = new Date();
    const month = ref(now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0'));
    const days = ref([]);
    const loading = ref(false);
    const error = ref('');
    let request = 0;

    async function load() {
      const current = ++request;
      days.value = [];
      error.value = '';
      loading.value = false;
      if (!month.value) return;
      const [year, number] = month.value.split('-').map(Number);
      loading.value = true;
      try {
        const result = await api('/activities/calendar?year=' + year + '&month=' + number);
        if (current === request) days.value = result;
      } catch (e) {
        if (current === request) error.value = e.message;
      } finally {
        if (current === request) loading.value = false;
      }
    }

    const cells = computed(() => {
      if (!month.value) return [];
      const [year, number] = month.value.split('-').map(Number);
      const offset = (new Date(year, number - 1, 1).getDay() + 6) % 7;
      const count = new Date(year, number, 0).getDate();
      const index = new Map(days.value.map(day => [day.date, day.activities]));
      return Array.from({length: offset + count}, (_, i) => {
        const day = i - offset + 1;
        if (day < 1) return null;
        const date = month.value + '-' + String(day).padStart(2, '0');
        return {day, date, activities: index.get(date) || []};
      });
    });
    watch(month, load, {immediate: true});
    return {month, days, cells, loading, error, load};
  },
  template: `<section><h1>活动日历</h1>
    <label>选择月份 <input type="month" v-model="month"></label>
    <p role="status">{{error || (loading ? '正在加载…' : !month ? '请选择月份' : !days.length ? '本月暂无活动' : '')}}</p>
    <button v-if="error" @click="load">重试</button>
    <div v-if="month && !loading && !error" class="month-scroll"><div class="month-grid">
      <strong v-for="w in ['一','二','三','四','五','六','日']">周{{w}}</strong>
      <div v-for="(cell,i) in cells" :key="i" class="day"><template v-if="cell">
        <time :datetime="cell.date">{{cell.day}}</time>
        <router-link v-for="a in cell.activities" :key="a.id" :to="'/activity/'+a.id">{{a.title}}</router-link>
      </template></div>
    </div></div></section>`
};

export const historyView = {
  setup() {
    const items = ref([]);
    const busy = ref(false);
    const error = ref('');
    async function update(clear = false) {
      if (busy.value || (clear && !window.confirm('清空全部最近浏览记录？'))) return;
      busy.value = true;
      error.value = '';
      try {
        if (clear) await api('/users/me/history', 'DELETE');
        items.value = clear ? [] : await api('/users/me/history?limit=20');
      } catch (e) {
        error.value = e.message;
      } finally {
        busy.value = false;
      }
    }
    onMounted(() => update());
    return {items, busy, error, update, labels};
  },
  template: `<section><h1>最近浏览</h1>
    <button v-if="items.length" :disabled="busy" @click="update(true)">清空浏览记录</button>
    <p role="status">{{busy ? '正在处理…' : error}}</p><button v-if="error" @click="update()">重新加载</button>
    <p v-if="!busy && !error && !items.length">暂无浏览记录。 <router-link to="/">去浏览活动</router-link></p>
    <ol class="history-list"><li v-for="a in items" :key="a.id">
      <router-link :to="'/activity/'+a.id">{{a.title}}</router-link>
      <small>{{labels[a.status]}} · 浏览于 {{a.viewedAt}}</small></li></ol></section>`
};

function inlineAnswer(text) {
  return text.split(/(\*\*[^*\n]+\*\*|__[^_\n]+__)/g).map((part, index) =>
    index % 2 ? Vue.h('strong', part.slice(2, -2)) : part
  );
}

const formattedAnswer = {
  props: { text: { type: String, required: true } },
  render() {
    const blocks = [];
    let block;
    for (const line of this.text.split(/\r?\n/)) {
      if (!line.trim()) {
        block = undefined;
        continue;
      }
      const bullet = line.match(/^\s*(?:([-*+])|(\d+)[.)])\s+(.+)$/);
      const tag = bullet ? (bullet[2] ? 'ol' : 'ul') : 'p';
      if (!block || block.tag !== tag) {
        block = { tag, lines: [] };
        blocks.push(block);
      }
      block.lines.push(bullet ? bullet[3] : line.trim());
    }
    return Vue.h('div', { class: 'answer' }, blocks.map(({ tag, lines }) =>
      tag === 'p'
        ? Vue.h('p', inlineAnswer(lines.join('\n')))
        : Vue.h(tag, lines.map(line => Vue.h('li', inlineAnswer(line))))
    ));
  }
};

export const assistantView = {
  components: { formattedAnswer },
  setup() {
    const message = ref('');
    const question = ref('');
    const answer = ref('');
    const error = ref('');
    const busy = ref(false);
    async function ask() {
      if (!message.value.trim() || busy.value) return;
      busy.value = true;
      error.value = '';
      answer.value = '';
      question.value = message.value.trim();
      try {
        const result = await api('/agent/chat', 'POST', {message: question.value});
        answer.value = result.answer;
      } catch (e) {
        error.value = e.message;
      } finally {
        busy.value = false;
      }
    }
    return {message, question, answer, error, busy, ask};
  },
  template: `<section class="sheet"><h1>活动问答</h1><form @submit.prevent="ask">
    <label>你想了解哪些活动？<textarea v-model="message" rows="4" required placeholder="例如：最近有哪些文艺类活动？"></textarea></label>
    <button class="primary" :disabled="busy || !message.trim()">发送问题</button>
    </form><p role="status">{{busy ? '正在查询活动…' : error}}</p>
    <div v-if="answer"><h2>{{question}}</h2><formatted-answer :text="answer"/></div></section>`
};
