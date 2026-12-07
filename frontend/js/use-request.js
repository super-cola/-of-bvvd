import { ref } from "vue";

// Runs one API call and keeps its three states: the data, the error, loading.
export function useRequest(request, initialData = null) {
  const data = ref(initialData);
  const error = ref(null);
  const loading = ref(false);

  async function load(...args) {
    loading.value = true;
    error.value = null;
    try {
      data.value = await request(...args);
    } catch (caught) {
      error.value = caught;
    } finally {
      loading.value = false;
    }
  }

  return { data, error, loading, load };
}
