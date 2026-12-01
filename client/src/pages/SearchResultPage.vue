<!-- Search results page component, displays search results and allows exporting as JSON -->

<template>
  <MainLayout>
    <section class="search-results-page">
      <template v-if="isLoading">
        <p role="status">Loading search results...</p>
      </template>
      <p v-else-if="errorMessage" class="search-results-error" role="alert">
        {{ errorMessage }}
      </p>
      <template v-else-if="searchResult">
        <header class="search-results-header">
        <div class="search-results-title-row">
          <h1>{{ searchResult.query }}</h1>
          <button type="button" class="export-json-button" @click="exportAsJson">
            Export as JSON
          </button>
        </div>
        <p>
            {{ searchResultItems.length }}
            {{ searchResultItems.length === 1 ? "item" : "items" }}
            <time :datetime="searchResult.searchedAt">
              · {{ formatSearchedAt(searchResult.searchedAt) }}
            </time>
          </p>
        </header>

        <p v-if="searchResultItems.length === 0">No results found.</p>
        <ul v-else class="search-results-list">
          <li
            v-for="item in searchResultItems"
            :key="item.id"
            class="search-result-item"
          >
            <a class="search-result-title" :href="item.url" target="_blank" rel="noopener noreferrer">
              {{ item.title }}
            </a>
            <a class="search-result-url" :href="item.url" target="_blank" rel="noopener noreferrer">
              {{ item.url }}
            </a>
            <p v-if="item.siteName" class="search-result-site">{{ item.siteName }}</p>
            <p v-if="item.snippet" class="search-result-snippet">{{ item.snippet }}</p>
          </li>
        </ul>
      </template>
    </section>
  </MainLayout>
</template>

<script setup>
import { ref, watch } from "vue";
import { useRoute } from "vue-router";
import { getSearchResult } from "../api/searchResultApi.js";
import { getSearchResultItemsByResultId } from "../api/searchResultItemApi.js";
import MainLayout from "../layouts/MainLayout.vue";

const route = useRoute();
const searchResult = ref(null);
const searchResultItems = ref([]);
const isLoading = ref(true);
const errorMessage = ref("");
let currentRequest = 0;

// Watches for changes in the route parameter 'resultId' and fetches the corresponding search result and its items
watch(
  () => route.params.resultId,
  async (routeResultId) => {
    // Increment the current request ID to track the latest request
    const requestId = ++currentRequest;
    const resultId = Array.isArray(routeResultId) ? routeResultId[0] : routeResultId;

    searchResult.value = null;
    searchResultItems.value = [];
    errorMessage.value = "";

    if (!resultId) {
      errorMessage.value = "A search result ID was not provided.";
      isLoading.value = false;
      return;
    }

    isLoading.value = true;

    try {
      const result = await getSearchResult(resultId);
      // If the request ID has changed, it means a new request has been made, so we ignore this result
      if (requestId !== currentRequest) return;
      searchResult.value = result;
      searchResultItems.value = await getSearchResultItemsByResultId(resultId);
    } catch (error) {
      if (requestId !== currentRequest) return;
      console.error("Failed to load search results:", error);
      errorMessage.value = "Could not load search results. Please try again.";
    } finally {
      if (requestId === currentRequest) {
        isLoading.value = false;
      }
    }
  },
  { immediate: true },
);

// Formats the searchedAt timestamp into a human-readable string
function formatSearchedAt(searchedAt) {
  const date = new Date(searchedAt);
  return Number.isNaN(date.getTime()) ? searchedAt : date.toLocaleString();
}

// Exports the current search result and its items as a JSON file
function exportAsJson() {
  const exportData = {
    result: searchResult.value,
    items: searchResultItems.value,
  };
  // Create a JSON string from the export data with indentation for readability
  const json = JSON.stringify(exportData, null, 2);
  // Create a Blob from the JSON string
  const blob = new Blob([json], { type: "application/json" });
  // Create a temporary URL for the Blob to facilitate downloading
  const downloadUrl = URL.createObjectURL(blob);
  // Create a temporary anchor element to trigger the download
  const link = document.createElement("a");
  // Generate a safe filename by replacing spaces and invalid characters
  const filename = searchResult.value.query
    .trim()
    .replace(/\s+/g, "_")
    .replace(/[<>:"/\\|?*\u0000-\u001f]/g, "_");

  // Set the href and download attributes of the anchor element
  link.href = downloadUrl;
  link.download = `${filename || "search-result"}.json`;
  document.body.append(link);
  // Programmatically click the link to trigger the download
  link.click();
  link.remove();
  window.setTimeout(() => URL.revokeObjectURL(downloadUrl), 0);
}
</script>