import { describe, expect, it } from "vitest";
import { fireEvent, screen, waitFor, within } from "@testing-library/react";
import { account, app, ok, page, server } from "./helpers";
import {
  buildMenu,
  isItemActive,
  sidebarSubtitle,
} from "../src/components/navigation";
import {
  feeSeries,
  residencySegments,
} from "../src/pages/dashboards/ManagerDashboard";
import {
  feeStructure,
  overdueTotal,
} from "../src/pages/dashboards/AccountantDashboard";
import { mergeResidentRequests } from "../src/pages/dashboards/ResidentDashboard";

const titles = (roles) => buildMenu(roles).map((g) => g.title);
const labels = (roles, title) =>
  buildMenu(roles)
    .find((g) => g.title === title)
    .items.map((i) => i.label);

describe("sidebar theo vai trò", () => {
  it("BQT có đủ 5 nhóm, đúng thứ tự mục", () => {
    expect(titles(["BQT"])).toEqual([
      "QUẢN LÝ DÂN CƯ",
      "QUẢN LÝ TÀI CHÍNH",
      "TƯƠNG TÁC CƯ DÂN",
      "QUẢN TRỊ HỆ THỐNG",
      "CÁ NHÂN",
    ]);
    expect(labels(["BQT"], "QUẢN LÝ DÂN CƯ")).toEqual([
      "Duyệt đề nghị",
      "Căn hộ",
      "Hộ gia đình",
      "Nhân khẩu",
      "Tìm kiếm nhanh",
      "Báo cáo dân cư",
    ]);
    expect(labels(["BQT"], "QUẢN LÝ TÀI CHÍNH")).toHaveLength(10);
    expect(labels(["BQT"], "TƯƠNG TÁC CƯ DÂN")).toEqual([
      "Thông báo đã gửi",
      "Quản lý góp ý & đánh giá",
      "Yêu cầu sửa chữa",
      "Đăng ký gửi xe",
    ]);
    expect(sidebarSubtitle(["BQT"])).toBe("QUẢN LÝ CHUNG CƯ");
  });

  it("RESIDENT, ACCOUNTANT, AUTHORITY theo đúng cấu trúc", () => {
    expect(titles(["RESIDENT"])).toEqual([
      "THÔNG TIN CƯ DÂN",
      "TÀI CHÍNH & THANH TOÁN",
      "TƯƠNG TÁC & THÔNG TIN",
      "CÁ NHÂN",
    ]);
    expect(titles(["ACCOUNTANT"])).toEqual([
      "TRA CỨU THÔNG TIN",
      "QUẢN LÝ KHOẢN THU",
      "QUẢN LÝ THANH TOÁN",
      "CÔNG NỢ & BÁO CÁO",
      "TƯƠNG TÁC CƯ DÂN",
      "CÁ NHÂN",
    ]);
    expect(titles(["AUTHORITY"])).toEqual([
      "TRA CỨU DÂN CƯ",
      "QUẢN LÝ CƯ TRÚ",
      "BÁO CÁO & THỐNG KÊ",
      "CÁ NHÂN",
    ]);
    for (const role of ["RESIDENT", "ACCOUNTANT", "AUTHORITY"])
      expect(sidebarSubtitle([role])).toBe("KHÔNG GIAN LÀM VIỆC");
  });

  it("Đăng xuất nằm cuối nhóm CÁ NHÂN ở cả 4 vai trò", () => {
    for (const role of ["BQT", "ACCOUNTANT", "RESIDENT", "AUTHORITY"]) {
      const personal = buildMenu([role]).at(-1);
      expect(personal.title).toBe("CÁ NHÂN");
      expect(personal.items.map((i) => i.label)).toEqual([
        "Hồ sơ cá nhân",
        "Đăng xuất",
      ]);
    }
  });

  it("tài khoản nhiều vai trò không bị lặp mục", () => {
    const all = buildMenu(["BQT", "RESIDENT"]).flatMap((g) => g.items);
    const routes = all.map((i) => i.to).filter(Boolean);
    expect(new Set(routes).size).toBe(routes.length);
    expect(routes).toContain("/thong-bao");
  });

  it("mục đang chọn tính cả route con và tab", () => {
    const report = { to: "/bao-cao-cu-tru", notTab: "movements" };
    const movement = { to: "/bao-cao-cu-tru?tab=movements" };
    expect(isItemActive({ to: "/ho-gia-dinh" }, "/ho-gia-dinh/3")).toBe(true);
    expect(isItemActive({ to: "/tai-khoan" }, "/tai-khoan-ngan-hang")).toBe(
      false,
    );
    expect(isItemActive(movement, "/bao-cao-cu-tru", "?tab=movements")).toBe(
      true,
    );
    expect(isItemActive(report, "/bao-cao-cu-tru", "?tab=movements")).toBe(
      false,
    );
    expect(isItemActive(report, "/bao-cao-cu-tru", "")).toBe(true);
    expect(isItemActive({ to: "/" }, "/ho-so")).toBe(false);
  });
});

describe("Layout", () => {
  it("nhóm sidebar thu gọn/mở ra được, Đăng xuất trong nhóm CÁ NHÂN", async () => {
    localStorage.clear();
    server(() => undefined, account);
    app("/ho-so");
    const nav = await screen.findByRole("navigation", {
      name: "Điều hướng chính",
    });
    expect(
      within(nav).getByRole("link", { name: "Trang chủ" }),
    ).toBeInTheDocument();
    const toggle = within(nav).getByRole("button", {
      name: "QUẢN LÝ TÀI CHÍNH",
    });
    expect(toggle).toHaveAttribute("aria-expanded", "true");
    expect(
      within(nav).getByRole("link", { name: "Kỳ thu" }),
    ).toBeInTheDocument();
    fireEvent.click(toggle);
    expect(toggle).toHaveAttribute("aria-expanded", "false");
    expect(
      within(nav).queryByRole("link", { name: "Kỳ thu" }),
    ).not.toBeInTheDocument();
    expect(
      within(nav).getByRole("button", { name: "Đăng xuất" }),
    ).toBeInTheDocument();
  });

  it("chuông rung và có chấm tròn khi còn thông báo chưa đọc", async () => {
    const user = { ...account, roles: ["RESIDENT"], residentId: 2 };
    server(
      (p) =>
        p === "/me/notifications"
          ? ok({ ...page([]), totalElements: 3 })
          : undefined,
      user,
    );
    app("/ho-so");
    const bell = await screen.findByRole("link", {
      name: "Thông báo: 3 thông báo chưa đọc",
    });
    expect(bell).toHaveClass("bell-unread");
    expect(within(bell).getByTestId("bell-dot")).toBeInTheDocument();
  });

  it("chuông bình thường khi không còn thông báo chưa đọc", async () => {
    const user = { ...account, roles: ["RESIDENT"], residentId: 2 };
    server(() => undefined, user);
    app("/ho-so");
    const bell = await waitFor(() => {
      const el = document.querySelector(".bell-tool");
      expect(el).not.toBeNull();
      return el;
    });
    expect(bell).toHaveAccessibleName("Thông báo");
    expect(bell).not.toHaveClass("bell-unread");
    expect(screen.queryByTestId("bell-dot")).not.toBeInTheDocument();
  });
});

describe("số liệu dashboard", () => {
  it("thu phí theo tháng: chưa thu = cần thu − đã thu", () => {
    expect(
      feeSeries([{ label: "T1", totalAmountDue: 500, totalAmountPaid: 300 }]),
    ).toEqual([{ label: "T1", due: 500, paid: 300, outstanding: 200 }]);
  });

  it("công nợ quá hạn bỏ nhóm chưa đến hạn", () => {
    expect(
      overdueTotal({
        buckets: [
          { bucket: "NOT_DUE", amount: 100 },
          { bucket: "DAYS_1_30", amount: 40 },
          { bucket: "OVER_90", amount: 10 },
        ],
      }),
    ).toBe(50);
    expect(overdueTotal(undefined)).toBeNull();
  });

  it("cơ cấu khoản thu gộp phần sau loại thứ 5 vào Phí khác", () => {
    const rows = feeStructure(
      [1, 2, 3, 4, 5, 6, 7].map((n) => ({
        feeCategoryName: `Phí ${n}`,
        totalDue: n * 10,
      })),
    );
    expect(rows.map((r) => r.label)).toEqual([
      "Phí 7",
      "Phí 6",
      "Phí 5",
      "Phí 4",
      "Phí 3",
      "Phí khác",
    ]);
    expect(rows.at(-1).value).toBe(30);
  });

  it("tình trạng cư trú đủ 3 nhóm", () => {
    expect(
      residencySegments({
        RESIDING: 5,
        TEMPORARY_RESIDENCE: 2,
        TEMPORARILY_ABSENT: 1,
      }).map((s) => [s.label, s.value]),
    ).toEqual([
      ["Đang cư trú", 5],
      ["Tạm trú", 2],
      ["Tạm vắng", 1],
    ]);
  });

  it("yêu cầu của cư dân gộp đề nghị và góp ý, mới nhất trước", () => {
    const rows = mergeResidentRequests(
      [
        {
          id: 1,
          type: "TEMPORARY_ABSENCE",
          status: "PENDING",
          submittedAt: "2026-12-01T00:00:00Z",
        },
      ],
      [
        {
          id: 9,
          feedbackType: "COMPLAINT",
          title: "Thang máy",
          status: "RESOLVED",
          createdAt: "2026-12-10T00:00:00Z",
        },
      ],
    );
    expect(rows.map((r) => [r.to, r.open])).toEqual([
      ["/gop-y/9", false],
      ["/de-nghi/1", true],
    ]);
  });
});

describe("Trang chủ theo vai trò", () => {
  it("Cơ quan chức năng thấy thẻ cư trú từ API tổng quan", async () => {
    const user = { ...account, roles: ["AUTHORITY"] };
    server(
      (p) =>
        p === "/authority/reports/dashboard"
          ? ok({
              generatedAt: "2026-12-17T08:00:00Z",
              totalResidents: 8,
              totalHouseholds: 3,
              byResidencyStatus: {
                RESIDING: 5,
                TEMPORARY_RESIDENCE: 2,
                TEMPORARILY_ABSENT: 1,
              },
              trend: [],
              recentMovements: [
                {
                  movementId: 1,
                  movementType: "TEMPORARY_ABSENCE",
                  effectiveDate: "2026-12-14",
                  residentId: 7,
                  fullName: "Trần Văn B",
                  apartmentNo: "B202",
                },
              ],
            })
          : undefined,
      user,
    );
    app("/");
    const link = await screen.findByRole("link", { name: "Trần Văn B" });
    expect(link).toHaveAttribute("href", "/tra-cuu-cu-tru/nhan-khau/7");
    const tile = screen.getByText("Tạm trú", { selector: ".dash-stat-label" });
    expect(tile.closest("a")).toHaveTextContent("2");
    expect(screen.getByRole("search")).toBeInTheDocument();
  });
});
