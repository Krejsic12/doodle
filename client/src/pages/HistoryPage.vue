<!-- Page for displaying the search history -->

<template>
  <MainLayout :show-history-link="false">
    <section class="history-page">
      <h1>Search history</h1>

      <p v-if="isLoading" role="status">Loading search history...</p>
      <p v-else-if="errorMessage" class="history-error" role="alert">
        {{ errorMessage }}
      </p>
      <p v-else-if="searchHistory.length === 0">No searches yet.</p>

      <ul v-else class="history-list">
        <li v-for="result in searchHistory" :key="result.id" class="history-item">
          <RouterLink
            class="history-query"
            :to="{ name: 'search', params: { resultId: result.id } }"
          >
            {{ result.query }}
          </RouterLink>
          <span>{{ itemCount(result) }} {{ itemCount(result) === 1 ? "item" : "items" }}</span>
          <time :datetime="result.searchedAt">{{ formatSearchedAt(result.searchedAt) }}</time>
        </li>
      </ul>
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import { getSearchHistory } from "../api/searchResultApi.js";
import MainLayout from "../layouts/MainLayout.vue";

const searchHistory = ref([]);
const isLoading = ref(true);
const errorMessage = ref("");

// Fetches the search history when the component is mounted
onMounted(async () => {
  try {
    searchHistory.value = await getSearchHistory();
  } catch (error) {
    console.error("Failed to load search history:", error);
    errorMessage.value = "Could not load search history. Please try again.";
  } finally {
    isLoading.value = false;
  }
});

// Returns the number of items in a search result
function itemCount(result) {
  return Array.isArray(result.items) ? result.items.length : 0;
}

// Formats the searchedAt timestamp into a human-readable string
function formatSearchedAt(searchedAt) {
  const date = new Date(searchedAt);
  return Number.isNaN(date.getTime()) ? searchedAt : date.toLocaleString();
}
</script>
