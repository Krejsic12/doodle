<!-- Main layout for the application, creates top navigation bar with search functionality and history link -->

<template>
  <div class="main-layout">
    <header class="main-header">
      <RouterLink class="logo-link" :to="{ name: 'home' }" aria-label="Doodle home">
        <span>D</span><span>o</span><span>o</span><span>d</span><span>l</span><span>e</span>
      </RouterLink>

      <form class="search-form" @submit.prevent="submitSearch">
        <label class="visually-hidden" for="layout-search-query">Search</label>
        <input
          id="layout-search-query"
          v-model="searchQuery"
          type="search"
          placeholder="What would you like to search today?"
          autocomplete="off"
          :disabled="isSearching"
        />
        <button type="submit" :disabled="isSearching || !searchQuery.trim()">
          {{ isSearching ? "..." : "⌕" }}
        </button>
      </form>

      <RouterLink v-if="showHistoryLink" class="history-link" :to="{ name: 'history' }">
        History
      </RouterLink>
    </header>

    <p v-if="errorMessage" class="error-message" role="alert">
      {{ errorMessage }}
    </p>

    <main class="layout-content">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { RouterLink, useRouter } from "vue-router";
import { executeSearching } from "../helpers/search.js";

const props = defineProps({
    showHistoryLink: {
        type: Boolean,
        default: true,
    },
});

const router = useRouter();
const searchQuery = ref("");
const isSearching = ref(false);
const errorMessage = ref("");

// Handles the search form submission, executes the search, and navigates to the results page
async function submitSearch() {
  if (isSearching.value) return;

  isSearching.value = true;
  errorMessage.value = "";

  try {
    await executeSearching(searchQuery.value, router);
  } catch (error) {
    console.error("Search failed:", error);
    errorMessage.value = "Search failed. Please try again.";
  } finally {
    isSearching.value = false;
  }
}
</script>
