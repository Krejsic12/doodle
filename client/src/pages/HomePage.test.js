import { flushPromises, mount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { useRouter } from "vue-router";
import HomePage from "./HomePage.vue";
import { executeSearching } from "../helpers/search.js";

vi.mock("vue-router", async () => {
  const { defineComponent, h } = await import("vue");
  return {
    // Render links as anchors so the page can mount without a real router.
    RouterLink: defineComponent({
      name: "RouterLink",
      setup(_, { slots }) {
        return () => h("a", slots.default?.());
      }
    }),
    useRouter: vi.fn()
  };
});

vi.mock("../helpers/search.js", () => ({
  executeSearching: vi.fn()
}));

describe("HomePage", () => {
  const router = { push: vi.fn() };

  beforeEach(() => {
    vi.clearAllMocks();
    useRouter.mockReturnValue(router);
  });

  // Keep each test focused on the page rather than router setup.
  function mountHomePage() {
    return mount(HomePage);
  }

  it("submits the query and shows a disabled pending state", async () => {
    // Hold the request open to inspect the UI while the search is pending.
    let resolveSearch;
    executeSearching.mockReturnValue(new Promise((resolve) => {
      resolveSearch = resolve;
    }));

    // Fill in the search query and submit the form.
    const wrapper = mountHomePage();
    const input = wrapper.find("#search-query");
    await input.setValue("kittens");
    await wrapper.find("form").trigger("submit");

    expect(executeSearching).toHaveBeenCalledWith("kittens", router);
    expect(input.element.disabled).toBe(true);
    expect(wrapper.find('button[type="submit"]').element.disabled).toBe(true);
    expect(wrapper.find('button[type="submit"]').text()).toBe("...");

    resolveSearch();
    await flushPromises();

    expect(input.element.disabled).toBe(false);
    expect(wrapper.find('button[type="submit"]').element.disabled).toBe(false);
  });

  it("displays an error and re-enables the form when search fails", async () => {
    const error = new Error("Request failed");
    executeSearching.mockRejectedValue(error);
    // Suppress expected error output while verifying the page reports it.
    const consoleError = vi.spyOn(console, "error").mockImplementation(() => {});

    const wrapper = mountHomePage();
    await wrapper.find("#search-query").setValue("kittens");
    await wrapper.find("form").trigger("submit");
    await flushPromises();

    expect(wrapper.get('[role="alert"]').text()).toBe("Search failed. Please try again.");
    expect(wrapper.find("#search-query").element.disabled).toBe(false);
    expect(consoleError).toHaveBeenCalledWith("Search failed:", error);

    consoleError.mockRestore();
  });

  it("disables submit when the query is empty or whitespace", async () => {
    const wrapper = mountHomePage();
    const submitButton = wrapper.find('button[type="submit"]');

    expect(submitButton.element.disabled).toBe(true);

    await wrapper.find("#search-query").setValue("   ");

    expect(submitButton.element.disabled).toBe(true);
    expect(executeSearching).not.toHaveBeenCalled();
  });
});
