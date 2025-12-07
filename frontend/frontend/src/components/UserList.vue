<template>
  <div class="user-list">
    <div v-if="users.length === 0" class="empty-state">
      暂无用户数据
    </div>

    <div v-else class="users-grid">
      <div
        v-for="user in users"
        :key="user.id"
        class="user-card card"
      >
        <div class="user-info">
          <h3 class="user-name">{{ user.name }}</h3>
          <p class="user-student-id">用户名: {{ user.name }}</p>
          <p class="user-contact">手机号: {{ user.phoneNumber }}</p>
          <p class="user-contact" v-if="user.otherContact">
            其他联系方式: {{ user.otherContact }}
          </p>
        </div>
        <div class="user-actions">
          <button
            @click="$emit('edit', user)"
            class="btn btn-edit"
          >
            编辑
          </button>
          <button
            @click="$emit('delete', user.id)"
            class="btn btn-delete"
          >
            删除
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'UserList',
  props: {
    users: {
      type: Array,
      required: true
    }
  },
  emits: ['edit', 'delete']
}
</script>

<style scoped>
.user-list {
  margin-top: 2rem;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  color: #666;
  font-size: 1.1rem;
}

.users-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.user-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: all 0.2s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  border: 1px solid #f1f3f4;
}

.user-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
}

.user-info {
  margin-bottom: 1rem;
}

.user-name {
  color: #2c3e50;
  margin-bottom: 0.5rem;
  font-size: 1.2rem;
  font-weight: 600;
}

.user-student-id, .user-contact {
  color: #5f6368;
  margin-bottom: 0.3rem;
  font-size: 0.9rem;
  word-break: break-all;
}

.user-actions {
  display: flex;
  gap: 0.5rem;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 500;
  transition: all 0.2s ease;
  flex: 1;
  text-align: center;
}

.btn-edit {
  background: #ff9800;
  color: white;
}

.btn-edit:hover {
  background: #f57c00;
  box-shadow: 0 2px 6px rgba(255, 152, 0, 0.3);
}

.btn-delete {
  background: #f44336;
  color: white;
}

.btn-delete:hover {
  background: #e53935;
  box-shadow: 0 2px 6px rgba(244, 67, 54, 0.3);
}

@media (max-width: 768px) {
  .users-grid {
    grid-template-columns: 1fr;
  }
  
  .user-card {
    padding: 1.2rem;
  }
}
</style>