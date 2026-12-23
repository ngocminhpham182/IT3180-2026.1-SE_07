import { test, expect } from "@playwright/test";

// Fixtures stay inside the browser test; production always uses the real APIs.
const user = {
  id: 1,
  username: "bqt01",
  fullName: "Nguyễn Hải An",
  roles: ["BQT"],
  isActive: true,
};
const requests = [
  [101, "Nguyễn Minh Anh", "A1203", "PROFILE_UPDATE"],
  [102, "Trần Hoàng Nam", "B0806", "TEMPORARY_ABSENCE"],
  [103, "Lê Thu Hà", "A0512", "TEMPORARY_RESIDENCE"],
  [104, "Phạm Đức Long", "B1102", "PROFILE_UPDATE"],
].map(([id, fullName, apartmentNo, type]) => ({
  id,
  resident: { fullName },
  household: { apartmentNo },
  type,
  status: "PENDING",
  submittedAt: "2026-12-11T01:00:00Z",
}));
const notices = [
  "Lịch họp cư dân tháng 12",
  "Thông báo bảo trì thang máy",
  "Thông báo thu phí tháng 12",
].map((title, i) => ({
  batchId: i + 1,
  title,
  createdAt: `2026-12-${10 - i}T02:00:00Z`,
  sentCount: 842,
  totalTargets: 842,
}));
const overview = {
  kpi: {
    totalHouseholds: 842,
    paidHouseholdsCount: 690,
    partiallyPaidHouseholdsCount: 94,
    unpaidHouseholdsCount: 58,
    totalAmountPaid: 1420000000,
    totalAmountDue: 1730000000,
    totalOutstandingAmount: 310000000,
  },
};

test("dashboard: real UI preview, role permissions, failure and empty states", async ({
  page,
}, testInfo) => {
  const errors = [];
  page.on("pageerror", (error) => errors.push(error.message));
  await page.clock.install({ time: new Date("2026-12-11T03:00:00Z") });
  let role = "BQT",
    mode = "populated";
  const paths = [];
  await page.route("**/api/v1/**", async (route) => {
    const path = new URL(route.request().url()).pathname.replace("/api/v1", "");
    paths.push(path);
    if (mode === "failed" && path === "/dashboard/fee-overview")
      return route.fulfill({
        status: 503,
        json: { success: false, message: "Unavailable" },
      });
    const account = { ...user, roles: [role] };
    const list = (content, totalElements = content.length) => ({
      content,
      totalElements,
      totalPages: 1,
    });
    const responses = {
      "/auth/login": {
        accessToken: "dashboard-browser-test",
        expiresIn: 3600,
        user: account,
      },
      "/me": account,
      "/apartments": list([], 842),
      "/authority/reports/dashboard": {
        totalResidents: 2485,
        byResidencyStatus: {
          RESIDING: 2400,
          TEMPORARY_RESIDENCE: 60,
          TEMPORARILY_ABSENT: 25,
        },
      },
      "/resident-requests": list(
        mode === "empty" ? [] : requests,
        mode === "empty" ? 0 : 12,
      ),
      "/notifications/batches": list(mode === "empty" ? [] : notices),
      "/dashboard/fee-overview": overview,
      "/dashboard/top-debtors": [],
      "/dashboard/fee-statistics": {
        items:
          mode === "empty"
            ? []
            : [7, 8, 9, 10, 11, 12].map((month, i) => ({
                label: `Tháng ${month}`,
                totalAmountPaid:
                  [880, 960, 1190, 1110, 1310, 1420][i] * 1000000,
                totalAmountDue:
                  [1150, 1270, 1400, 1490, 1650, 1730][i] * 1000000,
              })),
      },
    };
    await route.fulfill({
      json: { success: true, data: responses[path] || list([]) },
    });
  });
  await page.goto("/dang-nhap");
  await page.locator("#username").fill("bqt01");
  await page.locator("#password").fill("preview-password");
  await page.getByRole("button", { name: "Đăng nhập", exact: true }).click();
  await expect(page).toHaveURL(/\/$/);
  // Thẻ đầu là "Tổng số căn hộ", thẻ thứ hai là "Tổng số cư dân".
  const stats = page.locator(".dash-stat");
  await expect(stats.nth(0)).toContainText("Tổng số căn hộ");
  await expect(stats.nth(0).locator(".dash-stat-value")).toContainText("842");
  await expect(stats.nth(1).locator(".dash-stat-value")).toContainText("2.485");
  await expect(
    page.getByText("Nguyễn Minh Anh", { exact: true }),
  ).toBeVisible();
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= innerWidth,
    ),
  ).toBe(true);
  await page.evaluate(() => document.fonts.ready);
  await page.screenshot({
    path: `artifacts/dashboard-${testInfo.project.name}.png`,
    fullPage: true,
  });
  await page.getByRole("switch", { name: "Chế độ tối" }).click();
  await expect(page.locator(".dash-stat").first()).toHaveCSS(
    "background-color",
    "rgb(32, 46, 57)",
  );
  await page.screenshot({
    path: `artifacts/dashboard-dark-${testInfo.project.name}.png`,
    fullPage: true,
  });
  await page.getByRole("switch", { name: "Chế độ tối" }).click();
  if (testInfo.project.name === "mobile") {
    await page.getByRole("button", { name: "Mở menu" }).click();
    await expect(page.getByRole("navigation")).toBeInViewport();
    await page
      .getByRole("button", { name: "Đóng menu", exact: true })
      .first()
      .click();
  }
  mode = "failed";
  await page.getByRole("button", { name: "Tải lại dashboard" }).click();
  await expect(page.getByRole("alert")).toContainText(
    "Một số số liệu chưa tải được",
  );
  // "Tỷ lệ thu phí" lấy từ fee-overview nên phải hiện gạch ngang khi API này lỗi.
  await expect(stats.nth(5)).toContainText("Tỷ lệ thu phí");
  await expect(stats.nth(5).locator(".dash-stat-value")).toContainText("—");
  mode = "empty";
  await page.getByRole("button", { name: "Tải lại dashboard" }).click();
  await expect(page.getByText("Không có yêu cầu nào.")).toBeVisible();
  await expect(
    page.getByText("Chưa có số liệu thu phí trong năm."),
  ).toBeVisible();
  await page.evaluate(() => sessionStorage.clear());
  role = "ACCOUNTANT";
  mode = "populated";
  paths.length = 0;
  await page.goto("/dang-nhap");
  await page.locator("#username").fill("ketoan01");
  await page.locator("#password").fill("preview-password");
  await page.getByRole("button", { name: "Đăng nhập", exact: true }).click();
  await expect(
    page.getByRole("heading", { name: "Danh sách công nợ cần chú ý" }),
  ).toBeVisible();
  expect(paths).not.toContain("/resident-requests");
  expect(errors).toEqual([]);
});
