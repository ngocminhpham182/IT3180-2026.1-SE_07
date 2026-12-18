import "@testing-library/jest-dom/vitest";
import { cleanup, configure } from "@testing-library/react";
import { afterEach, vi } from "vitest";
// Cả bộ test chạy song song nên các luồng nhiều bước dễ vượt 1s mặc định.
configure({ asyncUtilTimeout: 4000 });
afterEach(() => {
  cleanup();
  sessionStorage.clear();
  vi.unstubAllGlobals();
  vi.useRealTimers();
});
