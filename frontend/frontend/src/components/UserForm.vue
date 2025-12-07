<template>
  <div class="modal-overlay" @click.self="$emit('cancel')">
    <div class="modal-content">
      <div class="modal-header">
        <h2>{{ user ? '编辑用户' : '添加用户' }}</h2>
        <button @click="$emit('cancel')" class="close-btn">×</button>
      </div>

      <form @submit.prevent="handleSubmit" class="user-form">
        <div class="form-group">
          <label for="name">用户名 *</label>
          <input
            id="name"
            v-model="form.name"
            type="text"
            required
            placeholder="请输入用户名"
            class="form-input"
            :readonly="user ? true : false"
          />
          <p v-if="user" class="form-help">用户名不可修改</p>
        </div>

        <div class="form-group">
          <label for="phoneNumber">手机号 *</label>
          <input
            id="phoneNumber"
            v-model="form.phoneNumber"
            type="tel"
            required
            placeholder="请输入手机号"
            class="form-input"
            pattern="[0-9]{11}"
            maxlength="11"
          />
        </div>

        <div class="form-group">
          <label for="password">{{ user ? '新密码' : '密码' }}{{ user ? '' : ' *' }}</label>
          <input
            id="password"
            v-model="form.password"
            type="password"
            :required="!user"
            placeholder="请输入密码"
            class="form-input"
            minlength="6"
          />
        </div>

        <div class="form-group">
          <label for="otherContact">其他联系方式(可选)</label>
          <input
            id="otherContact"
            v-model="form.otherContact"
            type="text"
            placeholder="请输入其他联系方式"
            class="form-input"
          />
        </div>

        <div class="form-actions">
          <button
            type="button"
            @click="$emit('cancel')"
            class="btn btn-cancel"
          >
            取消
          </button>
          <button
            type="submit"
            :disabled="!isFormValid"
            class="btn btn-submit"
          >
            {{ user ? '更新' : '创建' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { ref, watch, computed } from 'vue'

export default {
  name: 'UserForm',
  props: {
    user: {
      type: Object,
      default: null
    }
  },
  emits: ['save', 'cancel'],
  setup(props, { emit }) {
    const form = ref({
      name: '',
      username: '',
      password: '',
      otherContact: ''
    })

    // 如果是编辑模式，填充表单数据
    watch(() => props.user, (newUser) => {
      if (newUser) {
        form.value = {
          name: newUser.name,
          username: newUser.username,
          password: '',
          otherContact: newUser.otherContact || ''
        }
      } else {
        form.value = {
          name: '',
          username: '',
          password: '',
          otherContact: ''
        }
      }
    }, { immediate: true })

    const isFormValid = computed(() => {
      // 编辑模式下密码可选
      if (props.user) {
        return form.value.name.trim() && form.value.username.trim()
      }
      // 创建模式下密码必填
      return form.value.name.trim() && form.value.username.trim() && form.value.password.trim()
    })

    const handleSubmit = () => {
      if (isFormValid.value) {
        const userData = {
          ...form.value
        }

        if (props.user) {
          userData.id = props.user.id
        }

        emit('save', userData)
      }
    }

    return {
      form,
      isFormValid,
      handleSubmit
    }
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 12px;
  padding: 0;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #eaeaea;
}

.modal-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 1.5rem;
  font-weight: 600;
}

.close-btn {
  background: none;
  border: none;
  font-size: 2rem;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.close-btn:hover {
  color: #666;
  background: #f1f3f4;
}

.user-form {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #2c3e50;
  font-size: 0.95rem;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dadce0;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.2);
}

.form-input:read-only {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.form-help {
  margin-top: 5px;
  font-size: 0.85rem;
  color: #666;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  margin-top: 2rem;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  transition: all 0.2s ease;
  min-width: 80px;
  text-align: center;
}

.btn-cancel {
  background: #f1f3f4;
  color: #5f6368;
}

.btn-cancel:hover {
  background: #e8eaed;
}

.btn-submit {
  background: #1976d2;
  color: white;
}

.btn-submit:hover:not(:disabled) {
  background: #1565c0;
  box-shadow: 0 2px 6px rgba(25, 118, 210, 0.3);
}

.btn-submit:disabled {
  background: #ccc;
  cursor: not-allowed;
}

@media (max-width: 480px) {
  .modal-content {
    margin: 20px;
  }
  
  .modal-header {
    padding: 1.2rem;
  }
  
  .user-form {
    padding: 1.2rem;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}
</style>