import { test, expect } from "@playwright/test";
// US-21/24/25/26/27 trên bản build thật. HTTP được giả lập; không phải E2E với Spring Boot.
const QR =
  "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==";
const pageOf = (content) => ({
  content,
  page: 1,
  size: 20,
  totalElements: content.length,
  totalPages: 1,
});
const user = (roles) => ({
  id: 1,
  username: "browser-test",
  fullName: "Nguyễn Kiểm Thử",
  roles,
  isActive: true,
  residentId: roles.includes("RESIDENT") ? 2 : null,
});
const notice = {
  id: 301,
  type: "FEE_NOTICE",
  priority: "IMPORTANT",
  title: "Thông báo thu phí Kỳ thu tháng 11/2026",
  content:
    "Tổng số tiền cần đóng Kỳ thu tháng 11/2026 của căn hộ A101 là 850.000 VND. Hạn nộp: 25/11/2026.",
  amountDue: 850000,
  dueDate: "2026-11-25",
  isRead: false,
  readAt: null,
  sentAt: "2026-12-03T06:00:00Z",
};
const batch = {
  batchId: 12,
  type: "FEE_NOTICE",
  priority: "IMPORTANT",
  title: "Thông báo thu phí Kỳ thu tháng 11/2026",
  content: "Thông báo số tiền cần đóng gửi tới từng hộ.",
  targetType: "ALL_HOUSEHOLDS",
  billingPeriodId: 10,
  billingPeriodCode: "KY_2026_11",
  status: "PARTIAL_FAILURE",
  totalTargets: 120,
  sentCount: 118,
  failedCount: 0,
  skippedCount: 2,
  readCount: 40,
  failedHouseholds: [],
  skippedHouseholds: [
    {
      householdId: 45,
      householdCode: "H045",
      apartmentNo: "B204",
      reason: "MISSING_CONTACT",
      detail: "Hộ chưa có tài khoản cư dân hoặc thông tin liên hệ",
    },
  ],
  createdByName: "Trần Kế Toán",
  createdAt: "2026-12-03T06:00:00Z",
};
const routes = {
  "/me/notifications": pageOf([
    notice,
    {
      ...notice,
      id: 302,
      type: "UTILITY",
      title: "Thông báo lịch cắt nước bảo trì bể ngầm",
      content: "Tạm ngưng cấp nước từ 09:00 đến 14:00 ngày 05/12/2026.",
      amountDue: null,
      dueDate: null,
      isRead: true,
    },
  ]),
  "/me/notifications/301/read": { ...notice, isRead: true },
  "/me/payment-info": {
    householdId: 1,
    householdCode: "H001",
    apartmentNo: "A101",
    billingPeriodId: 10,
    billingPeriodCode: "KY_2026_11",
    billingPeriodName: "Kỳ thu tháng 11/2026",
    allPaid: false,
    outstandingAmount: 850000,
    bankInfo: {
      bankCode: "VCB",
      bankName: "Ngân hàng TMCP Ngoại Thương Việt Nam (Vietcombank)",
      accountNumber: "1029384756",
      accountHolder: "BAN QUAN TRI CHUNG CU BLUEMOON",
      qrImageUrl: QR,
    },
    transferSyntax: "A101 KY_2026_11",
    note: "Vui lòng giữ nguyên cú pháp chuyển khoản để Ban quản trị đối soát chính xác.",
  },
  "/notifications/batches": pageOf([batch]),
  "/notifications/batches/12": batch,
  "/notifications/batches/12/deliveries": pageOf([
    {
      id: 1,
      householdId: 45,
      householdCode: "H045",
      apartmentNo: "B204",
      deliveryStatus: "SKIPPED",
      failureReason: "MISSING_CONTACT",
      failureDetail: "Hộ chưa có tài khoản cư dân hoặc thông tin liên hệ",
      isRead: false,
      readAt: null,
      sentAt: null,
    },
  ]),
  "/payment-settings/bank-transfer": {
    id: 1,
    bankCode: "VCB",
    bankName: "Vietcombank",
    accountNumber: "1029384756",
    accountHolder: "BAN QUAN TRI CHUNG CU BLUEMOON",
    qrImageUrl: QR,
    syntaxTemplate: "{APARTMENT_NO} {PERIOD_CODE}",
    updatedAt: "2026-12-03T06:00:00Z",
    updatedByName: "Nguyễn Quản Trị",
  },
  "/billing-periods/10": {
    id: 10,
    code: "KY_2026_11",
    name: "Kỳ thu tháng 11/2026",
    startDate: "2026-11-01",
    endDate: "2026-11-30",
    status: "OPEN",
    generated: true,
    generatedAt: "2026-11-01T02:00:00Z",
    generatedBy: { id: 2, fullName: "Trần Kế Toán" },
    summary: { householdCount: 120, receivableCount: 240, totalDue: 98000000 },
  },
  "/billing-periods/10/receivables": {
    ...pageOf([]),
    summary: { totalDue: 0 },
  },
  "/fee-categories": [],
  "/households": pageOf([
    { id: 1, householdCode: "H001", apartmentNo: "A101", status: "ACTIVE" },
  ]),
  "/resident-requests": pageOf([]),
};
async function open(page, roles, path) {
  const errors = [];
  page.on("pageerror", (e) => errors.push(e.message));
  await page.addInitScript(() =>
    sessionStorage.setItem("bluemoon_access_token", "browser-test-session"),
  );
  await page.route("**/api/v1/**", async (route) => {
    const p = new URL(route.request().url()).pathname.replace("/api/v1", "");
    const data = p === "/me" ? user(roles) : routes[p];
    if (data === undefined)
      return route.fulfill({
        status: 404,
        json: { success: false, code: "NOT_FOUND", message: "Không tìm thấy" },
      });
    await route.fulfill({ json: { success: true, message: "OK", data } });
  });
  await page.goto(path);
  return errors;
}
const fits = (page) =>
  page.evaluate(
    () => document.documentElement.scrollWidth <= window.innerWidth,
  );
const shot = (page, testInfo, name) =>
  page.screenshot({
    path: testInfo.outputPath(`${name}-${testInfo.project.name}.png`),
    fullPage: true,
  });

test("resident: notification list, detail and bank transfer QR", async ({
  page,
}, testInfo) => {
  const errors = await open(page, ["RESIDENT"], "/thong-bao");
  await expect(
    page.getByRole("button", {
      name: "Chưa đọc: Thông báo thu phí Kỳ thu tháng 11/2026",
    }),
  ).toBeVisible();
  expect(await fits(page)).toBe(true);
  await shot(page, testInfo, "resident-notifications");
  await page
    .getByRole("button", {
      name: "Chưa đọc: Thông báo thu phí Kỳ thu tháng 11/2026",
    })
    .click();
  const dialog = page.getByRole("dialog");
  await expect(dialog.getByText("Hạn nộp", { exact: true })).toBeVisible();
  await shot(page, testInfo, "resident-notification-detail");
  await dialog
    .getByRole("link", { name: "Xem tài khoản và mã QR chuyển khoản" })
    .click();
  await expect(page.getByText("A101 KY_2026_11")).toBeVisible();
  await expect(
    page.getByRole("img", { name: "Mã QR chuyển khoản của Ban quản trị" }),
  ).toBeVisible();
  expect(await fits(page)).toBe(true);
  await shot(page, testInfo, "resident-payment-info");
  expect(errors).toEqual([]);
});

test("manager: period notifications, history, compose form and bank account", async ({
  page,
}, testInfo) => {
  const errors = await open(page, ["BQT"], "/ky-thu/10");
  await expect(page.getByText(/Đã phát thông báo thu phí lúc/)).toBeVisible();
  await expect(
    page.getByRole("button", { name: "Phát thông báo thu phí" }),
  ).toBeDisabled();
  await page.getByRole("button", { name: "Gửi nhắc nợ" }).click();
  await expect(page.getByRole("dialog")).toBeVisible();
  await shot(page, testInfo, "period-debt-reminder");
  await page.keyboard.press("Escape");
  expect(await fits(page)).toBe(true);

  await page.goto("/thong-bao-da-gui");
  await expect(
    page.getByRole("link", { name: "Thông báo thu phí Kỳ thu tháng 11/2026" }),
  ).toBeVisible();
  expect(await fits(page)).toBe(true);
  await shot(page, testInfo, "batches");
  await page.getByRole("button", { name: "Soạn thông báo" }).click();
  await page.getByLabel("Đối tượng nhận").selectOption("HOUSEHOLD_GROUP");
  await page.getByRole("button", { name: "Chọn hộ H001" }).click();
  await expect(page.getByLabel("Hộ đã chọn")).toContainText("H001");
  await shot(page, testInfo, "broadcast-form");
  await page.keyboard.press("Escape");

  await page.goto("/thong-bao-da-gui/12");
  await expect(page.getByText("H045 · B204")).toBeVisible();
  expect(await fits(page)).toBe(true);
  await shot(page, testInfo, "batch-detail");

  await page.goto("/tai-khoan-ngan-hang");
  await expect(page.getByLabel(/Số tài khoản/)).toHaveValue("1029384756");
  await expect(
    page.getByRole("img", { name: "Xem trước mã QR" }),
  ).toBeVisible();
  expect(await fits(page)).toBe(true);
  await shot(page, testInfo, "bank-config");
  expect(errors).toEqual([]);
});
