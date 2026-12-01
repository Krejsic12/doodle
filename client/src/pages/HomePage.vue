<!-- Home page component, displays the main search interface -->

<template>
  <main class="home-page">
    <h1 class="doodle-logo" aria-label="Doodle">
      <span>D</span><span>o</span><span>o</span><span>d</span><span>l</span><span>e</span>
    </h1>
    <form class="search-form" @submit.prevent="submitSearch">
      <label class="visually-hidden" for="search-query">Search</label>
      <input
        id="search-query"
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

    <p v-if="errorMessage" class="error-message" role="alert">
      {{ errorMessage }}
    </p>

    <RouterLink class="history-link" :to="{ name: 'history' }">
      History
    </RouterLink>
  </main>
</template>

<script setup>
import { ref } from "vue";
import { RouterLink, useRouter } from "vue-router";
import { executeSearching } from "../helpers/search.js";

const router = useRouter();
const searchQuery = ref("");
const isSearching = ref(false);
const errorMessage = ref("");

// Submits the search query and navigates to the search results page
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
