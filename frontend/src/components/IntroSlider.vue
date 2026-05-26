<script setup>
import { ref, onMounted } from 'vue'

const show = ref(false)
const current = ref(0)

const slides = [
  {
    title: 'Finde deinen Platz in der Sonne',
    desc: 'Sonnenschein zeigt dir in Echtzeit, welche Lokale mit Außenbereich gerade in der Sonne liegen.',
    bg: '#FFF3E0', icon: 'wb_sunny'
  },
  {
    title: 'Schatten folgt der Sonne',
    desc: 'Passe die Uhrzeit mit dem Slider unten an und sieh, wann ein Lokal in der Sonne oder im Schatten liegt.',
    bg: '#E8F5E9', icon: 'schedule'
  },
  {
    title: 'Was bedeuten die Farben?',
    desc: 'Orange/gelb = in der Sonne, dunkelblau = im Schatten, grau = kein Außenbereich verfügbar.',
    bg: '#EDE7F6', icon: 'palette'
  },
  {
    title: 'Hilf der Community',
    desc: 'Fehlt ein Außenbereich? Wähle ein Lokal und tippe auf "Außenbereich einzeichnen"',
    bg: '#E3F2FD', icon: 'group'
  }
]

onMounted(() => {
  if (!localStorage.getItem('introSeen')) show.value = true
})

const next = () => {
  if (current.value < slides.length - 1) {
    current.value++
  } else {
    close()
  }
}

const close = () => {
  localStorage.setItem('introSeen', 'true')
  show.value = false
}

const open = () => {
  current.value = 0
  show.value = true
}

defineExpose({ open })
</script>

<template>
  <Transition name="fade">
    <div v-if="show" class="intro-backdrop" @click.self="close">
      <div class="intro-card">

        <div class="intro-visual" :style="{ background: slides[current].bg }">
          <span class="material-symbols-rounded intro-icon">{{ slides[current].icon }}</span>
        </div>

        <div class="intro-body">
          <div class="intro-dots">
            <div
                v-for="(_, i) in slides"
                :key="i"
                class="dot"
                :class="{ active: i === current }"
                @click="current = i"
            />
          </div>

          <h2 class="intro-title">{{ slides[current].title }}</h2>
          <p class="intro-desc">{{ slides[current].desc }}</p>

          <button class="btn-confirm" @click="next">
            {{ current === slides.length - 1 ? 'Los geht\'s' : 'Weiter' }}
            <span class="material-symbols-rounded">
              {{ current === slides.length - 1 ? 'check' : 'arrow_forward' }}
            </span>
          </button>

          <button v-if="current < slides.length - 1" class="btn-skip" @click="close">
            Überspringen
          </button>
        </div>

      </div>
    </div>
  </Transition>
</template>

<style scoped>
.intro-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
}

.intro-card {
  background: #ffffff;
  border-radius: 1.5rem;
  width: 100%;
  max-width: 400px;
  overflow: hidden;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.2);
}

.intro-visual {
  width: 100%;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.intro-icon {
  font-size: 80px;
  color: #FF6D00;
  opacity: 0.85;
}

.intro-body {
  padding: 1.5rem 1.75rem 1.25rem;
}

.intro-dots {
  display: flex;
  gap: 6px;
  justify-content: center;
  margin-bottom: 1.25rem;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #d0d0d0;
  cursor: pointer;
  transition: all 0.2s;
}

.dot.active {
  width: 20px;
  border-radius: 3px;
  background: #FF6D00;
}

.intro-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 0.5rem;
}

.intro-desc {
  font-size: 0.9rem;
  color: #515151;
  line-height: 1.6;
  margin: 0 0 1.25rem;
}

.btn-confirm {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 11px;
  background: #FF6D00;
  color: #fff;
  border: none;
  border-radius: 0.5rem;
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  width: 100%;
}

.btn-confirm:hover { background: #e06200; }

.btn-skip {
  display: block;
  padding: 9px;
  background: none;
  border: none;
  color: #888;
  font-size: 0.85rem;
  cursor: pointer;
  margin-top: 6px;
  width: 100%;
  text-align: center;
}

.btn-skip:hover { color: #333; }

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 767px) {
  .intro-backdrop {
    align-items: flex-end;
    padding: 0;
  }
  .intro-card {
    max-width: 100%;
    border-radius: 1.5rem 1.5rem 0 0;
  }
  .intro-visual {
    height: 220px;
  }
}
</style>