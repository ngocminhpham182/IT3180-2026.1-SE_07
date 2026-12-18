import React from "react";
import { expect, it } from "vitest";
import {
  configure,
  fireEvent,
  screen,
  waitFor,
  within,
} from "@testing-library/react";
import { account, app, fail, fill, ok, page, server, writes } from "./helpers";

configure({ asyncUtilTimeout: 4000 });
const as = (...roles) => ({ ...account, roles });
const pathOf = (url) => new URL(url).pathname.replace("/api/v1", "");
const period = {
  id: 10,
  code: "KY_2026_11",
  name: "Kỳ thu tháng 11/2026",
  startDate: "2026-11-01",
  endDate: "2026-11-30",
  status: "OPEN",
  generated: true,
  generatedAt: "2026-11-01T02:00:00Z",
  generatedBy: { id: 2, fullName: "Trần Kế Toán" },
  summary: { householdCount: 3, receivableCount: 6, totalDue: 1860000 },
};
const periodRoutes = (p) => {
  if (p === "/billing-periods/10") return ok(period);
  if (p === "/billing-periods/10/receivables")
    return ok({ ...page([]), summary: { totalDue: 0 } });
  if (p === "/fee-categories") return ok([]);
  return undefined;
};
const batch = (overrides = {}) => ({
  batchId: 12,
  type: "FEE_NOTICE",
  priority: "IMPORTANT",
  title: "Thông báo thu phí Kỳ thu tháng 11/2026",
  content: "Thông báo số tiền cần đóng.",
  targetType: "ALL_HOUSEHOLDS",
  billingPeriodId: 10,
  billingPeriodCode: "KY_2026_11",
  status: "PARTIAL_FAILURE",
  totalTargets: 3,
  sentCount: 2,
  failedCount: 0,
  skippedCount: 1,
  readCount: 0,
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
  ...overrides,
});
const notice = (overrides = {}) => ({
  id: 301,
  type: "FEE_NOTICE",
  priority: "IMPORTANT",
  title: "Thông báo thu phí kỳ tháng 11/2026",
  content: "Tổng số tiền cần đóng kỳ 11/2026 của căn hộ A101 là 850.000 VND.",
  amountDue: 850000,
  dueDate: "2026-11-25",
  isRead: false,
  readAt: null,
  sentAt: "2026-12-03T06:00:00Z",
  ...overrides,
});

// ---------- US-27 ----------
it("US27 resident sees important notices first, opens one and it is marked read", async () => {
  const lists = [];
  const fetcher = server((p, m, b, url) => {
    if (p === "/me/notifications") {
      lists.push(Object.fromEntries(url.searchParams));
      return ok(
        page(
          url.searchParams.get("importantOnly") === "false"
            ? [
                notice(),
                notice({
                  id: 302,
                  type: "GENERAL",
                  priority: "NORMAL",
                  title: "Họp cư dân quý IV",
                  amountDue: null,
                  dueDate: null,
                  isRead: true,
                }),
              ]
            : [notice()],
        ),
      );
    }
    if (p === "/me/notifications/301/read" && m === "PATCH")
      return ok(notice({ isRead: true, readAt: "2026-12-03T07:00:00Z" }));
  }, as("RESIDENT"));
  app("/thong-bao");
  const item = await screen.findByRole("button", {
    name: "Chưa đọc: Thông báo thu phí kỳ tháng 11/2026",
  });
  // AC4: mặc định chỉ thông báo quan trọng, mới nhất trước.
  expect(lists.some((q) => q.importantOnly === "true" && q.page === "1")).toBe(
    true,
  );
  expect(screen.queryByText("Họp cư dân quý IV")).not.toBeInTheDocument();
  fireEvent.click(item);
  const dialog = await screen.findByRole("dialog");
  expect(within(dialog).getByText(/850\.000 VND/)).toBeInTheDocument();
  expect(
    within(dialog).getByRole("link", {
      name: "Xem tài khoản và mã QR chuyển khoản",
    }),
  ).toHaveAttribute("href", "/chuyen-khoan");
  await waitFor(() =>
    expect(writes(fetcher).map(([u, o]) => `${o.method} ${pathOf(u)}`)).toEqual(
      ["PATCH /me/notifications/301/read"],
    ),
  );
  fireEvent.click(within(dialog).getByRole("button", { name: "Xong" }));
  expect(
    await screen.findByRole("button", {
      name: "Thông báo thu phí kỳ tháng 11/2026",
    }),
  ).toBeInTheDocument();
  fireEvent.click(screen.getByRole("tab", { name: "Tất cả" }));
  expect(await screen.findByText("Họp cư dân quý IV")).toBeInTheDocument();
  expect(lists.some((q) => q.importantOnly === "false")).toBe(true);
});

it("US27 shows the empty state and marks all notices as read", async () => {
  const fetcher = server((p, m) => {
    if (p === "/me/notifications/read-all" && m === "PATCH")
      return ok({ updatedCount: 5 });
  }, as("RESIDENT"));
  app("/thong-bao");
  expect(await screen.findByText("Chưa có thông báo")).toBeInTheDocument();
  fireEvent.click(
    screen.getByRole("button", { name: "Đánh dấu tất cả đã đọc" }),
  );
  expect(
    await screen.findByText("Đã đánh dấu 5 thông báo là đã đọc."),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
});

it("US27 explains a resident account that is not linked to a household", async () => {
  server(
    (p) =>
      p === "/me/notifications"
        ? fail("RESIDENT_LINK_REQUIRED", 422)
        : undefined,
    as("RESIDENT"),
  );
  app("/thong-bao");
  expect(
    await screen.findByText(/Tài khoản chưa liên kết nhân khẩu/),
  ).toBeInTheDocument();
});

it.each(["/thong-bao", "/chuyen-khoan"])(
  "resident route %s rejects the accountant role",
  async (path) => {
    server(undefined, as("ACCOUNTANT"));
    app(path);
    expect(
      await screen.findByText("Không có quyền truy cập"),
    ).toBeInTheDocument();
  },
);

// ---------- US-21 ----------
it("US21 resident sees bank account, static QR and the transfer syntax of their own household", async () => {
  let query;
  server((p, m, b, url) => {
    if (p === "/me/payment-info") {
      query = Object.fromEntries(url.searchParams);
      return ok({
        householdId: 1,
        householdCode: "H001",
        apartmentNo: "A101",
        billingPeriodId: 5,
        billingPeriodCode: "KY_2026_11",
        billingPeriodName: "Kỳ thu tháng 11/2026",
        allPaid: false,
        outstandingAmount: 850000,
        bankInfo: {
          bankCode: "VCB",
          bankName: "Vietcombank",
          accountNumber: "1029384756",
          accountHolder: "BAN QUAN TRI CHUNG CU BLUEMOON",
          qrImageUrl: "https://cdn.bluemoon.local/qr/bqt-static-qr.png",
        },
        transferSyntax: "A101 KY_2026_11",
        note: "Vui lòng giữ nguyên cú pháp chuyển khoản để Ban quản trị đối soát chính xác.",
      });
    }
  }, as("RESIDENT"));
  app("/chuyen-khoan");
  expect(await screen.findByText("A101 KY_2026_11")).toBeInTheDocument();
  expect(screen.getByText("1029384756")).toBeInTheDocument();
  expect(
    screen.getByText("BAN QUAN TRI CHUNG CU BLUEMOON"),
  ).toBeInTheDocument();
  expect(screen.getByText(/850\.000/)).toBeInTheDocument();
  expect(
    screen.getByRole("img", { name: "Mã QR chuyển khoản của Ban quản trị" }),
  ).toHaveAttribute("src", "https://cdn.bluemoon.local/qr/bqt-static-qr.png");
  // AC3: hộ do máy chủ xác định, giao diện không gửi householdId.
  expect(query).toEqual({});
});

it("US21 hides the QR and syntax once the household has paid everything", async () => {
  server(
    (p) =>
      p === "/me/payment-info"
        ? ok({
            householdId: 1,
            householdCode: "H001",
            apartmentNo: "A101",
            billingPeriodId: 5,
            billingPeriodCode: "KY_2026_11",
            billingPeriodName: "Kỳ thu tháng 11/2026",
            allPaid: true,
            outstandingAmount: 0,
            bankInfo: null,
            transferSyntax: null,
            note: "Căn hộ đã hoàn thành đóng phí kỳ này.",
          })
        : undefined,
    as("RESIDENT"),
  );
  app("/chuyen-khoan");
  expect(
    await screen.findByText(/Căn hộ đã hoàn thành đóng phí kỳ này/),
  ).toBeInTheDocument();
  expect(screen.queryByRole("img")).not.toBeInTheDocument();
  expect(screen.queryByText("Nội dung chuyển khoản")).not.toBeInTheDocument();
});

it("US21 manager sets up the bank account while the accountant can only view it", async () => {
  let saved;
  const fetcher = server((p, m, b) => {
    if (p === "/payment-settings/bank-transfer" && m === "GET")
      return saved ? ok(saved) : fail("NOT_FOUND", 404);
    if (p === "/payment-settings/bank-transfer" && m === "PUT") {
      saved = {
        id: 1,
        ...b,
        syntaxTemplate: "{APARTMENT_NO} {PERIOD_CODE}",
        updatedAt: "2026-12-03T06:00:00Z",
        updatedByName: "Nguyễn Quản Trị",
      };
      return ok(saved);
    }
  });
  const view = app("/tai-khoan-ngan-hang");
  fireEvent.click(await screen.findByRole("button", { name: "Lưu tài khoản" }));
  expect(
    await screen.findByText("Vui lòng nhập mã ngân hàng."),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  fill(/Mã ngân hàng/, "vcb");
  fill(/Số tài khoản/, "1029384756");
  fill(/Tên ngân hàng/, "Vietcombank");
  fill(/Chủ tài khoản/, "Ban quan tri chung cu BlueMoon");
  fill(/Đường dẫn ảnh mã QR/, "javascript:alert(1)");
  fireEvent.click(screen.getByRole("button", { name: "Lưu tài khoản" }));
  expect(await screen.findByText(/phải là đường dẫn http/)).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  fill(/Đường dẫn ảnh mã QR/, "https://cdn.bluemoon.local/qr.png");
  fireEvent.click(screen.getByRole("button", { name: "Lưu tài khoản" }));
  expect(
    await screen.findByText("Đã lưu tài khoản ngân hàng và mã QR."),
  ).toBeInTheDocument();
  expect(JSON.parse(writes(fetcher)[0][1].body)).toEqual({
    bankCode: "VCB",
    bankName: "Vietcombank",
    accountNumber: "1029384756",
    accountHolder: "BAN QUAN TRI CHUNG CU BLUEMOON",
    qrImageUrl: "https://cdn.bluemoon.local/qr.png",
  });
  view.unmount();
  sessionStorage.clear();

  server(
    (p, m) =>
      p === "/payment-settings/bank-transfer" && m === "GET"
        ? ok(saved)
        : undefined,
    as("ACCOUNTANT"),
  );
  app("/tai-khoan-ngan-hang");
  expect(await screen.findByText("1029384756")).toBeInTheDocument();
  expect(
    screen.queryByRole("button", { name: "Lưu tài khoản" }),
  ).not.toBeInTheDocument();
  expect(
    screen.getByText("Chỉ Ban quản trị được thay đổi thông tin này."),
  ).toBeInTheDocument();
});

// ---------- US-24 ----------
it("US24 accountant issues the monthly fee notice once and sees skipped households", async () => {
  const fetcher = server((p, m, b) => {
    const base = periodRoutes(p);
    if (base) return base;
    if (p === "/billing-periods/10/notifications/fee-notices") {
      expect(b).toEqual({ customMessage: "Vui lòng nộp trước ngày 25." });
      return ok(batch(), 201);
    }
  }, as("ACCOUNTANT"));
  app("/ky-thu/10");
  const issue = await screen.findByRole("button", {
    name: "Phát thông báo thu phí",
  });
  await waitFor(() => expect(issue).toBeEnabled());
  fireEvent.click(issue);
  const dialog = await screen.findByRole("dialog");
  fill("Lời nhắn kèm theo", "  Vui lòng nộp trước ngày 25.  ");
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Xác nhận phát thông báo" }),
  );
  const result = await screen.findByLabelText("Kết quả gửi thông báo");
  expect(within(result).getByText(/H045 · căn B204/)).toBeInTheDocument();
  expect(
    within(result).getByText(/Hộ chưa có tài khoản cư dân/),
  ).toBeInTheDocument();
  expect(
    within(result).getByRole("link", { name: "Xem chi tiết đợt gửi" }),
  ).toHaveAttribute("href", "/thong-bao-da-gui/12");
  // AC4: sau khi phát, không cho phát lại.
  expect(
    screen.getByRole("button", { name: "Phát thông báo thu phí" }),
  ).toBeDisabled();
  expect(writes(fetcher)).toHaveLength(1);
});

it("US24 keeps the fee notice locked when the period was already notified", async () => {
  let attempts = 0;
  const fetcher = server((p, m) => {
    const base = periodRoutes(p);
    if (base) return base;
    if (p === "/billing-periods/10/notifications/fee-notices") {
      attempts += 1;
      return fail(
        "ALREADY_NOTIFIED",
        409,
        {},
        { billingPeriodId: 10, batchId: 12, sentAt: "2026-12-03T06:00:00Z" },
      );
    }
  }, as("ACCOUNTANT"));
  app("/ky-thu/10");
  const issue = await screen.findByRole("button", {
    name: "Phát thông báo thu phí",
  });
  await waitFor(() => expect(issue).toBeEnabled());
  fireEvent.click(issue);
  fireEvent.click(
    await screen.findByRole("button", { name: "Xác nhận phát thông báo" }),
  );
  expect(
    await screen.findByText(
      "Kỳ thu này đã được phát thông báo thu phí trước đó.",
    ),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("button", { name: "Phát thông báo thu phí" }),
  ).toBeDisabled();
  expect(screen.getByRole("link", { name: "Xem đợt gửi" })).toHaveAttribute(
    "href",
    "/thong-bao-da-gui/12",
  );
  expect(attempts).toBe(1);
  expect(writes(fetcher)).toHaveLength(1);
});

it("US24 disables the fee notice when history shows the period was notified", async () => {
  server((p, m, b, url) => {
    const base = periodRoutes(p);
    if (base) return base;
    if (p === "/notifications/batches") {
      expect(url.searchParams.get("type")).toBe("FEE_NOTICE");
      expect(url.searchParams.get("billingPeriodId")).toBe("10");
      return ok(page([batch()]));
    }
  }, as("BQT"));
  app("/ky-thu/10");
  expect(
    await screen.findByText(/Đã phát thông báo thu phí lúc/),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("button", { name: "Phát thông báo thu phí" }),
  ).toBeDisabled();
});

// ---------- US-25 ----------
it("US25 sends debt reminders, reports failures and retries the failed households", async () => {
  const bodies = [];
  const fetcher = server((p, m, b) => {
    const base = periodRoutes(p);
    if (base) return base;
    if (p === "/billing-periods/10/notifications/debt-reminders") {
      bodies.push(b);
      return ok(
        batch({
          batchId: 15,
          type: "DEBT_REMINDER",
          totalTargets: 2,
          sentCount: 1,
          failedCount: 1,
          skippedCount: 0,
          skippedHouseholds: [],
          failedHouseholds: [
            {
              householdId: 18,
              householdCode: "H018",
              apartmentNo: "A205",
              reason: "DELIVERY_CHANNEL_ERROR",
              detail: "Lỗi kết nối kênh gửi thông báo",
            },
          ],
        }),
        201,
      );
    }
    if (p === "/notifications/batches/15/retry")
      return ok(
        batch({
          batchId: 15,
          type: "DEBT_REMINDER",
          status: "COMPLETED",
          totalTargets: 2,
          sentCount: 2,
          failedCount: 0,
          skippedCount: 0,
          skippedHouseholds: [],
        }),
      );
  }, as("ACCOUNTANT"));
  app("/ky-thu/10");
  fireEvent.click(await screen.findByRole("button", { name: "Gửi nhắc nợ" }));
  const dialog = await screen.findByRole("dialog");
  expect(
    within(dialog).getByLabelText("Chỉ các hộ đã quá hạn nộp"),
  ).toBeChecked();
  fireEvent.click(
    within(dialog).getByLabelText("Tất cả hộ còn dư nợ trong kỳ"),
  );
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Xác nhận gửi nhắc nợ" }),
  );
  const result = await screen.findByLabelText("Kết quả gửi thông báo");
  expect(within(result).getByText(/H018 · căn A205/)).toBeInTheDocument();
  expect(bodies).toEqual([{ overdueOnly: false }]);
  fireEvent.click(screen.getByRole("button", { name: "Gửi lại các hộ lỗi" }));
  expect(
    await screen.findByText("Đã gửi lại cho các hộ gửi lỗi."),
  ).toBeInTheDocument();
  expect(
    screen.queryByRole("button", { name: "Gửi lại các hộ lỗi" }),
  ).not.toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(2);
});

it("US25 tells the accountant when no household is overdue", async () => {
  server((p, m, b) => {
    const base = periodRoutes(p);
    if (base) return base;
    if (p === "/billing-periods/10/notifications/debt-reminders") {
      expect(b).toEqual({ overdueOnly: true });
      return fail("NO_OVERDUE_HOUSEHOLDS", 422, {}, { billingPeriodId: 10 });
    }
  }, as("ACCOUNTANT"));
  app("/ky-thu/10");
  fireEvent.click(await screen.findByRole("button", { name: "Gửi nhắc nợ" }));
  fireEvent.click(
    await screen.findByRole("button", { name: "Xác nhận gửi nhắc nợ" }),
  );
  expect(
    await screen.findByText(
      "Không có hộ nào quá hạn hoặc còn nợ phí cần nhắc.",
    ),
  ).toBeInTheDocument();
  expect(
    screen.queryByLabelText("Kết quả gửi thông báo"),
  ).not.toBeInTheDocument();
});

// ---------- US-26 ----------
it("US26 manager composes a building notice for selected households", async () => {
  let body;
  const fetcher = server((p, m, b) => {
    if (p === "/notifications/broadcast") {
      body = b;
      return ok(
        batch({
          batchId: 20,
          type: "UTILITY",
          title: b.title,
          targetType: "HOUSEHOLD_GROUP",
          billingPeriodId: null,
          billingPeriodCode: null,
          status: "COMPLETED",
          totalTargets: 1,
          sentCount: 1,
          skippedCount: 0,
          skippedHouseholds: [],
        }),
        201,
      );
    }
  });
  app("/thong-bao-da-gui");
  fireEvent.click(
    await screen.findByRole("button", { name: "Soạn thông báo" }),
  );
  const dialog = await screen.findByRole("dialog");
  // AC3: nội dung rỗng bị từ chối ngay tại biểu mẫu.
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Gửi thông báo" }),
  );
  expect(await screen.findByText("Vui lòng nhập tiêu đề.")).toBeInTheDocument();
  expect(
    screen.getByText("Vui lòng nhập nội dung thông báo."),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  fill("Loại thông báo *", "UTILITY");
  expect(screen.getByLabelText("Mức độ")).toBeDisabled();
  fill("Tiêu đề *", "Thông báo lịch cắt nước");
  fill("Nội dung *", "Tạm ngưng cấp nước từ 09:00 đến 14:00.");
  fill("Đối tượng nhận *", "HOUSEHOLD_GROUP");
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Gửi thông báo" }),
  );
  expect(
    await screen.findByText("Vui lòng chọn ít nhất một hộ gia đình."),
  ).toBeInTheDocument();
  fireEvent.click(await screen.findByRole("button", { name: "Chọn hộ H001" }));
  expect(
    within(screen.getByLabelText("Hộ đã chọn")).getByText(/H001 · A101/),
  ).toBeInTheDocument();
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Gửi thông báo" }),
  );
  expect(await screen.findByText("Đã gửi thông báo")).toBeInTheDocument();
  expect(body).toEqual({
    type: "UTILITY",
    priority: "IMPORTANT",
    title: "Thông báo lịch cắt nước",
    content: "Tạm ngưng cấp nước từ 09:00 đến 14:00.",
    targetType: "HOUSEHOLD_GROUP",
    householdIds: [1],
    floors: null,
  });
  expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
});

it("US26 sends by floor and maps server errors back to the form", async () => {
  let attempt = 0;
  server((p, m, b) => {
    if (p === "/notifications/broadcast") {
      attempt += 1;
      expect(b.floors).toEqual([2, 3]);
      expect(b.householdIds).toBeNull();
      expect(b.priority).toBe("NORMAL");
      return fail("NO_TARGET_HOUSEHOLDS", 422);
    }
  });
  app("/thong-bao-da-gui");
  fireEvent.click(
    await screen.findByRole("button", { name: "Soạn thông báo" }),
  );
  const dialog = await screen.findByRole("dialog");
  fill("Loại thông báo *", "GENERAL");
  expect(screen.getByLabelText("Mức độ")).toBeEnabled();
  fill("Tiêu đề *", "Họp cư dân");
  fill("Nội dung *", "Mời cư dân tầng 2 và 3 dự họp.");
  fill("Đối tượng nhận *", "BY_FLOOR");
  fill("Tầng nhận thông báo *", "2, 3");
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Gửi thông báo" }),
  );
  expect(
    await within(dialog).findByText(
      "Không có hộ gia đình hợp lệ nào thuộc đối tượng đã chọn.",
    ),
  ).toBeInTheDocument();
  expect(attempt).toBe(1);
});

it("US26 AC4: accountant sees the history but cannot compose a building notice", async () => {
  server(
    (p) =>
      p === "/notifications/batches"
        ? ok(page([batch({ batchId: 12 })]))
        : undefined,
    as("ACCOUNTANT"),
  );
  app("/thong-bao-da-gui");
  expect(
    await screen.findByRole("link", {
      name: "Thông báo thu phí Kỳ thu tháng 11/2026",
    }),
  ).toHaveAttribute("href", "/thong-bao-da-gui/12");
  expect(
    screen.queryByRole("button", { name: "Soạn thông báo" }),
  ).not.toBeInTheDocument();
  expect(
    screen.getByText("Chỉ Ban quản trị được soạn thông báo chung của tòa nhà."),
  ).toBeInTheDocument();
});

it("batch detail lists per-household delivery and retries failed households", async () => {
  let failed = 1;
  const fetcher = server((p, m, b, url) => {
    if (p === "/notifications/batches/15" && m === "GET")
      return ok(
        batch({
          batchId: 15,
          type: "DEBT_REMINDER",
          title: "Nhắc nợ phí Kỳ thu tháng 11/2026",
          totalTargets: 2,
          sentCount: 2 - failed,
          failedCount: failed,
          skippedCount: 0,
          skippedHouseholds: [],
        }),
      );
    if (p === "/notifications/batches/15/deliveries")
      return ok(
        page([
          {
            id: 1,
            householdId: 1,
            householdCode: "H001",
            apartmentNo: "A101",
            deliveryStatus: "SENT",
            failureReason: null,
            failureDetail: null,
            isRead: true,
            readAt: "2026-12-03T07:00:00Z",
            sentAt: "2026-12-03T06:15:00Z",
          },
          {
            id: 2,
            householdId: 18,
            householdCode: "H018",
            apartmentNo: "A205",
            deliveryStatus: failed ? "FAILED" : "SENT",
            failureReason: failed ? "DELIVERY_CHANNEL_ERROR" : null,
            failureDetail: failed ? "Lỗi kết nối kênh gửi thông báo" : null,
            isRead: false,
            readAt: null,
            sentAt: failed ? null : "2026-12-03T06:20:00Z",
          },
        ]),
      );
    if (p === "/notifications/batches/15/retry" && m === "POST") {
      failed = 0;
      return ok(
        batch({
          batchId: 15,
          type: "DEBT_REMINDER",
          title: "Nhắc nợ phí Kỳ thu tháng 11/2026",
          status: "COMPLETED",
          totalTargets: 2,
          sentCount: 2,
          failedCount: 0,
          skippedCount: 0,
          skippedHouseholds: [],
        }),
      );
    }
  }, as("ACCOUNTANT"));
  app("/thong-bao-da-gui/15");
  expect(
    await screen.findByRole("heading", {
      name: "Nhắc nợ phí Kỳ thu tháng 11/2026",
    }),
  ).toBeInTheDocument();
  expect(
    await screen.findByText("Lỗi kết nối kênh gửi thông báo"),
  ).toBeInTheDocument();
  expect(screen.getByText("Chưa đọc")).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "Gửi lại các hộ lỗi" }));
  expect(
    await screen.findByText("Đã gửi lại thành công cho các hộ gửi lỗi."),
  ).toBeInTheDocument();
  await waitFor(() =>
    expect(
      screen.queryByText("Lỗi kết nối kênh gửi thông báo"),
    ).not.toBeInTheDocument(),
  );
  expect(
    screen.queryByRole("button", { name: "Gửi lại các hộ lỗi" }),
  ).not.toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
});

it("navigation shows the unread badge for residents and the new menus per role", async () => {
  server(
    (p, m, b, url) =>
      p === "/me/notifications" && url.searchParams.get("unreadOnly") === "true"
        ? ok({ ...page([notice()]), totalElements: 3 })
        : undefined,
    as("RESIDENT"),
  );
  const view = app("/");
  expect(
    await screen.findByLabelText("3 thông báo chưa đọc"),
  ).toBeInTheDocument();
  const nav = screen.getByRole("navigation", { name: "Điều hướng chính" });
  expect(
    within(nav).getByRole("link", { name: /Chuyển khoản & mã QR/ }),
  ).toHaveAttribute("href", "/chuyen-khoan");
  expect(
    within(nav).queryByRole("link", { name: /Thông báo đã gửi/ }),
  ).not.toBeInTheDocument();
  view.unmount();
  sessionStorage.clear();

  server(undefined, as("ACCOUNTANT"));
  app("/");
  const managerNav = await screen.findByRole("navigation", {
    name: "Điều hướng chính",
  });
  expect(
    await within(managerNav).findByRole("link", { name: /Thông báo đã gửi/ }),
  ).toHaveAttribute("href", "/thong-bao-da-gui");
  expect(
    within(managerNav).getByRole("link", { name: /Tài khoản ngân hàng/ }),
  ).toHaveAttribute("href", "/tai-khoan-ngan-hang");
});
