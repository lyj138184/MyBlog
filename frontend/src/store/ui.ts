import { defineStore } from "pinia";
import { ref } from "vue";

/**
 * UI 状态仓库：用于控制滚动行为与导航栏显隐。
 */
export const useUiStore = defineStore("ui", () => {
  const showToolbar = ref(true);
  const toolbarSolid = ref(false);

  const updateToolbar = (visible: boolean, solid: boolean) => {
    showToolbar.value = visible;
    toolbarSolid.value = solid;
  };

  return {
    showToolbar,
    toolbarSolid,
    updateToolbar,
  };
});
