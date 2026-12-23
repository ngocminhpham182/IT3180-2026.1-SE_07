import "@testing-library/jest-dom/vitest";
import { cleanup, configure } from "@testing-library/react";
import { afterEach, vi } from "vitest";
// Cả bộ test chạy song song nên các luồng nhiều bước dễ vượt 1s mặc định.
// 4 giây không đủ cho các luồng nhiều bước khi 4 worker chạy song song (US07 từng lỗi ngẫu nhiên).
// Giữ thấp hơn testTimeout (20 giây) trong vitest.config.js.
configure({ asyncUtilTimeout: 10000 });
afterEach(() => {
  cleanup();
  sessionStorage.clear();
  vi.unstubAllGlobals();
  vi.useRealTimers();
});
