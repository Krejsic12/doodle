import { beforeEach, describe, expect, it, vi } from "vitest";
import { executeSearch } from "../api/searchResultApi.js";
import { executeSearching } from "./search.js";

vi.mock("../api/searchResultApi.js", () => ({
  executeSearch: vi.fn()
}));

describe("executeSearching", () => {
  // Keep navigation observable without mounting a router.
  const router = { push: vi.fn() };

  beforeEach(() => {
    vi.clearAllMocks();
  });

  it("trims the query, executes the search, and navigates to its result", async () => {
    executeSearch.mockResolvedValue({ id: "result-123" });

    await executeSearching("  cats and dogs  ", router);

    expect(executeSearch).toHaveBeenCalledWith("cats and dogs");
    expect(router.push).toHaveBeenCalledWith({
      name: "search",
      params: { resultId: "result-123" }
    });
  });

  it("does not search or navigate when the query is blank", async () => {
    await executeSearching("   ", router);

    expect(executeSearch).not.toHaveBeenCalled();
    expect(router.push).not.toHaveBeenCalled();
  });

  it("propagates search failures without navigating", async () => {
    const error = new Error("Request failed");
    executeSearch.mockRejectedValue(error);

    // The helper should leave error handling to its caller.
    await expect(executeSearching("cats", router)).rejects.toBe(error);

    expect(router.push).not.toHaveBeenCalled();
  });
});
