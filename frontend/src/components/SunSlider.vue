<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue';  //nextTick waits for DOM to be reloaded
import { useShadeMapStore } from '@/stores/shadeMapStore.js';

const shadeMapStore = useShadeMapStore();
const showSlider = ref(false);
const mode = ref('time');

const trackRef = ref(null);
const scrollContainerRef = ref(null);

const MARKER_WIDTH = 80; //Single Source of Truth -> we need this in JS, so defining it in CSS would be more complicated

const timeMarkers = computed(() => {  //calculates time-markers
  const markers = [];
  for (let h = 0; h <= 24; h += 2) {
    markers.push({
      label: `${String(h).padStart(2, '0')}:00`,
      value: h * 60
    })
  }
  return markers;
})

const dateMarkers = computed(() => {  //creates months
  const months = ['Jan', 'Feb', 'Mär', 'Apr', 'Mai', 'Jun', 'Jul', 'Aug', 'Sep', 'Okt', 'Nov', 'Dez'];
  return months.map((label, i) => ({
    label,
    value: new Date(shadeMapStore.currentDate.getFullYear(), i, 1)  //creates new date for each month
  }))
});

const totalMinutes = computed(() => { //calculates current minutes -> needed for positioning the slider
  const d = shadeMapStore.currentDate;
  return d.getHours() * 60 + d.getMinutes();
})

const centerLabel = computed(() => {  //time display in the middle
  if (mode.value === 'time') {
    const d = shadeMapStore.currentDate;
    return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
  }
  return shadeMapStore.currentDate.toLocaleDateString('de-AT', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
});

const sidePadding = computed(() => {  //calculates padding left and right (necessary for scroll function, so that the first and last marker can be placed exactly in the middle. example: container 300px ->padding left 150px, padding right 150px)
  const container = scrollContainerRef.value;
  return container ? container.clientWidth / 2 : 150;
})

const contentWidth = computed(() => { //width of all markers put together
  const markers = mode.value === 'time' ? timeMarkers.value : dateMarkers.value;
  return markers.length * MARKER_WIDTH;
})

const trackWidth = computed(() => {
  return contentWidth.value + sidePadding.value * 2;
})

function getScrollPosition() {  //calculates where to scroll so that the current value is in the middle
  const container = scrollContainerRef.value;
  if (!container) return 0;

  const center = container.clientWidth / 2;

  if (mode.value === 'time') {
    const ratio = totalMinutes.value / 1439; //1439 minutes = 23:59h; zb 12h -> 720/1439 = 0.5 -> 50% of the track
    const x = sidePadding.value + ratio * contentWidth.value;
    return Math.max(0, x - center);
  } else {
    const month = shadeMapStore.currentDate.getMonth();
    const x = sidePadding.value + month * MARKER_WIDTH;
    return Math.max(0, x - center);
  }
}

//DRAGGING (scrolling vertically)
let isDragging = false;
let startX = 0;
let startScroll = 0;

function onPointerDown(e) {
  if (e.pointerType === 'mouse' && e.button !== 0) return; //nur linke Maustaste erlauben
  if (e.pointerType === 'touch') e.preventDefault();

  isDragging = true;
  startX = e.clientX; //save position

  const container = scrollContainerRef.value;
  if (!container) return;

  startScroll = container.scrollLeft; //save current scroll position
  container.setPointerCapture(e.pointerId); //Browser-Feature -> allows user to continue dragging while pointer is active, even outside of element;
}

//POINTER MOVE
function onPointerMove(e) { //activated during pointerMove(scrolling)
  if (!isDragging) return;

  const container = scrollContainerRef.value;
  if (!container) return;

  const dx = startX - e.clientX;  //calculate displacement
  const newScroll = startScroll + dx; //new scroll position
  container.scrollLeft = newScroll;
  updateFromScroll(newScroll);  //update Store
}

//END DRAGGING
function onPointerUp(e) {
  if (!isDragging) return;

  isDragging = false;
  const container = scrollContainerRef.value;

  if (container?.hasPointerCapture(e.pointerId)) {
    container.releasePointerCapture(e.pointerId);
  }
}

function onScroll(e) {
  updateFromScroll(e.target.scrollLeft);
}

function updateFromScroll(scrollLeft) { //translates scroll position -> time
  const container = scrollContainerRef.value;
  if (!container) return;

  const center = container.clientWidth / 2;
  const centerPosition = scrollLeft + center; //position of the orange line

  if (mode.value === 'time') {
    const relative = (centerPosition - sidePadding.value) / contentWidth.value;
    const clamped = Math.max(0, Math.min(1, relative));
    const newMinutes = Math.round(clamped * 1439);  //minutes of a day
    const h = Math.floor(newMinutes / 60);
    const m = newMinutes % 60;
    shadeMapStore.setTime(h, m);
  } else {
    const relative = centerPosition - sidePadding.value;
    const monthIndex = Math.round(relative / MARKER_WIDTH);
    const clampedMonth = Math.max(0, Math.min(11, monthIndex));
    const d = shadeMapStore.currentDate;
    shadeMapStore.setDate(
        d.getFullYear(),
        clampedMonth,
        d.getDate())
  }
}

//SWITCH BETWEEN MODES
function switchMode(newMode) {
  mode.value = newMode
  nextTick(() => {;
    const container = scrollContainerRef.value;
    if (container) {
      container.scrollLeft = getScrollPosition();
    }
  })
}

//SET INITIAL SCROLLING POSITION
async function setInitialScrollPosition(retries = 10) { //set scrolling position when component is loaded
  await nextTick(); //wait for DOM -> important, otherwise not correctly placed

  const container = scrollContainerRef.value;
  if (!container) return;

  if (container.clientWidth <= 0 && retries > 0) {
    setTimeout(() => setInitialScrollPosition(retries - 1), 50); //if with still 0 -> try again
    return;
  }

  container.scrollLeft = getScrollPosition();
}

onMounted(() => {
  setInitialScrollPosition();
})

//WATCHER
watch(showSlider, async (visible) => {
  if (!visible) return
  await setInitialScrollPosition();
})
</script>

<template>
  <button :class="['sun-toggle-btn', { 'slider-open': showSlider }]" @click="showSlider = !showSlider">
    <img
        src="@/assets/sunIcon.svg"
        alt="Sonnensymbol zum Ausklappen der verstellbaren Schattenanzeige."
    >
  </button>

  <div v-if="showSlider" class="sun-slider-container">
    <div class="slider-header">
      <button :class="['mode-btn', { active: mode === 'time' }]" @click="switchMode('time')">
        Uhrzeit
      </button>

      <span class="center-label">{{ centerLabel }}</span>

      <button :class="['mode-btn', { active: mode === 'date' }]" @click="switchMode('date')">
        Datum
      </button>
    </div>

    <div class="track-outer">
      <div class="center-line"></div>

      <div class="track-scroll-wrapper">
        <div
            ref="scrollContainerRef"
            class="track-scroll"
            @pointerdown="onPointerDown"
            @pointermove="onPointerMove"
            @pointerup="onPointerUp"
            @pointercancel="onPointerUp"
            @scroll="onScroll"
        >
          <div ref="trackRef" class="track-inner" :style="{ width: trackWidth + 'px' }">
            <div class="track-spacer" :style="{ width: sidePadding + 'px' }"></div>

            <div
                v-for="marker in (mode === 'time' ? timeMarkers : dateMarkers)"
                :key="marker.label"
                class="marker"
                :style="{ width: MARKER_WIDTH + 'px' }"
            >
              <div class="marker-tick"></div>
              <div class="marker-label">{{ marker.label }}</div>
            </div>

            <div class="track-spacer" :style="{ width: sidePadding + 'px' }"></div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sun-toggle-btn {
  position: absolute;
  bottom: 105px;
  right: 15px;
  width: 35px;
  height: 35px;
  border-radius: 50%;
  border: none;
  background: white;
  font-size: 1.2rem;
  cursor: pointer;
  z-index: 2;
  box-shadow: 0 2px 6px rgba(0,0,0,0.3);
  transition: bottom 0.3s ease;
}

.sun-toggle-btn.slider-open {
  bottom: calc(60px + 0.8rem + 2.5rem + 40px); /* Track-Höhe + Padding + Header + 20px Abstand */
}

.sun-slider-container {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 2;
  background: rgba(255, 255, 255, 0.85);
  border-radius: 12px 12px 0 0;
  padding: 0.8rem 0 1.5rem 0;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.15);
}

.slider-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1rem 0.8rem 1rem;
}

.mode-btn {
  padding: 0.3rem 0.8rem;
  border: 1px solid #FF6D00;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  font-size: 0.8rem;
}

.mode-btn.active {
  background: #FF6D00;
  color: white;
}

.center-label {
  font-weight: bold;
  font-size: 1.1rem;
}

.track-outer {
  position: relative;
  height: 60px;
  overflow: hidden;
}

.center-line {
  position: absolute;
  left: 50%;
  top: 0;
  bottom: 0;
  width: 2px;
  background: #FF6D00;
  z-index: 3;
  pointer-events: none;
}

.track-scroll-wrapper {
  position: relative;
  width: 100%;
  height: 60px;
  overflow: hidden;
}

.track-scroll {
  width: 100%;
  height: 100%;
  overflow-x: scroll;
  overflow-y: hidden;
  scrollbar-width: none;
  user-select: none;
  cursor: grab;
}

.track-scroll::-webkit-scrollbar {
  display: none;
}

.track-scroll:active,
.track-scroll.pointer-down {
  cursor: grabbing;
}

.track-inner {
  display: flex;
  height: 100%;
  align-items: flex-start;
  padding-top: 8px;
}

.track-spacer {
  flex-shrink: 0;
  height: 100%;
}

.marker {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.marker-tick {
  width: 1px;
  height: 12px;
  background: #999;
}

.marker-label {
  font-size: 0.65rem;
  color: #262626;
  margin-top: 4px;
  white-space: nowrap;
}

@media (min-width: 768px) {
  .sun-toggle-btn {

    right: 40px;
  }
}
</style>