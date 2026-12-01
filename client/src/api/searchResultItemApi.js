// API module for interacting with search result items

import api from "./http";

export async function getSearchResultItem(id) {
  const response = await api.get(`/result-item/${id}`);
  return response.data;
}

export async function getSearchResultItemsByResultId(resultId) {
  const response = await api.get(`/result-item/search-result/${resultId}`);
  return response.data;
}

export default {
  getSearchResultItem,
  getSearchResultItemsByResultId
};
