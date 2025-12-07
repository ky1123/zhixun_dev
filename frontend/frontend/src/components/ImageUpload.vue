<template>
  <div class="image-upload">
    <div v-if="imageUrl" class="image-preview">
      <img :src="imageUrl" alt="预览图片" />
      <button @click="removeImage" class="remove-btn">×</button>
    </div>
    <div v-else class="upload-area" @click="triggerFileInput">
      <div class="upload-placeholder">
        <span class="upload-icon">📁</span>
        <p>点击上传图片</p>
        <p class="upload-hint">支持 JPG、PNG 格式</p>
      </div>
      <input 
        ref="fileInput" 
        type="file" 
        accept="image/*" 
        @change="handleFileChange" 
        class="file-input"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const fileInput = ref(null)
const localImageUrl = ref('')

const imageUrl = computed(() => {
  return localImageUrl.value || props.modelValue
})

const triggerFileInput = () => {
  fileInput.value.click()
}

const handleFileChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    // 验证文件类型
    if (!file.type.startsWith('image/')) {
      alert('请选择图片文件')
      return
    }
    
    // 验证文件大小 (最大5MB)
    if (file.size > 5 * 1024 * 1024) {
      alert('图片大小不能超过5MB')
      return
    }
    
    // 生成预览URL
    localImageUrl.value = URL.createObjectURL(file)
    emit('update:modelValue', file)
  }
}

const removeImage = () => {
  localImageUrl.value = ''
  emit('update:modelValue', '')
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}
</script>

<style scoped>
.image-upload {
  width: 100%;
}

.image-preview {
  position: relative;
  display: inline-block;
}

.image-preview img {
  max-width: 100%;
  max-height: 200px;
  border-radius: 8px;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: -10px;
  right: -10px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e74c3c;
  color: white;
  border: none;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-area {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-area:hover {
  border-color: #667eea;
}

.upload-placeholder {
  color: #666;
}

.upload-icon {
  font-size: 48px;
}

.upload-hint {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.file-input {
  display: none;
}
</style>
