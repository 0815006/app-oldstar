<template>
  <div class="user-bar">
    <el-popover
      v-model="popVisible"
      placement="top-start"
      width="236"
      trigger="click"
      popper-class="user-popover"
    >
      <!-- 左下角上方的小弹窗：输入 7 位工号切换 -->
      <div class="user-pop">
        <div class="pop-title">切换用户</div>
        <el-input
          v-model="inputUserId"
          placeholder="输入7位工号"
          prefix-icon="el-icon-user"
          clearable
          size="small"
          maxlength="7"
          class="pop-input"
          @keyup.enter.native="handleSwitchById"
        />
        <div v-if="preview" class="pop-preview" :class="preview.notFound ? 'notfound' : ''">
          <template v-if="preview.notFound">
            用户表中无此工号，切换后仅显示工号
          </template>
          <template v-else>
            <span class="preview-name">{{ preview.username || '-' }}</span>
            <span class="preview-dept">{{ preview.department || '-' }}</span>
          </template>
        </div>
        <el-button size="mini" type="primary" class="pop-btn" @click="handleSwitchById">切 换</el-button>
      </div>

      <!-- 参考元素：左下角个人信息栏位 -->
      <template slot="reference">
        <div v-if="currentUser" class="user-info">
          <span class="user-name" :class="{ placeholder: !currentUser.username }">{{ currentUser.username || '-' }}</span>
          <span class="user-dept" :class="{ placeholder: !currentUser.department }">{{ currentUser.department || '-' }}</span>
        </div>
        <span v-else class="user-empty">未选择用户，点击设置</span>
        <span class="user-id">{{ currentUser ? currentUser.userId : '工号' }}</span>
      </template>
    </el-popover>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { getSysUser } from '@/api/user'

export default {
  name: 'UserBar',
  data() {
    return {
      popVisible: false,
      inputUserId: '',
      preview: null,
      previewTimer: null
    }
  },
  computed: {
    ...mapState({
      currentUser: state => state.user.currentUser
    })
  },
  watch: {
    inputUserId(val) {
      // 输入 7 位工号后自动预览查询，带出姓名/部门
      if (this.previewTimer) clearTimeout(this.previewTimer)
      const id = (val || '').trim()
      if (!id) {
        this.preview = null
        return
      }
      this.previewTimer = setTimeout(() => this.queryPreview(id), 300)
    },
    popVisible(visible) {
      if (visible) {
        // 打开时回填当前工号
        this.inputUserId = this.currentUser ? this.currentUser.userId : ''
        this.preview = null
      }
    }
  },
  methods: {
    // 预览查询：带出姓名/部门；无此人时提示切换后仅显示工号
    queryPreview(id) {
      return getSysUser(id)
        .then(res => {
          const u = res.data
          if (u && u.userId) {
            this.preview = { username: u.username || '', department: u.department || '', notFound: false }
          } else {
            this.preview = { notFound: true }
          }
        })
        .catch(() => {
          this.preview = null
        })
    },
    handleSwitchById() {
      const id = this.inputUserId.trim()
      if (!id) {
        this.$message.warning('请输入7位工号')
        return
      }
      this.$store.dispatch('user/SwitchUser', id).then(user => {
        this.popVisible = false
        this.preview = null
        if (user && user.username) {
          this.$message.success(`已切换为 ${user.username}（${user.userId}）`)
        } else {
          this.$message.success(`已切换为工号 ${user.userId}（用户表中无此人）`)
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.user-bar {
  padding: 10px 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 44px;
  background: #fff;
  cursor: pointer;

  .user-info {
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .user-name {
      font-size: 13px;
      font-weight: 600;
      color: #303133;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .user-dept {
      font-size: 12px;
      color: #909399;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .placeholder {
      color: #c0c4cc;
    }
  }

  .user-id {
    font-size: 12px;
    color: #409eff;
    white-space: nowrap;
    flex-shrink: 0;
    margin-left: 8px;
  }

  .user-empty {
    font-size: 12px;
    color: #409eff;
  }
}
</style>

<style lang="scss">
// 弹窗内容（非 scoped，作用于 popper 挂到 body 的部分）
.user-popover {
  .user-pop {
    .pop-title {
      font-size: 13px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }

    .pop-input {
      margin-bottom: 8px;
    }

    .pop-preview {
      font-size: 12px;
      color: #606266;
      margin-bottom: 8px;
      line-height: 1.4;

      .preview-name {
        font-weight: 600;
        margin-right: 8px;
      }

      .preview-dept {
        color: #909399;
      }

      &.notfound {
        color: #e6a23c;
      }
    }

    .pop-btn {
      width: 100%;
    }
  }
}
</style>
