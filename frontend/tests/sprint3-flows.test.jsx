import React from "react";
import { beforeEach, expect, it, vi } from "vitest";
import {
  configure,
  fireEvent,
  screen,
  waitFor,
  within,
} from "@testing-library/react";
import { account, app, fail, ok, page, server, writes } from "./helpers";
import { ApiError, download, parseFilename, upload } from "../src/api/http";

configure({ asyncUtilTimeout: 4000 });
// Nhận nhãn (chuỗi/regex) hoặc chính phần tử input.
const fill = (target, value) =>
  fireEvent.change(
    target instanceof HTMLElement ? target : screen.getByLabelText(target),
    { target: { value } },
  );
const as = (...roles) => ({ ...account, roles });
const fileResponse = (filename, extra = {}) => ({
  status: 200,
  ok: true,
  headers: {
    get: (name) =>
      ({
        "content-type": "application/pdf",
        "content-disposition": `attachment; filename="${filename}"`,
        "x-export-id": "77",
        ...extra,
      })[name.toLowerCase()] || null,
  },
  blob: async () => new Blob(["file"]),
  json: async () => {
    throw new Error("not json");
  },
});
const calls = (fetcher, part) =>
  fetcher.mock.calls
    .map(([url, options]) => ({ url: new URL(url), options }))
    .filter(({ url }) => url.pathname.includes(part));

beforeEach(() => {
  // jsdom không có createObjectURL và không điều hướng được khi click thẻ <a download>.
  URL.createObjectURL = vi.fn(() => "blob:test");
  URL.revokeObjectURL = vi.fn();
  vi.spyOn(HTMLAnchorElement.prototype, "click").mockImplementation(() => {});
});

// ---------- http helpers ----------
it("download saves the file, reads filename*/export headers and sends Bearer", async () => {
  sessionStorage.setItem("bluemoon_access_token", "test-session");
  const fetcher = vi.fn().mockResolvedValue(
    fileResponse("BaoCao.pdf", {
      "content-disposition":
        "attachment; filename=\"BaoCao.pdf\"; filename*=UTF-8''B%C3%A1o%20c%C3%A1o.pdf",
      "x-document-status": "DRAFT",
    }),
  );
  vi.stubGlobal("fetch", fetcher);
  const result = await download("/reports/fee-collection/export", {
    format: "PDF",
    feeCategoryId: "",
  });
  expect(result).toEqual({
    filename: "Báo cáo.pdf",
    exportId: "77",
    documentStatus: "DRAFT",
  });
  const [url, options] = fetcher.mock.calls[0];
  expect(new URL(url).searchParams.get("format")).toBe("PDF");
  expect(new URL(url).searchParams.has("feeCategoryId")).toBe(false);
  expect(options.headers.Authorization).toBe("Bearer test-session");
  expect(HTMLAnchorElement.prototype.click).toHaveBeenCalled();
  expect(parseFilename('attachment; filename="a.xlsx"')).toBe("a.xlsx");
});
it("download turns a JSON error body into ApiError instead of saving a file", async () => {
  vi.stubGlobal(
    "fetch",
    vi.fn().mockResolvedValue({
      status: 422,
      ok: false,
      headers: { get: () => "application/json" },
      json: async () => ({
        success: false,
        code: "REPORT_TOO_LARGE",
        details: { rowCount: 30000, maxRows: 20000 },
      }),
    }),
  );
  const error = await download("/x/export", {}).catch((e) => e);
  expect(error).toBeInstanceOf(ApiError);
  expect(error.code).toBe("REPORT_TOO_LARGE");
  expect(error.message).toMatch(/quá lớn/);
  expect(HTMLAnchorElement.prototype.click).not.toHaveBeenCalled();
});
it("upload posts FormData without a manual Content-Type and unwraps data", async () => {
  sessionStorage.setItem("bluemoon_access_token", "test-session");
  const fetcher = vi.fn().mockResolvedValue(ok({ successCount: 1 }));
  vi.stubGlobal("fetch", fetcher);
  const fd = new FormData();
  fd.append("serviceType", "WATER");
  expect(await upload("/billing-periods/5/utility-charges/import", fd)).toEqual(
    { successCount: 1 },
  );
  const [, options] = fetcher.mock.calls[0];
  expect(options.method).toBe("POST");
  expect(options.body).toBe(fd);
  expect(options.headers["Content-Type"]).toBeUndefined();
  expect(options.headers.Authorization).toBe("Bearer test-session");
});

// ---------- US-29 ----------
const period = {
  id: 5,
  code: "KY_2026_11",
  name: "Kỳ thu tháng 11/2026",
  startDate: "2026-11-01",
  endDate: "2026-11-30",
  status: "OPEN",
};
const chargeRow = (overrides = {}) => ({
  chargeId: null,
  householdId: 1,
  householdCode: "H001",
  apartmentNo: "A101",
  floor: 1,
  headFullName: "Nguyễn Văn An",
  entryStatus: "NOT_ENTERED",
  previousIndex: null,
  currentIndex: null,
  suggestedPreviousIndex: null,
  quantity: null,
  amount: null,
  providerReference: null,
  receivableId: null,
  paidAmount: 0,
  locked: false,
  note: null,
  version: null,
  updatedAt: null,
  ...overrides,
});
const charges = (rows, overrides = {}) => ({
  billingPeriodId: 5,
  billingPeriodCode: "KY_2026_11",
  billingPeriodStatus: "OPEN",
  editable: true,
  serviceType: "ELECTRICITY",
  inputMode: "FIXED_AMOUNT",
  charges: page(rows),
  ...overrides,
});
const utilitySummary = (status = "OPEN") => ({
  billingPeriodId: 5,
  billingPeriodCode: "KY_2026_11",
  billingPeriodStatus: status,
  totalActiveHouseholds: 2,
  services: [
    {
      serviceType: "ELECTRICITY",
      providerName: "EVN Hà Nội",
      enteredCount: 1,
      notEnteredCount: 1,
      totalAmount: 423468,
      totalPaid: 0,
      totalOutstanding: 423468,
    },
  ],
});
const twoRows = [
  chargeRow({
    chargeId: 801,
    entryStatus: "ENTERED",
    amount: 400000,
    version: 0,
    receivableId: 1501,
  }),
  chargeRow({
    householdId: 2,
    householdCode: "H002",
    apartmentNo: "A102",
    headFullName: "Lê Văn Bình",
  }),
];
function utilityServer(extra = () => undefined, data = charges(twoRows)) {
  return server((p, m, b, url) => {
    const custom = extra(p, m, b, url);
    if (custom) return custom;
    if (p === "/billing-periods") return ok(page([period]));
    if (p === "/billing-periods/5/utility-charges/summary")
      return ok(utilitySummary(data.billingPeriodStatus));
    if (p === "/billing-periods/5/utility-charges" && m === "GET")
      return ok(data);
    return undefined;
  }, as("ACCOUNTANT"));
}

it("US29 AC1/AC4 accountant enters provider amounts for two households and saves the batch", async () => {
  const fetcher = utilityServer((p, m, b) => {
    if (p === "/billing-periods/5/utility-charges" && m === "PUT") {
      expect(b).toEqual({
        serviceType: "ELECTRICITY",
        items: [
          {
            householdId: 1,
            amount: 423468,
            providerReference: null,
            note: null,
            expectedVersion: 0,
          },
          {
            householdId: 2,
            amount: 282096,
            providerReference: "EVN-T11-PD0012346",
            note: null,
            expectedVersion: null,
          },
        ],
      });
      return ok({ savedCount: 2, items: [] });
    }
    return undefined;
  });
  app("/thu-ho");
  fill(await screen.findByLabelText("Số tiền hộ H001"), "423468");
  fill(screen.getByLabelText("Số tiền hộ H002"), "282096");
  fill(screen.getByLabelText("providerReference hộ H002"), "EVN-T11-PD0012346");
  fireEvent.click(screen.getByRole("button", { name: /Lưu 2 thay đổi/ }));
  expect(await screen.findByText(/Đã lưu 2 khoản thu hộ/)).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
  // Accountant không thấy nút cấu hình (chỉ BQT).
  expect(
    screen.queryByRole("button", { name: /Cấu hình thu hộ/ }),
  ).not.toBeInTheDocument();
});

it("US29 AC2 rejects negative and non-numeric amounts on the grid and shows server cell errors", async () => {
  const fetcher = utilityServer((p, m) => {
    if (p === "/billing-periods/5/utility-charges" && m === "PUT")
      return fail("VALIDATION_ERROR", 400, {
        "items[1].amount": "Số tiền phải là số",
      });
    return undefined;
  });
  app("/thu-ho");
  fill(await screen.findByLabelText("Số tiền hộ H001"), "-5");
  fill(screen.getByLabelText("Số tiền hộ H002"), "abc");
  fireEvent.click(screen.getByRole("button", { name: /Lưu 2 thay đổi/ }));
  expect(await screen.findByText("Số tiền không được âm")).toBeInTheDocument();
  expect(screen.getByText("Số tiền phải là số")).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  // Client hợp lệ nhưng server từ chối: lỗi gắn đúng ô theo items[i].field.
  fill(screen.getByLabelText("Số tiền hộ H001"), "100");
  fill(screen.getByLabelText("Số tiền hộ H002"), "200");
  fireEvent.click(screen.getByRole("button", { name: /Lưu 2 thay đổi/ }));
  await waitFor(() => expect(writes(fetcher)).toHaveLength(1));
  const cell = (await screen.findByText("Số tiền phải là số")).closest("td");
  expect(within(cell).getByLabelText("Số tiền hộ H002")).toHaveAttribute(
    "aria-invalid",
    "true",
  );
  expect(screen.getByLabelText("Số tiền hộ H001")).toHaveAttribute(
    "aria-invalid",
    "false",
  );
});

it("US29 AC3 locks the grid and shows the period status when the period is closed", async () => {
  const fetcher = utilityServer(
    undefined,
    charges(twoRows, { billingPeriodStatus: "CLOSED", editable: false }),
  );
  app("/thu-ho");
  expect(await screen.findByLabelText("Số tiền hộ H001")).toBeDisabled();
  expect(screen.getByLabelText("Số tiền hộ H002")).toBeDisabled();
  expect(
    screen.getByText(/không thể nhập hoặc sửa khoản thu hộ/),
  ).toBeInTheDocument();
  expect(screen.getAllByText("Đã đóng sổ").length).toBeGreaterThan(0);
  expect(screen.getByRole("button", { name: /Import Excel/ })).toBeDisabled();
  expect(screen.queryByRole("button", { name: "Xóa" })).not.toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
});

it("US29 shows the server period error when saving is refused and locks paid rows", async () => {
  utilityServer(
    (p, m) => {
      if (p === "/billing-periods/5/utility-charges" && m === "PUT")
        return fail("PERIOD_CLOSED", 422, {}, { billingPeriodId: 5 });
      return undefined;
    },
    charges([
      chargeRow({
        chargeId: 801,
        entryStatus: "ENTERED",
        amount: 400000,
        paidAmount: 400000,
        locked: true,
        version: 1,
      }),
      twoRows[1],
    ]),
  );
  app("/thu-ho");
  expect(await screen.findByLabelText("Số tiền hộ H001")).toBeDisabled();
  expect(screen.getByText("Đã thu tiền")).toBeInTheDocument();
  fill(screen.getByLabelText("Số tiền hộ H002"), "1000");
  fireEvent.click(screen.getByRole("button", { name: /Lưu 1 thay đổi/ }));
  expect(await screen.findByText(/Kỳ thu đã đóng sổ/)).toBeInTheDocument();
});

it("US29 prompts BQT to configure a service that has no rate and imports a file as dry run", async () => {
  let configured = false;
  const fetcher = server((p, m, b) => {
    if (p === "/billing-periods") return ok(page([period]));
    if (p === "/billing-periods/5/utility-charges/summary")
      return ok(utilitySummary());
    if (p === "/billing-periods/5/utility-charges" && m === "GET")
      return configured
        ? ok(charges(twoRows))
        : fail(
            "UTILITY_RATE_NOT_CONFIGURED",
            422,
            {},
            {
              serviceType: "ELECTRICITY",
            },
          );
    if (p === "/utility-rates") return ok([]);
    if (p === "/fee-categories")
      return ok([
        {
          id: 21,
          code: "DIEN",
          name: "Tiền điện (thu hộ)",
          feeKind: "MANDATORY",
        },
      ]);
    if (p === "/utility-rates/ELECTRICITY" && m === "PUT") {
      expect(b).toMatchObject({
        feeCategoryId: 21,
        inputMode: "FIXED_AMOUNT",
        pricingModel: null,
        tiers: [],
        isActive: true,
      });
      configured = true;
      return ok({ serviceType: "ELECTRICITY", ...b });
    }
    if (p === "/billing-periods/5/utility-charges/import") {
      expect(b).toBeInstanceOf(FormData);
      expect(b.get("serviceType")).toBe("ELECTRICITY");
      expect(b.get("dryRun")).toBe("true");
      return ok({
        dryRun: true,
        serviceType: "ELECTRICITY",
        totalRows: 2,
        successCount: 1,
        failedCount: 1,
        errors: [
          {
            rowNumber: 3,
            householdCode: "H002",
            field: "amount",
            message: "Số tiền không được âm",
          },
        ],
      });
    }
    return undefined;
  }, as("BQT"));
  app("/thu-ho");
  expect(
    await screen.findByText(/Chưa cấu hình dịch vụ Tiền điện/),
  ).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "Cấu hình ngay" }));
  const dialog = await screen.findByRole("dialog");
  fill(await within(dialog).findByLabelText(/Danh mục phí/), "21");
  fireEvent.click(within(dialog).getByRole("button", { name: "Lưu cấu hình" }));
  expect(
    await screen.findByText(/Đã lưu cấu hình Tiền điện/),
  ).toBeInTheDocument();
  expect(await screen.findByLabelText("Số tiền hộ H001")).toBeEnabled();
  fireEvent.click(screen.getByRole("button", { name: /Import Excel/ }));
  const importDialog = await screen.findByRole("dialog");
  const file = new File(["x"], "dien.xlsx");
  fireEvent.change(within(importDialog).getByLabelText(/File Excel/), {
    target: { files: [file] },
  });
  fireEvent.click(
    within(importDialog).getByRole("button", { name: "Kiểm tra file" }),
  );
  expect(
    await within(importDialog).findByText(/1 dòng hợp lệ, 1 dòng lỗi/),
  ).toBeInTheDocument();
  expect(
    within(importDialog).getByText("Số tiền không được âm"),
  ).toBeInTheDocument();
  expect(calls(fetcher, "/import")).toHaveLength(1);
});

// ---------- US-33 ----------
const feedback = (overrides = {}) => ({
  id: 210,
  code: "GY-202612-0015",
  feedbackType: "SERVICE_RATING",
  category: "CLEANING",
  rating: 2,
  title: "Vệ sinh hành lang tầng 3 chưa đảm bảo",
  content: "Hành lang tầng 3 khu A thường có rác tồn đọng vào cuối tuần.",
  attachmentUrls: [],
  sender: {
    userId: 37,
    fullName: "Nguyễn Văn Tuấn",
    role: "RESIDENT",
    household: { id: 3, householdCode: "H003", apartmentNo: "A302" },
  },
  status: "NEW",
  responses: [],
  createdAt: "2026-12-08T03:20:00Z",
  ...overrides,
});

it("US33 AC3 refuses an empty feedback, AC1 sends a valid one without sender fields", async () => {
  const fetcher = server((p, m, b) => {
    if (p === "/me/feedbacks" && m === "GET") return ok(page([]));
    if (p === "/me/feedbacks" && m === "POST") {
      expect(b).toEqual({
        feedbackType: "SERVICE_RATING",
        category: "CLEANING",
        rating: 2,
        title: null,
        content: "Hành lang tầng 3 còn rác.",
        attachmentUrls: [],
      });
      return ok(feedback(), 201);
    }
    return undefined;
  }, as("RESIDENT"));
  app("/gop-y");
  fireEvent.click(await screen.findByRole("button", { name: /Gửi góp ý/ }));
  const dialog = await screen.findByRole("dialog");
  fill(/Hạng mục dịch vụ/, "CLEANING");
  fill(/Nội dung/, "   ");
  fireEvent.click(within(dialog).getByRole("button", { name: "Gửi góp ý" }));
  expect(
    await within(dialog).findByText("Nội dung góp ý không được để trống"),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  // Đánh giá dịch vụ bắt buộc chọn số sao.
  fill(/^Loại/, "SERVICE_RATING");
  fill(/Nội dung/, "Hành lang tầng 3 còn rác.");
  fireEvent.click(within(dialog).getByRole("button", { name: "Gửi góp ý" }));
  expect(
    await within(dialog).findByText("Vui lòng chọn số sao đánh giá"),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  fill(/Đánh giá/, "2");
  fireEvent.click(within(dialog).getByRole("button", { name: "Gửi góp ý" }));
  expect(
    await screen.findByText(/Gửi góp ý thành công \(mã GY-202612-0015\)/),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
});

it("US33 AC5 reopened feedback is read-only with sender and sent time intact", async () => {
  const fetcher = server((p) => {
    if (p === "/me/feedbacks/210")
      return ok(
        feedback({
          status: "IN_PROGRESS",
          responses: [
            {
              id: 55,
              content: "BQT đã yêu cầu đơn vị vệ sinh bổ sung ca dọn.",
              responderName: "Ban quản trị",
              createdAt: "2026-12-09T02:00:00Z",
            },
          ],
        }),
      );
    return undefined;
  }, as("RESIDENT"));
  app("/gop-y/210");
  expect(
    await screen.findByText(
      "Hành lang tầng 3 khu A thường có rác tồn đọng vào cuối tuần.",
    ),
  ).toBeInTheDocument();
  expect(screen.getByText(/Nguyễn Văn Tuấn/)).toBeInTheDocument();
  expect(screen.getByText("H003 · A302")).toBeInTheDocument();
  expect(screen.getByText(/BQT đã yêu cầu đơn vị vệ sinh/)).toBeInTheDocument();
  expect(screen.getByText(/không thể chỉnh sửa/)).toBeInTheDocument();
  expect(
    screen.queryByRole("button", { name: /Sửa|Xóa|Đổi trạng thái|phản hồi/i }),
  ).not.toBeInTheDocument();
  expect(screen.queryByRole("textbox")).not.toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
});

it("US33 AC2 BQT sees every feedback with its sender, responds and must give a reason to reject", async () => {
  const fetcher = server((p, m, b) => {
    if (p === "/feedbacks/statistics")
      return ok({
        totalFeedbacks: 42,
        ratedCount: 30,
        averageRating: 3.5,
        byStatus: { NEW: 6, IN_PROGRESS: 9, RESOLVED: 24, REJECTED: 3 },
        byCategory: [
          {
            category: "CLEANING",
            count: 11,
            ratedCount: 9,
            averageRating: 3.1,
          },
        ],
        averageResolutionHours: 31.5,
      });
    if (p === "/feedbacks" && m === "GET")
      return ok(
        page([
          {
            ...feedback(),
            contentPreview: "Hành lang tầng 3 khu A...",
            responseCount: 0,
          },
        ]),
      );
    if (p === "/feedbacks/210" && m === "GET") return ok(feedback());
    if (p === "/feedbacks/210/responses") {
      expect(b).toEqual({
        content: "Đã tiếp nhận.",
        isInternal: false,
        newStatus: "IN_PROGRESS",
      });
      return ok(
        feedback({
          status: "IN_PROGRESS",
          responses: [
            {
              id: 56,
              content: "Đã tiếp nhận.",
              responderName: "Nguyễn Quản Trị",
              isInternal: false,
              createdAt: "2026-12-09T02:00:00Z",
            },
          ],
        }),
        201,
      );
    }
    if (p === "/feedbacks/210/status") {
      expect(b).toEqual({ status: "REJECTED", reason: "Trùng góp ý cũ" });
      return ok(feedback({ status: "REJECTED" }));
    }
    return undefined;
  }, as("BQT"));
  app("/quan-ly-gop-y");
  expect(await screen.findByText(/Nguyễn Văn Tuấn/)).toBeInTheDocument();
  expect(screen.getByText(/H003 · A302/)).toBeInTheDocument();
  expect(await screen.findByText("3,5 / 5")).toBeInTheDocument();
  fireEvent.click(
    screen.getByRole("link", { name: "Vệ sinh hành lang tầng 3 chưa đảm bảo" }),
  );
  fill(await screen.findByLabelText(/Nội dung phản hồi/), "Đã tiếp nhận.");
  fill(/Chuyển trạng thái/, "IN_PROGRESS");
  fireEvent.click(screen.getByRole("button", { name: "Gửi phản hồi" }));
  expect(await screen.findByText("Đã gửi phản hồi.")).toBeInTheDocument();
  expect(screen.getByText("Đang xử lý")).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "Đổi trạng thái" }));
  const dialog = await screen.findByRole("dialog");
  fill(/Trạng thái mới/, "REJECTED");
  fireEvent.click(within(dialog).getByRole("button", { name: "Cập nhật" }));
  expect(
    await within(dialog).findByText("Vui lòng nhập lý do từ chối"),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
  fill(/Lý do/, "Trùng góp ý cũ");
  fireEvent.click(within(dialog).getByRole("button", { name: "Cập nhật" }));
  expect(
    await screen.findByText("Đã cập nhật trạng thái xử lý."),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(2);
});

// ---------- US-34 ----------
const zeroKpi = {
  totalHouseholds: 0,
  paidHouseholdsCount: 0,
  partiallyPaidHouseholdsCount: 0,
  unpaidHouseholdsCount: 0,
  overdueHouseholdsCount: 0,
  totalAmountDue: 0,
  totalAmountPaid: 0,
  totalOutstandingAmount: 0,
  completionRate: 0.0,
  householdCompletionRate: 0.0,
};
const overview = (overrides = {}) => ({
  asOfDate: "2026-12-08",
  scope: { type: "PERIOD", label: "Kỳ thu tháng 11/2026" },
  hasData: true,
  kpi: {
    ...zeroKpi,
    totalHouseholds: 120,
    paidHouseholdsCount: 85,
    totalAmountDue: 85000000,
    totalAmountPaid: 68000000,
    totalOutstandingAmount: 17000000,
    completionRate: 80.0,
    householdCompletionRate: 70.8,
  },
  comparisonWithPrevious: {
    label: "Kỳ thu tháng 10/2026",
    completionRate: 86.5,
    completionRateChange: -6.5,
  },
  byFeeCategory: [
    {
      feeCategoryId: 21,
      feeCategoryName: "Tiền điện (thu hộ)",
      isCollectionOnBehalf: true,
      totalDue: 15000000,
      totalPaid: 10500000,
      outstanding: 4500000,
      completionRate: 70.0,
    },
  ],
  collectionsThisMonth: {
    month: "2026-12",
    totalCollected: 12350000,
    receiptCount: 38,
    byPaymentMethod: [
      { paymentMethod: "CASH", amount: 8200000, receiptCount: 27 },
    ],
  },
  debtAging: {
    totalOutstanding: 21950000,
    buckets: [{ bucket: "DAYS_1_30", amount: 17000000, householdCount: 35 }],
  },
  ...overrides,
});
function dashboardServer(data, user = as("ACCOUNTANT")) {
  return server((p, m, b, url) => {
    if (p === "/billing-periods") return ok(page([period]));
    if (p === "/dashboard/fee-overview") return ok(data);
    if (p === "/dashboard/fee-statistics")
      return ok({
        granularity: url.searchParams.get("granularity"),
        items: [
          {
            label:
              url.searchParams.get("granularity") === "YEAR"
                ? "2026"
                : "11/2026",
            periodCount: 1,
            totalAmountDue: 85000000,
            totalAmountPaid: 68000000,
            totalOutstandingAmount: 17000000,
            completionRate: 80.0,
          },
        ],
        totals: {
          totalAmountDue: 85000000,
          totalAmountPaid: 68000000,
          totalOutstandingAmount: 17000000,
          completionRate: 80.0,
        },
      });
    if (p === "/dashboard/top-debtors") return ok([]);
    return undefined;
  }, user);
}

it("US34 AC1/AC4 shows collected, outstanding and completion rate, with month and year statistics", async () => {
  const fetcher = dashboardServer(overview());
  app("/tong-quan-thu-phi");
  expect((await screen.findAllByText("68.000.000 đ")).length).toBeGreaterThan(
    0,
  );
  expect(screen.getAllByText("17.000.000 đ").length).toBeGreaterThan(0);
  expect(await screen.findByText("Tiền điện (thu hộ)")).toBeInTheDocument();
  expect(screen.getByText("Thu hộ")).toBeInTheDocument();
  expect(screen.getByText(/-6,5 điểm %/)).toBeInTheDocument();
  expect((await screen.findAllByText("11/2026")).length).toBeGreaterThan(0);
  fireEvent.click(screen.getByRole("tab", { name: "Theo năm" }));
  await waitFor(() =>
    expect(
      calls(fetcher, "/dashboard/fee-statistics").some(
        ({ url }) => url.searchParams.get("granularity") === "YEAR",
      ),
    ).toBe(true),
  );
  // Chọn theo tháng: gửi year + month, không gửi billingPeriodId.
  fill("Phạm vi", "MONTH");
  await waitFor(() => {
    const last = calls(fetcher, "/dashboard/fee-overview").at(-1).url;
    expect(last.searchParams.get("month")).toBeTruthy();
    expect(last.searchParams.get("year")).toMatch(/^\d{4}$/);
    expect(last.searchParams.has("billingPeriodId")).toBe(false);
  });
});

it("US34 AC2 a period without transactions shows zeros with a note, not an error", async () => {
  dashboardServer(
    overview({
      hasData: false,
      kpi: zeroKpi,
      comparisonWithPrevious: null,
      byFeeCategory: [],
    }),
  );
  app("/tong-quan-thu-phi");
  const note = await screen.findByText(
    /Chưa có dữ liệu thu trong phạm vi đã chọn/,
  );
  expect(note.closest(".alert")).toHaveClass("alert-info");
  expect(document.querySelector(".alert-danger")).toBeNull();
  expect(screen.getByText("Tổng phải thu").parentElement).toHaveTextContent(
    "0 đ",
  );
  expect(screen.getByText("Chưa có khoản phải thu")).toBeInTheDocument();
});

it("US34 AC3 resident cannot open the building-wide dashboard", async () => {
  const fetcher = server(undefined, as("RESIDENT"));
  app("/tong-quan-thu-phi");
  expect(
    await screen.findByText("Không có quyền truy cập"),
  ).toBeInTheDocument();
  expect(calls(fetcher, "/dashboard")).toHaveLength(0);
});

// ---------- US-35 ----------
const feeReport = {
  reportType: "FEE_SUMMARY",
  title: "BÁO CÁO TỔNG HỢP THU PHÍ TỪ 01/11/2026 ĐẾN 30/11/2026",
  generatedAt: "2026-12-08T04:00:00Z",
  generatedBy: "Trần Thị Kế Toán",
  summary: {
    billingPeriods: [{ id: 5, code: "KY_2026_11" }],
    totalHouseholds: 120,
    totalAmountDue: 85000000,
    totalAmountPaid: 68000000,
    totalOutstandingAmount: 17000000,
    completionRate: 80.0,
  },
  byMonth: [],
  reconciliation: {
    receivableCount: 472,
    receiptDetailTotal: 68000000,
    matched: true,
  },
  rows: page([
    {
      feeCategoryId: 1,
      feeCategoryName: "Phí quản lý vận hành",
      feeKind: "MANDATORY",
      householdCount: 120,
      totalDue: 48000000,
      totalPaid: 40800000,
      outstanding: 7200000,
      completionRate: 85.0,
    },
    {
      feeCategoryId: 9,
      feeCategoryName: "Quỹ khuyến học",
      feeKind: "VOLUNTARY",
      householdCount: 14,
      totalDue: null,
      totalPaid: 2100000,
      outstanding: null,
      completionRate: null,
    },
  ]),
};

it("US35 AC3 warns on an invalid range; AC1/AC2 export is enabled only after generating and reuses its params", async () => {
  const fetcher = server((p, m, b, url) => {
    if (p === "/fee-categories") return ok([]);
    if (p === "/reports/fee-collection") {
      expect(url.searchParams.get("fromDate")).toBe("2026-11-01");
      expect(url.searchParams.get("toDate")).toBe("2026-11-30");
      expect(url.searchParams.get("reportType")).toBe("FEE_SUMMARY");
      return ok(feeReport);
    }
    if (p === "/reports/fee-collection/export")
      return fileResponse("BaoCaoTongHopThuPhi_20261101-20261130_20261208.pdf");
    return undefined;
  }, as("ACCOUNTANT"));
  app("/bao-cao-thu-phi");
  const pdf = await screen.findByRole("button", { name: /Xuất PDF/ });
  expect(pdf).toBeDisabled();
  expect(screen.getByRole("button", { name: /Xuất Excel/ })).toBeDisabled();
  fill(/Từ ngày/, "2026-11-30");
  fill(/Đến ngày/, "2026-11-01");
  fireEvent.click(screen.getByRole("button", { name: /Lập báo cáo/ }));
  expect(
    await screen.findByText(
      "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc",
    ),
  ).toBeInTheDocument();
  expect(
    screen.getByText("Khoảng thời gian không hợp lệ, vui lòng chọn lại."),
  ).toBeInTheDocument();
  expect(calls(fetcher, "/reports")).toHaveLength(0);
  expect(pdf).toBeDisabled();
  fill(/Từ ngày/, "2026-11-01");
  fill(/Đến ngày/, "2026-11-30");
  fireEvent.click(screen.getByRole("button", { name: /Lập báo cáo/ }));
  expect(
    await screen.findByText(/BÁO CÁO TỔNG HỢP THU PHÍ TỪ 01\/11\/2026/),
  ).toBeInTheDocument();
  expect(screen.getByText("85.000.000 đ")).toBeInTheDocument();
  expect(screen.getByText("Phí quản lý vận hành")).toBeInTheDocument();
  expect(screen.getByText("Khớp 100%")).toBeInTheDocument();
  await waitFor(() => expect(pdf).toBeEnabled());
  // Sửa form sau khi lập không làm đổi tham số của file xuất.
  fill(/Đến ngày/, "2026-12-31");
  fireEvent.click(pdf);
  expect(
    await screen.findByText(/Đã tải file BaoCaoTongHopThuPhi/),
  ).toBeInTheDocument();
  const exported = calls(fetcher, "/reports/fee-collection/export")[0].url;
  expect(exported.searchParams.get("format")).toBe("PDF");
  expect(exported.searchParams.get("fromDate")).toBe("2026-11-01");
  expect(exported.searchParams.get("toDate")).toBe("2026-11-30");
  expect(exported.searchParams.get("reportType")).toBe("FEE_SUMMARY");
  expect(exported.searchParams.has("page")).toBe(false);
});

it("US35 AC4 resident cannot open the fee report", async () => {
  const fetcher = server(undefined, as("RESIDENT"));
  app("/bao-cao-thu-phi");
  expect(
    await screen.findByText("Không có quyền truy cập"),
  ).toBeInTheDocument();
  expect(calls(fetcher, "/reports")).toHaveLength(0);
});

// ---------- US-36 ----------
const donationStats = (overrides = {}) => ({
  campaignId: 10,
  code: "QUY_VI_NGUOI_NGHEO_2026",
  title: "Đợt vận động Quỹ Vì Người Nghèo 2026",
  status: "OPEN",
  ended: false,
  startDate: "2026-11-20",
  endDate: "2026-12-20",
  targetAmount: 50000000,
  totalCollected: 12500000,
  completionRate: 25.0,
  donationCount: 25,
  householdDonorCount: 22,
  externalDonationCount: 2,
  totalActiveHouseholds: 120,
  householdParticipationRate: 18.3,
  totalHandedOver: 0,
  availableToHandover: 12500000,
  canExportHandover: false,
  canExportDraft: true,
  warning:
    "Đợt vận động chưa kết thúc, chỉ có thể xuất bản nháp biên bản giao nhận",
  byFloor: [
    { floor: 1, totalHouseholds: 10, donatedHouseholds: 3, amount: 1500000 },
  ],
  byDate: [{ date: "2026-11-23", donationCount: 6, amount: 3100000 }],
  topDonors: [],
  ...overrides,
});
function donationServer(stats, extra = () => undefined, handovers = []) {
  return server((p, m, b, url) => {
    const custom = extra(p, m, b, url);
    if (custom) return custom;
    if (p === "/donation-campaigns/10/statistics") return ok(stats);
    if (p === "/donation-campaigns/10/handovers" && m === "GET")
      return ok(handovers);
    return undefined;
  }, as("BQT"));
}

it("US36 AC1/AC4 open campaign shows totals, warns and only allows a draft export", async () => {
  const fetcher = donationServer(donationStats(), (p) => {
    if (p === "/donation-campaigns/10/handover-draft/export")
      return fileResponse("BienBanGiaoNhan_NHAP_QUY_VI_NGUOI_NGHEO_2026.pdf", {
        "x-document-status": "DRAFT",
      });
    return undefined;
  });
  app("/van-dong/10/thong-ke");
  expect((await screen.findAllByText("12.500.000 đ")).length).toBeGreaterThan(
    0,
  );
  expect(screen.getByText("22 hộ")).toBeInTheDocument();
  expect(
    screen.getByText(/Đợt vận động chưa kết thúc, chỉ có thể xuất bản nháp/),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("button", { name: /Lập biên bản chính thức/ }),
  ).toBeDisabled();
  fireEvent.click(screen.getByRole("button", { name: "Xuất bản nháp PDF" }));
  expect(
    await screen.findByText(/Đã tải file BienBanGiaoNhan_NHAP/),
  ).toBeInTheDocument();
  expect(
    calls(fetcher, "/handover-draft/export")[0].url.searchParams.get("format"),
  ).toBe("PDF");
});

it("US36 AC3 a campaign without donations shows 0 and disables every handover export", async () => {
  const fetcher = donationServer(
    donationStats({
      ended: true,
      status: "CLOSED",
      totalCollected: 0,
      donationCount: 0,
      householdDonorCount: 0,
      householdParticipationRate: 0,
      availableToHandover: 0,
      canExportDraft: false,
      warning: null,
      byFloor: [],
      byDate: [],
    }),
  );
  app("/van-dong/10/thong-ke");
  expect(await screen.findByText("0 hộ")).toBeInTheDocument();
  expect(
    screen.getByText(/chưa có khoản đóng góp nào nên không thể xuất biên bản/),
  ).toBeInTheDocument();
  expect(
    screen.getByRole("button", { name: /Lập biên bản chính thức/ }),
  ).toBeDisabled();
  expect(
    screen.getByRole("button", { name: "Xuất bản nháp PDF" }),
  ).toBeDisabled();
  expect(
    screen.getByRole("button", { name: "Xuất bản nháp Word" }),
  ).toBeDisabled();
  expect(writes(fetcher)).toHaveLength(0);
});

it("US36 AC2 ended campaign: BQT creates the official handover, exports its PDF and cancels with a reason", async () => {
  const handover = {
    id: 3,
    code: "BBGN-202612-0001",
    handoverDate: "2026-12-07",
    amount: 12500000,
    receiverOrganization: "Ban Công tác Mặt trận khu dân cư số 5",
    status: "ACTIVE",
    createdByName: "Nguyễn Quản Trị",
    createdAt: "2026-12-07T02:30:00Z",
  };
  let list = [];
  const fetcher = donationServer(
    donationStats({
      ended: true,
      status: "CLOSED",
      startDate: "2020-01-01",
      endDate: "2026-11-30",
      canExportHandover: true,
      warning: null,
    }),
    (p, m, b) => {
      if (p === "/donation-campaigns/10/handovers" && m === "GET")
        return ok(list);
      if (p === "/donation-campaigns/10/handovers" && m === "POST") {
        expect(b).toMatchObject({
          amount: 12500000,
          location: "Văn phòng BQT",
          delivererRepresentative: "Nguyễn Quản Trị",
          receiverOrganization: "Ban Công tác Mặt trận khu dân cư số 5",
          receiverRepresentative: "Phạm Thị Hoa",
          receiverPosition: "Trưởng ban",
          witnesses: [],
        });
        list = [handover];
        return ok(handover, 201);
      }
      if (p === "/donation-handovers/3/export")
        return fileResponse("BienBanGiaoNhan_BBGN-202612-0001.pdf", {
          "x-document-status": "OFFICIAL",
        });
      if (p === "/donation-handovers/3/cancel") {
        expect(b).toEqual({ reason: "Sai số tiền" });
        list = [{ ...handover, status: "CANCELLED" }];
        return ok(list[0]);
      }
      return undefined;
    },
  );
  app("/van-dong/10/thong-ke");
  fireEvent.click(
    await screen.findByRole("button", { name: /Lập biên bản chính thức/ }),
  );
  let dialog = await screen.findByRole("dialog");
  fireEvent.click(within(dialog).getByRole("button", { name: "Lập biên bản" }));
  expect(
    await within(dialog).findByText("Vui lòng nhập đơn vị nhận"),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
  fill(/Địa điểm giao nhận/, "Văn phòng BQT");
  fill(/Đơn vị nhận/, "Ban Công tác Mặt trận khu dân cư số 5");
  fill(/Đại diện bên nhận/, "Phạm Thị Hoa");
  fill(/Chức vụ bên nhận/, "Trưởng ban");
  fireEvent.click(within(dialog).getByRole("button", { name: "Lập biên bản" }));
  expect(
    await screen.findByText(/Đã lập biên bản giao nhận BBGN-202612-0001/),
  ).toBeInTheDocument();
  fireEvent.click(await screen.findByRole("button", { name: "In PDF" }));
  await waitFor(() =>
    expect(calls(fetcher, "/donation-handovers/3/export")).toHaveLength(1),
  );
  fireEvent.click(screen.getByRole("button", { name: "Hủy biên bản" }));
  dialog = await screen.findByRole("dialog");
  fireEvent.click(within(dialog).getByRole("button", { name: "Hủy biên bản" }));
  expect(
    await within(dialog).findByText("Vui lòng nhập lý do hủy biên bản"),
  ).toBeInTheDocument();
  fill(/Lý do hủy/, "Sai số tiền");
  fireEvent.click(within(dialog).getByRole("button", { name: "Hủy biên bản" }));
  expect(
    await screen.findByText(/Đã hủy biên bản BBGN-202612-0001/),
  ).toBeInTheDocument();
  expect(await screen.findByText("Đã hủy")).toBeInTheDocument();
});

it("US36 accountant can view statistics but not create or cancel handovers", async () => {
  server((p, m) => {
    if (p === "/donation-campaigns/10/statistics")
      return ok(donationStats({ ended: true, canExportHandover: true }));
    if (p === "/donation-campaigns/10/handovers" && m === "GET") return ok([]);
    return undefined;
  }, as("ACCOUNTANT"));
  app("/van-dong/10/thong-ke");
  expect((await screen.findAllByText("12.500.000 đ")).length).toBeGreaterThan(
    0,
  );
  expect(
    screen.queryByRole("button", { name: /Lập biên bản chính thức/ }),
  ).not.toBeInTheDocument();
  expect(
    screen.queryByRole("button", { name: /Xuất bản nháp/ }),
  ).not.toBeInTheDocument();
  expect(screen.getByRole("button", { name: "Xuất Excel" })).toBeEnabled();
});

// ---------- US-37 ----------
const residence = (overrides = {}) => ({
  reportTitle: "BÁO CÁO TÌNH HÌNH CƯ TRÚ THEO HỘ – CHUNG CƯ BLUEMOON",
  asOfDate: "2026-12-08",
  groupBy: "HOUSEHOLD",
  detailLevel: "SUMMARY",
  accessLogId: null,
  summary: {
    totalHouseholds: 118,
    totalResidents: 402,
    byResidencyStatus: {
      RESIDING: 371,
      TEMPORARY_RESIDENCE: 19,
      TEMPORARILY_ABSENT: 12,
    },
  },
  rows: page([
    {
      householdId: 3,
      householdCode: "H003",
      apartmentNo: "A302",
      floor: 3,
      totalResidents: 4,
      residingCount: 3,
      temporaryResidentCount: 0,
      temporarilyAbsentCount: 1,
    },
  ]),
  ...overrides,
});
const personalResidence = residence({
  detailLevel: "PERSONAL",
  accessLogId: 91,
  rows: page([
    {
      residentId: 15,
      householdCode: "H003",
      apartmentNo: "A302",
      floor: 3,
      fullName: "Nguyễn Văn Tuấn",
      dateOfBirth: "1992-05-14",
      gender: "MALE",
      identityNumber: "001092008899",
      relationshipToHead: "Con",
      isHead: false,
      residencyStatus: "TEMPORARILY_ABSENT",
    },
  ]),
});
function residenceServer(user, extra = () => undefined) {
  return server((p, m, b, url) => {
    const custom = extra(p, m, b, url);
    if (custom) return custom;
    if (p === "/authority/reports/residence")
      return ok(
        url.searchParams.get("detailLevel") === "PERSONAL"
          ? personalResidence
          : residence({ groupBy: url.searchParams.get("groupBy") }),
      );
    return undefined;
  }, user);
}

it("US37 AC1/AC4 default report is a summary without personal data; BQT must declare purpose and request reference", async () => {
  const fetcher = residenceServer(as("BQT"), (p) =>
    p === "/authority/reports/residence/export"
      ? fileResponse("BaoCaoCuTru_ChiTiet_20261208.pdf")
      : undefined,
  );
  app("/bao-cao-cu-tru");
  expect(await screen.findByText("H003")).toBeInTheDocument();
  expect(screen.getByText("402")).toBeInTheDocument();
  expect(screen.getByText("19 / 12")).toBeInTheDocument();
  expect(screen.queryByText("Nguyễn Văn Tuấn")).not.toBeInTheDocument();
  const first = calls(fetcher, "/authority/reports/residence")[0].url;
  expect(first.searchParams.get("detailLevel")).toBe("SUMMARY");
  expect(first.searchParams.has("purpose")).toBe(false);
  fireEvent.click(screen.getByRole("tab", { name: "Chi tiết cá nhân" }));
  const dialog = await screen.findByRole("dialog");
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Xác nhận xem chi tiết" }),
  );
  expect(
    await within(dialog).findByText(/Vui lòng nhập mục đích sử dụng dữ liệu/),
  ).toBeInTheDocument();
  expect(
    within(dialog).getByText(
      "Vui lòng nhập số văn bản yêu cầu của cơ quan có thẩm quyền",
    ),
  ).toBeInTheDocument();
  expect(
    calls(fetcher, "/authority/reports/residence").every(
      ({ url }) => url.searchParams.get("detailLevel") === "SUMMARY",
    ),
  ).toBe(true);
  fill(/Mục đích sử dụng dữ liệu/, "Rà soát cư trú quý IV");
  fill(/Số văn bản yêu cầu/, "CV-123/CAP");
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Xác nhận xem chi tiết" }),
  );
  expect(await screen.findByText("Nguyễn Văn Tuấn")).toBeInTheDocument();
  expect(screen.getByText("001092008899")).toBeInTheDocument();
  expect(screen.getByText(/Mã nhật ký #91/)).toBeInTheDocument();
  const personal = calls(fetcher, "/authority/reports/residence").at(-1).url;
  expect(personal.searchParams.get("detailLevel")).toBe("PERSONAL");
  expect(personal.searchParams.get("purpose")).toBe("Rà soát cư trú quý IV");
  expect(personal.searchParams.get("requestReference")).toBe("CV-123/CAP");
  // Xuất file dùng đúng bộ tham số đang hiển thị (kèm mục đích) và không gửi page/size.
  fireEvent.click(screen.getByRole("button", { name: "Xuất PDF" }));
  await waitFor(() =>
    expect(calls(fetcher, "/residence/export")).toHaveLength(1),
  );
  const exported = calls(fetcher, "/residence/export")[0].url;
  expect(exported.searchParams.get("format")).toBe("PDF");
  expect(exported.searchParams.get("detailLevel")).toBe("PERSONAL");
  expect(exported.searchParams.get("purpose")).toBe("Rà soát cư trú quý IV");
  expect(exported.searchParams.has("page")).toBe(false);
});

it("US37 AC4 authority needs a purpose but the request reference is optional; grouping by floor is sent", async () => {
  const fetcher = residenceServer(as("AUTHORITY"));
  app("/bao-cao-cu-tru");
  await screen.findByText("H003");
  fill("Nhóm theo", "FLOOR");
  await waitFor(() =>
    expect(
      calls(fetcher, "/authority/reports/residence")
        .at(-1)
        .url.searchParams.get("groupBy"),
    ).toBe("FLOOR"),
  );
  fill("Tình trạng cư trú", "TEMPORARY_RESIDENCE");
  await waitFor(() =>
    expect(
      calls(fetcher, "/authority/reports/residence")
        .at(-1)
        .url.searchParams.get("residencyStatus"),
    ).toBe("TEMPORARY_RESIDENCE"),
  );
  fireEvent.click(screen.getByRole("tab", { name: "Chi tiết cá nhân" }));
  const dialog = await screen.findByRole("dialog");
  fill(/Mục đích sử dụng dữ liệu/, "Kiểm tra cư trú định kỳ");
  fireEvent.click(
    within(dialog).getByRole("button", { name: "Xác nhận xem chi tiết" }),
  );
  expect(await screen.findByText("Nguyễn Văn Tuấn")).toBeInTheDocument();
});

it("US37 AC2 a missing household or floor shows a no-data message", async () => {
  server((p, m, b, url) => {
    if (p === "/authority/reports/residence")
      return url.searchParams.get("floor") === "99"
        ? {
            status: 404,
            ok: false,
            json: async () => ({
              success: false,
              code: "NOT_FOUND",
              message: "Không có dữ liệu cư trú cho hộ/tầng đã chọn",
            }),
          }
        : ok(residence());
    return undefined;
  }, as("AUTHORITY"));
  app("/bao-cao-cu-tru");
  await screen.findByText("H003");
  fill("Tầng", "99");
  expect(
    await screen.findByText("Không có dữ liệu cư trú cho hộ/tầng đã chọn"),
  ).toBeInTheDocument();
  expect(screen.getByRole("button", { name: "Xuất PDF" })).toBeDisabled();
});

it("US37 AC3 accountant and resident cannot open the residence report", async () => {
  const fetcher = server(undefined, as("ACCOUNTANT"));
  app("/bao-cao-cu-tru");
  expect(
    await screen.findByText("Không có quyền truy cập"),
  ).toBeInTheDocument();
  expect(calls(fetcher, "/authority")).toHaveLength(0);
});

it("US37 movements and fire-safety tabs request their own endpoints", async () => {
  const fetcher = server((p, m, b, url) => {
    if (p === "/authority/reports/residence") return ok(residence());
    if (p === "/authority/reports/movements") {
      expect(url.searchParams.get("fromDate")).toBeTruthy();
      expect(url.searchParams.get("toDate")).toBeTruthy();
      return ok({
        reportTitle: "BÁO CÁO BIẾN ĐỘNG NHÂN KHẨU",
        detailLevel: "SUMMARY",
        accessLogId: null,
        summary: {
          totalMovements: 9,
          byMovementType: { MOVE_IN: 3, MOVE_OUT: 1 },
        },
        rows: page([
          {
            month: "11/2026",
            floor: 5,
            moveInCount: 2,
            moveOutCount: 1,
            temporaryResidenceCount: 1,
            temporaryAbsenceCount: 3,
            otherCount: 0,
          },
        ]),
      });
    }
    if (p === "/authority/reports/fire-safety") {
      expect(url.searchParams.get("elderlyAgeFrom")).toBe("60");
      expect(url.searchParams.get("childAgeUnder")).toBe("6");
      return ok({
        reportTitle: "BÁO CÁO SỐ NGƯỜI CƯ TRÚ THEO TẦNG PHỤC VỤ CÔNG TÁC PCCC",
        detailLevel: "SUMMARY",
        accessLogId: null,
        summary: {
          totalFloors: 12,
          occupiedApartments: 118,
          totalRegistered: 402,
          totalPresent: 390,
          elderlyCount: 47,
          childrenCount: 31,
          byFloor: [],
        },
        rows: page([
          {
            floor: 3,
            apartmentNo: "A302",
            householdCode: "H003",
            registeredCount: 4,
            presentCount: 3,
            temporarilyAbsentCount: 1,
            elderlyCount: 1,
            childrenCount: 0,
          },
        ]),
      });
    }
    return undefined;
  }, as("AUTHORITY"));
  app("/bao-cao-cu-tru");
  await screen.findByText("H003");
  fireEvent.click(screen.getByRole("tab", { name: "Biến động nhân khẩu" }));
  expect(
    await screen.findByText("BÁO CÁO BIẾN ĐỘNG NHÂN KHẨU"),
  ).toBeInTheDocument();
  expect(screen.getByText("11/2026")).toBeInTheDocument();
  fireEvent.click(screen.getByRole("tab", { name: "PCCC" }));
  expect(await screen.findByText("390")).toBeInTheDocument();
  expect(screen.getByText("47")).toBeInTheDocument();
  expect(calls(fetcher, "/fire-safety")).toHaveLength(1);
});
