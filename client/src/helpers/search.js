// Search helper functions

import { executeSearch } from '../api/searchResultApi.js'

export async function executeSearching(query, router) {
  // Trim the query to remove leading and trailing whitespace
  const trimmedQuery = query.trim();
  if (!trimmedQuery) return;

  const result = await executeSearch(trimmedQuery);

  router.push({ name: 'search', params: { resultId: result.id } });
}
