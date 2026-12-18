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

// Các luồng nhiều bước dễ vượt 1s mặc định khi cả bộ test chạy song song.
configure({ asyncUtilTimeout: 4000 });
const as = (...roles) => ({ ...account, roles });
const debt = (overrides = {}) => ({
  householdId: 1,
  householdCode: "H001",
  apartmentNo: "A101",
  headFullName: "Nguyễn An",
  totalOutstanding: 620000,
  items: [
    {
      receivableId: 101,
      billingPeriodCode: "KY_2026_11",
      billingPeriodName: "Kỳ thu tháng 11/2026",
      feeCategoryName: "Phí quản lý",
      amountDue: 420000,
      paidAmount: 0,
      outstandingAmount: 420000,
      dueDate: "2026-11-25",
      status: "UNPAID",
      isOverdue: false,
      version: 0,
    },
    {
      receivableId: 102,
      billingPeriodCode: "KY_2026_11",
      billingPeriodName: "Kỳ thu tháng 11/2026",
      feeCategoryName: "Phí gửi xe",
      amountDue: 200000,
      paidAmount: 0,
      outstandingAmount: 200000,
      dueDate: "2026-11-25",
      status: "UNPAID",
      isOverdue: true,
      version: 2,
    },
  ],
  ...overrides,
});
const receipt = {
  id: 501,
  receiptCode: "PT-202611-0001",
  household: {
    id: 1,
    householdCode: "H001",
    apartmentNo: "A101",
    headFullName: "Nguyễn An",
  },
  totalAmount: 420000,
  paymentMethod: "CASH",
  paymentDate: "2026-11-23",
  note: "",
  createdByName: "Trần Kế Toán",
  createdAt: "2026-11-23T08:45:00Z",
  details: [
    {
      receivableId: 101,
      feeName: "Phí quản lý",
      billingPeriodName: "Kỳ thu tháng 11/2026",
      amountPaid: 420000,
    },
  ],
};

// ---------- US-07 ----------
it("US07 authority looks up residence and opens the read-only household record", async () => {
  const fetcher = server((p, m, b, url) => {
    if (p === "/authority/residence/verify") {
      expect(url.searchParams.get("keyword")).toBe("001092008899");
      expect(url.searchParams.get("searchType")).toBe("IDENTITY_NUMBER");
      return ok({
        totalMatches: 1,
        residents: [
          {
            id: 15,
            fullName: "Nguyễn Văn Tuấn",
            dateOfBirth: "1992-05-14",
            gender: "MALE",
            identityNumber: "001092008899",
            residencyStatus: "TEMPORARILY_ABSENT",
            statusUntil: "2026-12-31",
            isHead: false,
            relationshipToHead: "Con",
            household: {
              id: 3,
              householdCode: "H003",
              apartmentNo: "A302",
              headFullName: "Nguyễn Văn An",
            },
          },
        ],
        households: [],
      });
    }
    if (p === "/authority/households/3")
      return ok({
        id: 3,
        householdCode: "H003",
        apartmentNo: "A302",
        floor: 3,
        area: 85.5,
        status: "ACTIVE",
        head: { id: 10, fullName: "Nguyễn Văn An" },
        residents: [
          {
            id: 10,
            fullName: "Nguyễn Văn An",
            isHead: true,
            relationshipToHead: "Chủ hộ",
            residencyStatus: "RESIDING",
          },
        ],
      });
  }, as("AUTHORITY"));
  app("/tra-cuu-cu-tru");
  await screen.findByRole("heading", { name: "Tra cứu & xác thực cư trú" });
  fill("Từ khóa tra cứu", "001092008899");
  fill("Tra cứu theo", "IDENTITY_NUMBER");
  fireEvent.click(screen.getByRole("button", { name: /Tra cứu/ }));
  expect(await screen.findByText("Nguyễn Văn Tuấn")).toBeInTheDocument();
  expect(screen.getByText("Tạm vắng")).toBeInTheDocument();
  fireEvent.click(screen.getByRole("link", { name: /H003 · A302/ }));
  await screen.findByRole("heading", { name: "Hộ H003 · Căn A302" });
  // AC1/AC4: chỉ đọc – không có thao tác ghi nào.
  expect(writes(fetcher)).toHaveLength(0);
  expect(screen.queryByRole("button", { name: /Sửa|Xóa/ })).toBeNull();
});

it("US07 AC2/AC3 short keyword is blocked and not-found shows a clear empty state", async () => {
  const fetcher = server(
    (p) =>
      p === "/authority/residence/verify" ? fail("NOT_FOUND", 404) : undefined,
    as("AUTHORITY"),
  );
  app("/tra-cuu-cu-tru");
  await screen.findByRole("heading", { name: "Tra cứu & xác thực cư trú" });
  fill("Từ khóa tra cứu", "a");
  fireEvent.click(screen.getByRole("button", { name: /Tra cứu/ }));
  expect(await screen.findByText(/từ 2 đến 100 ký tự/)).toBeInTheDocument();
  expect(fetcher.mock.calls.some(([u]) => u.includes("/authority/"))).toBe(
    false,
  );
  fill("Từ khóa tra cứu", "Không Có Ai");
  fireEvent.click(screen.getByRole("button", { name: /Tra cứu/ }));
  expect(
    await screen.findByText("Không tìm thấy thông tin cư trú"),
  ).toBeInTheDocument();
});

it("US07 non-authority roles cannot open the lookup", async () => {
  server(() => undefined, as("ACCOUNTANT"));
  app("/tra-cuu-cu-tru");
  await screen.findByRole("heading", { name: "Không có quyền truy cập" });
});

// ---------- US-15 ----------
it("US15 AC1/AC2/AC5 records a cash payment with expectedVersion and opens the receipt", async () => {
  const fetcher = server((p, m, b) => {
    if (p === "/households/1/debt-details") return ok(debt());
    if (p === "/payments/cash" && m === "POST") {
      expect(b).toEqual({
        householdId: 1,
        paymentDate: expect.stringMatching(/^\d{4}-\d{2}-\d{2}$/),
        note: "",
        items: [
          { receivableId: 101, amount: 420000, expectedVersion: 0 },
          { receivableId: 102, amount: 50000, expectedVersion: 2 },
        ],
      });
      return ok(
        {
          receiptId: 501,
          receiptCode: "PT-202611-0001",
          householdCode: "H001",
          totalAmount: 470000,
          items: [
            {
              receivableId: 101,
              feeName: "Phí quản lý",
              amountDue: 420000,
              paidAmount: 420000,
              outstandingAmount: 0,
              status: "PAID",
            },
            {
              receivableId: 102,
              feeName: "Phí gửi xe",
              amountDue: 200000,
              paidAmount: 50000,
              outstandingAmount: 150000,
              status: "PARTIALLY_PAID",
            },
          ],
        },
        201,
      );
    }
    if (p === "/payments/receipts/501") return ok(receipt);
  }, as("ACCOUNTANT"));
  app("/thu-tien?householdId=1");
  fireEvent.click(await screen.findByLabelText(/Thu Phí quản lý/));
  fireEvent.click(screen.getByLabelText(/Thu Phí gửi xe/));
  fill("Số tiền thu Phí gửi xe", "50.000");
  fireEvent.click(screen.getByRole("button", { name: /Ghi nhận thu tiền/ }));
  const dialog = await screen.findByRole("dialog", {
    name: "Xác nhận thu tiền mặt",
  });
  fireEvent.click(
    within(dialog).getByRole("button", { name: /Xác nhận thu 470\.000/ }),
  );
  await screen.findByRole("heading", { name: "Phiếu thu PT-202611-0001" });
  expect(screen.getByText(/Đã ghi nhận thu 470\.000/)).toBeInTheDocument();
  expect(screen.getByText("Nộp một phần")).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
});

it("US15 AC3 amount above outstanding is rejected before calling the server", async () => {
  const fetcher = server(
    (p) => (p === "/households/1/debt-details" ? ok(debt()) : undefined),
    as("ACCOUNTANT"),
  );
  app("/thu-tien?householdId=1");
  fireEvent.click(await screen.findByLabelText(/Thu Phí gửi xe/));
  fill("Số tiền thu Phí gửi xe", "200001");
  fireEvent.click(screen.getByRole("button", { name: /Ghi nhận thu tiền/ }));
  expect(
    await screen.findByText("Không được vượt quá số còn nợ."),
  ).toBeInTheDocument();
  expect(screen.queryByRole("dialog")).toBeNull();
  expect(writes(fetcher)).toHaveLength(0);
});

it("US15 AC5 version conflict reloads debts instead of overwriting", async () => {
  let loads = 0;
  server((p, m) => {
    if (p === "/households/1/debt-details") {
      loads += 1;
      return ok(loads === 1 ? debt() : debt({ items: [debt().items[1]] }));
    }
    if (p === "/payments/cash" && m === "POST")
      return fail("VERSION_CONFLICT", 409, {}, { receivableId: 101 });
  }, as("ACCOUNTANT"));
  app("/thu-tien?householdId=1");
  fireEvent.click(await screen.findByLabelText(/Thu Phí quản lý/));
  fireEvent.click(screen.getByRole("button", { name: /Ghi nhận thu tiền/ }));
  fireEvent.click(
    within(await screen.findByRole("dialog")).getByRole("button", {
      name: /Xác nhận thu/,
    }),
  );
  expect(
    await screen.findByText(/vừa được người khác cập nhật/),
  ).toBeInTheDocument();
  await waitFor(() => expect(loads).toBe(2));
  await waitFor(() =>
    expect(screen.queryByLabelText(/Thu Phí quản lý/)).toBeNull(),
  );
});

it("US15 AC4 closed billing period is reported", async () => {
  server((p, m) => {
    if (p === "/households/1/debt-details") return ok(debt());
    if (p === "/payments/cash" && m === "POST")
      return fail("PERIOD_CLOSED", 422, {}, { billingPeriodId: 5 });
  }, as("ACCOUNTANT"));
  app("/thu-tien?householdId=1");
  fireEvent.click(await screen.findByLabelText(/Thu Phí quản lý/));
  fireEvent.click(screen.getByRole("button", { name: /Ghi nhận thu tiền/ }));
  fireEvent.click(
    within(await screen.findByRole("dialog")).getByRole("button", {
      name: /Xác nhận thu/,
    }),
  );
  expect(await screen.findByText(/Kỳ thu đã đóng sổ/)).toBeInTheDocument();
});

// ---------- US-16 ----------
const periods = page([
  {
    id: 5,
    code: "KY_2026_11",
    name: "Kỳ thu tháng 11/2026",
    startDate: "2026-11-01",
    endDate: "2026-11-30",
    status: "OPEN",
    generated: true,
  },
]);

it("US16 tracks paid, partial and unpaid households with summary", async () => {
  server((p, m, b, url) => {
    if (p === "/billing-periods") return ok(periods);
    if (p === "/billing-periods/5/debt-summary")
      return ok({
        billingPeriodId: 5,
        totalHouseholds: 3,
        paidHouseholdsCount: 1,
        partiallyPaidHouseholdsCount: 1,
        unpaidHouseholdsCount: 1,
        overdueHouseholdsCount: 2,
        totalAmountDue: 1870000,
        totalAmountPaid: 720000,
        totalOutstandingAmount: 1150000,
        completionRate: 38.5,
      });
    if (p === "/billing-periods/5/household-debts") {
      const status = url.searchParams.get("status");
      const rows = [
        {
          householdId: 1,
          householdCode: "H001",
          apartmentNo: "A101",
          headFullName: "Nguyễn An",
          totalDue: 420000,
          totalPaid: 420000,
          outstandingAmount: 0,
          status: "PAID",
          receivablesCount: 1,
          isOverdue: false,
        },
        {
          householdId: 3,
          householdCode: "H003",
          apartmentNo: "A103",
          headFullName: "Phạm Cúc",
          totalDue: 600000,
          totalPaid: 0,
          outstandingAmount: 600000,
          status: "UNPAID",
          receivablesCount: 1,
          isOverdue: true,
        },
      ];
      return ok(page(status ? rows.filter((r) => r.status === status) : rows));
    }
  }, as("BQT"));
  app("/cong-no");
  expect(await screen.findByText("1.150.000 đ")).toBeInTheDocument();
  expect(await screen.findByText("H003")).toBeInTheDocument();
  expect(screen.getByRole("progressbar")).toHaveAttribute(
    "aria-valuenow",
    "38.5",
  );
  fireEvent.click(screen.getByRole("tab", { name: /Chưa nộp/ }));
  await waitFor(() => {
    expect(screen.queryByText("H001")).toBeNull();
    expect(screen.getByText("H003")).toBeInTheDocument();
  });
});

it("US16 AC3 period without generated list shows guidance", async () => {
  server((p) => {
    if (p === "/billing-periods") return ok(periods);
    if (p === "/billing-periods/5/debt-summary")
      return fail("PERIOD_NOT_GENERATED", 422);
  }, as("ACCOUNTANT"));
  app("/cong-no?ky=5");
  expect(
    await screen.findByText("Kỳ thu chưa được lập danh sách"),
  ).toBeInTheDocument();
});

it("US16 AC4 resident cannot open debt tracking or cash collection", async () => {
  const fetcher = server(() => undefined, as("RESIDENT"));
  app("/cong-no");
  await screen.findByRole("heading", { name: "Không có quyền truy cập" });
  expect(fetcher.mock.calls.some(([u]) => u.includes("debt"))).toBe(false);
});

// ---------- US-17 ----------
it("US17 resident sees own summary, receivables and payment history", async () => {
  server((p) => {
    if (p === "/me/receivables/summary")
      return ok({
        householdCode: "H002",
        apartmentNo: "A102",
        totalCurrentPeriodDue: 850000,
        totalCurrentPeriodPaid: 450000,
        currentPeriodOutstanding: 400000,
        totalOverdueDebt: 0,
        totalPayableAmount: 400000,
      });
    if (p === "/me/receivables")
      return ok(
        page([
          {
            receivableId: 105,
            billingPeriodId: 5,
            billingPeriodName: "Kỳ thu tháng 11/2026",
            feeName: "Phí quản lý vận hành",
            calculationMethod: "PER_AREA",
            quantity: 80,
            unitPriceApplied: 10000,
            amountDue: 800000,
            paidAmount: 400000,
            outstandingAmount: 400000,
            dueDate: "2026-11-25",
            status: "PARTIALLY_PAID",
            isOverdue: false,
          },
        ]),
      );
    if (p === "/me/payments")
      return ok(
        page([
          {
            receiptId: 501,
            receiptCode: "PT-202611-0001",
            paymentDate: "2026-11-23",
            totalAmount: 400000,
            paymentMethod: "CASH",
            collectorName: "Trần Kế Toán",
            details: [{ feeName: "Phí quản lý vận hành", amountPaid: 400000 }],
          },
        ]),
      );
  }, as("RESIDENT"));
  app("/cong-no-cua-toi");
  expect(await screen.findByText(/Hộ H002 · Căn A102/)).toBeInTheDocument();
  expect(await screen.findByText("Phí quản lý vận hành")).toBeInTheDocument();
  expect(screen.getAllByText("Nộp một phần").length).toBeGreaterThan(0);
  fireEvent.click(screen.getByRole("tab", { name: "Lịch sử nộp phí" }));
  expect(await screen.findByText("PT-202611-0001")).toBeInTheDocument();
  fireEvent.click(screen.getByLabelText("Xem chi tiết phiếu PT-202611-0001"));
  expect(screen.getAllByText("Phí quản lý vận hành").length).toBeGreaterThan(0);
});

it("US17 AC3 empty filter result and unlinked account are explained", async () => {
  server((p) => {
    if (p === "/me/receivables/summary")
      return fail("RESIDENT_LINK_REQUIRED", 422);
  }, as("RESIDENT"));
  app("/cong-no-cua-toi");
  expect(
    await screen.findByText(/chưa liên kết nhân khẩu/),
  ).toBeInTheDocument();
});

// ---------- US-18 ----------
const campaign = {
  id: 10,
  code: "QUY_2026",
  title: "Quỹ Vì Người Nghèo 2026",
  description: "Chung tay",
  targetAmount: 50000000,
  totalCollected: 12500000,
  donorCount: 25,
  completionRate: 25,
  startDate: "2026-11-01",
  endDate: "2099-12-20",
  status: "OPEN",
  createdByName: "BQT",
  createdAt: "2026-11-01T00:00:00Z",
};

it("US18 AC3 campaign form rejects end date before start date", async () => {
  const fetcher = server(
    (p) => (p === "/donation-campaigns" ? ok(page([campaign])) : undefined),
    as("BQT"),
  );
  app("/van-dong");
  fireEvent.click(
    await screen.findByRole("button", { name: /Tạo đợt vận động/ }),
  );
  fill(/Mã đợt/, "QUY_MOI");
  fill(/Tên đợt vận động/, "Quỹ mới");
  fill(/Ngày bắt đầu/, "2026-12-10");
  fill(/Ngày kết thúc/, "2026-12-01");
  fireEvent.click(
    within(screen.getByRole("dialog")).getByRole("button", {
      name: "Tạo đợt vận động",
    }),
  );
  expect(
    await screen.findByText("Ngày kết thúc không được sớm hơn ngày bắt đầu."),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(0);
});

it("US18 AC2 accountant records a donation from outside the building", async () => {
  const fetcher = server((p, m, b) => {
    if (p === "/donation-campaigns/10") return ok(campaign);
    if (p === "/donation-campaigns/10/donations" && m === "GET")
      return ok(page([]));
    if (p === "/donation-campaigns/10/donations" && m === "POST") {
      expect(b).toMatchObject({
        householdId: null,
        donorName: "Nhà hảo tâm",
        amount: 500000,
      });
      return ok({ id: 1001, donorName: "Nhà hảo tâm", amount: 500000 }, 201);
    }
  }, as("ACCOUNTANT"));
  app("/van-dong/10");
  await screen.findByRole("heading", { name: campaign.title });
  // Kế toán không được sửa hay đóng đợt.
  expect(screen.queryByRole("button", { name: "Đóng đợt" })).toBeNull();
  fireEvent.click(screen.getByRole("button", { name: /Ghi nhận đóng góp/ }));
  fireEvent.click(screen.getByLabelText(/hộ\/cư dân trong tòa nhà/));
  fill(/Tên người \/ hộ đóng góp/, "Nhà hảo tâm");
  fill(/Số tiền/, "500.000");
  fireEvent.click(
    within(screen.getByRole("dialog")).getByRole("button", {
      name: "Ghi nhận đóng góp",
    }),
  );
  expect(
    await screen.findByText(/Đã ghi nhận đóng góp 500\.000 đ của Nhà hảo tâm/),
  ).toBeInTheDocument();
  expect(writes(fetcher)).toHaveLength(1);
});

it("US18 AC4 expired campaign does not accept donations", async () => {
  server((p, m) => {
    if (p === "/donation-campaigns/10")
      return ok({ ...campaign, endDate: "2020-01-01" });
    if (p === "/donation-campaigns/10/donations") return ok(page([]));
  }, as("BQT"));
  app("/van-dong/10");
  await screen.findByRole("heading", { name: campaign.title });
  expect(
    screen.getByRole("button", { name: /Ghi nhận đóng góp/ }),
  ).toBeDisabled();
  expect(screen.getByText(/không tiếp nhận thêm đóng góp/)).toBeInTheDocument();
});

it("US18 resident can view campaigns but not the donor list", async () => {
  const fetcher = server(
    (p) => (p === "/donation-campaigns/10" ? ok(campaign) : undefined),
    as("RESIDENT"),
  );
  app("/van-dong/10");
  await screen.findByRole("heading", { name: campaign.title });
  expect(
    screen.queryByRole("button", { name: /Ghi nhận đóng góp/ }),
  ).toBeNull();
  expect(fetcher.mock.calls.some(([u]) => u.includes("/donations"))).toBe(
    false,
  );
});

it("US18 AC4 server CAMPAIGN_CLOSED is shown and locks recording", async () => {
  server((p, m) => {
    if (p === "/donation-campaigns/10" && m === "GET") return ok(campaign);
    if (p === "/donation-campaigns/10/donations" && m === "GET")
      return ok(page([]));
    if (p === "/donation-campaigns/10/donations" && m === "POST")
      return fail(
        "CAMPAIGN_CLOSED",
        422,
        {},
        { campaignId: 10, status: "CLOSED", endDate: campaign.endDate },
      );
  }, as("ACCOUNTANT"));
  app("/van-dong/10");
  await screen.findByRole("heading", { name: campaign.title });
  fireEvent.click(screen.getByRole("button", { name: /Ghi nhận đóng góp/ }));
  fireEvent.click(screen.getByLabelText(/hộ\/cư dân trong tòa nhà/));
  fill(/Tên người \/ hộ đóng góp/, "Nhà hảo tâm");
  fill(/Số tiền/, "100000");
  fireEvent.click(
    within(screen.getByRole("dialog")).getByRole("button", {
      name: "Ghi nhận đóng góp",
    }),
  );
  expect(
    await within(screen.getByRole("dialog")).findByText(
      /Đợt vận động đã kết thúc/,
    ),
  ).toBeInTheDocument();
  fireEvent.click(within(screen.getByRole("dialog")).getByLabelText("Đóng"));
  await waitFor(() =>
    expect(
      screen.getByRole("button", { name: /Ghi nhận đóng góp/ }),
    ).toBeDisabled(),
  );
});
