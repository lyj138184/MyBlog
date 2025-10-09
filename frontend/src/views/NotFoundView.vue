<template>
  <div class="not-found container">
    <div class="not-found__card card">
      <h1>404</h1>
      <p>抱歉，诗意的旅途暂时没有这页内容。</p>
      <RouterLink to="/" class="not-found__action">返回首页</RouterLink>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}

.not-found__card {
  padding: 48px;
  text-align: center;
}

.not-found__card h1 {
  margin: 0 0 16px;
  font-size: 4rem;
  color: var(--accent-color);
}

.not-found__card p {
  margin: 0 0 24px;
  color: var(--text-color-secondary);
}

.not-found__action {
  display: inline-block;
  padding: 10px 24px;
  border-radius: 999px;
  background: linear-gradient(135deg, var(--accent-color), var(--accent-color-light));
  color: white;
  transition: var(--transition-default);
}

.not-found__action:hover {
  transform: translateY(-2px);
}
</style>
