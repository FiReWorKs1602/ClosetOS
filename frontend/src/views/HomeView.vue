
<template>
  <main>
    <div class="closet-container">
      <div class="logo-container">
        <img src="@/assets/logo.svg" alt="Logo" class="logo" />
        <div class="logo-text-container">
          <h1 class="logo-text">ClosetOS</h1>
          <span class="logo-subtext">DIGITAL WARDROBE</span>
        </div>
      </div>
      <hr>
      <div class="closet-content">
        <div class="search-container">
          <input type="text" placeholder="Search clothes..." class="search-bar" />
        </div>
        <div class="categories">
          <!-- <button class="category-button">All</button>
          <button class="category-button">Tops</button>
          <button class="category-button">Bottoms</button>
          <button class="category-button">Shoes</button>
          <button class="category-button">Accessories</button> -->
          <button
            v-for="category in categories"
            :key="category"
            class="category-button"
            :class ="{ active: selectedClothes === category }"
            @click="selectedClothes = category"
          >
            {{ category }}
          </button>
        </div>
        <div class="clothes-list">
          <div v-for="clothe in clothesList" :key="clothe.id" class = "clothe-card" draggable = 'true' @dragstart="handleDragStart($event, clothe)" > 
            <img 
              v-if="clothe.imageUrl" 
              :src="getImageUrl(clothe.imageUrl)" 
              :alt="clothe.name"
              class="clothe-img"
              draggable = 'false'
            />
          </div>
        </div>
        <button class="plus-icon-container" @click="triggerFileInput">
          <input ref="fileInput" type="file" accept="image/*" style="display: none" @change="handleFileUpload" >
          <img src="@/assets/icons/plus.svg" alt="Pluss" class="plus-icon" />
        </button>
      </div>
    </div>
    <div class="display-container">
      <p>Today's Look</p>
      <div 
        ref="canvasRef"
        class="todays-look"
        @dragover.prevent
        @drop="handleDrop"
        @mousemove="handleCanvasMouseMove"
        @mouseup="handleCanvasMouseUp"
        @mouseleave="handleCanvasMouseUp"
        >
        <!-- display the selected clothes  -->
        <div v-for="item in placedItems" :key="item.instanceId" class="placed-clothe-card" :style="{
          left: `${item.x}px`,
          top: `${item.y}px`,
          transform: `scale(${item.scale})`
        }" @mousedown="startInternalMove($event, item)" @wheel.prevent="handleItemWheel($event, item)">
          <img :src="getImageUrl(item.imageUrl)" :alt="item.name" class="clothe-img" draggable="false" />
        </div> 
        <button class="basket-icon-container">
          <img src="@/assets/icons/basket.svg" alt="Basket" class="basket-icon" />
        </button>
      </div>  
    </div>
    
  </main> 
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
const selectedClothes = ref('All')
// initiating page
const categories = ['All', 'Tops', 'Bottoms', 'Shoes', 'Accessories']

interface Clothes {
  id: number;
  name: string;
  color: string;
  size: string;       // Added to match Java
  category: string;   // Added to match Java
  imageUrl: string;
  equipped: boolean;  // Added to match Java (see note below)
}

interface PlacedClothes extends Clothes {
  instanceId: string
  x: number
  y: number
  scale: number
}

const clothesList = ref<Clothes[]>([]);
const placedItems = ref<PlacedClothes[]>([])
const canvasRef = ref<HTMLDivElement | null>(null)

function handleDragStart(event: DragEvent, clothe: Clothes) {
  if (event.dataTransfer) {
    event.dataTransfer.setData('application/json', JSON.stringify(clothe))
    event.dataTransfer.effectAllowed = 'copy'
  }
}

function handleDrop(event: DragEvent) {
  event.preventDefault()
  if (!canvasRef.value || !event.dataTransfer) return

  const data = event.dataTransfer.getData('application/json')
  if (!data) return

  const clothe: Clothes = JSON.parse(data)
  const rect = canvasRef.value.getBoundingClientRect()

  // Center the dropped card (width: 120px, height: 170px) on cursor
  const dropX = event.clientX - rect.left - 60
  const dropY = event.clientY - rect.top - 85

  placedItems.value.push({
    ...clothe,
    instanceId: `${clothe.id}-${Date.now()}`,
    x: Math.max(0, Math.min(dropX, rect.width - 120)),
    y: Math.max(0, Math.min(dropY, rect.height - 170)),
    scale: 1 // Default scale
  })
}

// Moving items already inside Today's Look
const movingItem = ref<PlacedClothes | null>(null)
const mouseOffset = { x: 0, y: 0 }

function startInternalMove(event: MouseEvent, item: PlacedClothes) {
  movingItem.value = item
  mouseOffset.x = event.clientX - item.x
  mouseOffset.y = event.clientY - item.y
}

function handleCanvasMouseMove(event: MouseEvent) {
  if (!movingItem.value || !canvasRef.value) return

  const rect = canvasRef.value.getBoundingClientRect()
  const newX = event.clientX - mouseOffset.x
  const newY = event.clientY - mouseOffset.y

  // Constrain coordinates within the todays-look container boundaries
  movingItem.value.x = Math.max(0, Math.min(newX, rect.width - 120))
  movingItem.value.y = Math.max(0, Math.min(newY, rect.height - 170))
}

function handleCanvasMouseUp() {
  movingItem.value = null
}

function handleItemWheel(event: WheelEvent, item: PlacedClothes) {
  const zoomFactor = event.deltaY < 0 ? 0.05 : -0.05
  // Clamp scale between 0.4x and 3.0x
  item.scale = Math.min(Math.max(0.4, item.scale + zoomFactor), 3.0)
}

async function fetchClothes() {
  try {
    const res = await axios.get<Clothes[]>('http://localhost:8080/api/clothes')
    clothesList.value = res.data
  } catch (err) {
    console.error('Failed to load clothes:', err)
  }
}

onMounted(
  () => {fetchClothes()}
)

function getImageUrl(url: string | null) {
  if (!url) return ''
  // If it already contains http://, return as is; otherwise prepend backend base URL
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  return `http://localhost:8080${url}`
}

// add clothes open file manager
const fileInput = ref<HTMLInputElement | null>(null)
const previewUrl = ref<string | null>(null)
const isUploading = ref(false)

function triggerFileInput() {
  fileInput.value?.click()
}

async function handleFileUpload(event: Event) { 
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    // Generate preview URL
    previewUrl.value = URL.createObjectURL(file)

    // You now have the File object ready for upload (e.g., FormData)
    console.log('Selected file:', file)

    const formData = new FormData()
    formData.append('file', file)

    try {
      isUploading.value = true

      // 3. Send POST request via Axios
      const response = await axios.post('http://localhost:8080/api/clothes', formData)

      console.log('Upload successful:', response.data)
      await fetchClothes()
    } catch (error) {
      if (axios.isAxiosError(error)) {
        console.error('Upload failed with status:', error.response?.status, error.response?.data)
      } else {
        console.error('Unexpected error:', error)
      }
    } finally {
      isUploading.value = false
    }
    
  }
}
</script>

<style scoped>
main {
  background-color: #e9e6e4;
  display: flex;
  gap: 5px;
  width: 100%;
  height: 100%;
}

.closet-container {
  width: 30%;
  background-color: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  position: relative;
}

/* Update display-container to use flex column */
.display-container {
  flex: 1;
  padding: 10px;
  background-color: #fff;
  border-radius: 10px;
  position: relative;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  margin: 10px;
  display: flex;
  flex-direction: column;
}

/* Missing: canvas container dimensions & relative anchor */
.todays-look {
  flex: 1;
  position: relative;
  width: 100%;
  min-height: 400px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  overflow: hidden;
}

/* Missing: absolute positioning and sizing for dropped items */
.placed-clothe-card {
  position: absolute;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 170px;
  width: 120px;
  border: 1px solid rgba(0, 0, 0, 0.2);
  border-radius: 6px;
  background-color: rgba(255, 255, 255, 0.85);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.12);
  cursor: grab;
  user-select: none;
  z-index: 5;
}

.placed-clothe-card:active {
  cursor: grabbing;
}

.logo-container {
  display: flex;
  margin: 10px;
}

.logo-text{
  margin: 0px;
  font-size: 24px;
}

.logo-subtext{
  font-size: 12px;
  color: #707070;
}

.closet-content {
  padding: 10px;
}

.search-container {
  display: flex;
  justify-content: center;
  margin: 10px;
}

.search-bar {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.categories {
  display: flex;
  gap: 10px;
  margin: 10px;
  justify-content: left;
  overflow-x: auto;
}

.cargories::-webkit-scrollbar {
  display: none; 
}

.category-button {
  padding: 6px 16px;
  border: 1px solid #ccc;
  border-radius: 20px;
  background-color: #fff;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.category-button:hover {
  background-color: #f0f0f0;
}

.category-button.active{
  background-color: #b9b3ff;
  color: #fff;
}

.clothes-list{
  display: flex;
  flex-wrap: wrap;
  padding: 20px;
  gap: 20px;
}

.clothe-card{
  display: flex;
  justify-content: center;
  align-items: center;
  height: 170px;
  width: 120px;
  border: 1px solid rgba(0, 0, 0, 0.3);
  border-radius: 5px;
  backdrop-filter: blur(14px);
  background-color: rgba(255, 255, 255, 0.2);
}

.clothe-img{
  height: 90%;
  width: 80%;
}

.basket-icon-container {
  position: absolute; 
  bottom: 20px;       
  left: 20px;         
  z-index: 10;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 50px;
  width: 50px;
  border-radius: 50px;
  border: none;
  cursor: pointer;
  background-color: #fff;
  box-shadow:  5px 5px 5px rgb(206, 204, 204);
}

.basket-icon-container:hover{
  background-color: #fff;
  height: 60px;
  width: 60px;
  box-shadow:  5px 5px 5px rgb(206, 204, 204), 0px 6px 5px rgb(206, 204, 204);
  transition: all 0.3s ease;
}

.basket-icon {
  height: 30px;
  width: 30px;
}

.basket-icon-container:hover .basket-icon {
  height: 40px;
  width: 40px;
  transition: all 0.3s ease;
}

.plus-icon-container {
  position: absolute; /* <-- ADD THIS */
  bottom: 20px;       /* <-- ADD THIS */
  left: 20px;         /* <-- ADD THIS (Change to right: 20px for bottom-right) */
  z-index: 10;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 50px;
  width: 50px;
  border-radius: 50px;
  border: none;
  cursor: pointer;
  background-color: #fff;
  box-shadow:  5px 5px 5px rgb(206, 204, 204);
}

.plus-icon-container:hover{
  background-color: #fff;
  height: 60px;
  width: 60px;
  box-shadow:  5px 5px 5px rgb(206, 204, 204), 0px 6px 5px rgb(206, 204, 204);
  transition: all 0.3s ease;
}

.plus-icon {
  height: 30px;
  width: 30px;
}

.plus-icon-container:hover .basket-icon {
  height: 40px;
  width: 40px;
  transition: all 0.3s ease;
}



</style>
