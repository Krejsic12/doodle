// API module for interacting with search results

import api from "./http";

export async function getSearchResult(id) {
  const response = await api.get(`/search-result/${id}`);
  return response.data;
}

export async function getSearchHistory() {
  const response = await api.get("/search-result/history");
  return response.data;
}

export async function executeSearch(query) {
  // Execute a search query by sending a POST request with the query as plain text
  const response = await api.post("/search-result/execute-search", query, {
    headers: { "Content-Type": "text/plain; charset=UTF-8" }
  });
  return response.data;
}

export default {
  getSearchResult,
  getSearchHistory,
  executeSearch
};
