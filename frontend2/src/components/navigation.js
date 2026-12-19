// Cấu trúc sidebar theo vai trò: "Trang chủ" đứng riêng, còn lại chia nhóm có thể thu gọn.
// Mỗi mục chỉ trỏ tới route đã có và đã cho phép vai trò đó truy cập (xem App.jsx).

export const ROLE_PRIORITY = ["BQT", "ACCOUNTANT", "AUTHORITY", "RESIDENT"];

export const primaryRole = (roles = []) =>
  ROLE_PRIORITY.find((role) => roles.includes(role)) || null;

export const HOME_ITEM = { to: "/", label: "Trang chủ", icon: "home" };
export const PERSONAL_GROUP = "CÁ NHÂN";

const item = (to, label, icon, extra = {}) => ({ to, label, icon, ...extra });

const MENUS = {
  BQT: [
    {
      title: "QUẢN LÝ DÂN CƯ",
      items: [
        item("/duyet-de-nghi", "Duyệt đề nghị", "approve", {
          badge: "pending",
        }),
        item("/can-ho", "Căn hộ", "apartment"),
        item("/ho-gia-dinh", "Hộ gia đình", "household"),
        item("/nhan-khau", "Nhân khẩu", "residents"),
        item("/tim-kiem", "Tìm kiếm nhanh", "search"),
        item("/bao-cao-cu-tru", "Báo cáo dân cư", "report", {
          notTab: "movements",
        }),
      ],
    },
    {
      title: "QUẢN LÝ TÀI CHÍNH",
      items: [
        item("/khoan-thu", "Danh mục khoản thu", "fees"),
        item("/ky-thu", "Kỳ thu", "periods"),
        item("/thu-ho", "Thu hộ điện nước", "utility"),
        item("/thu-tien", "Thu tiền mặt", "cash"),
        item("/phieu-thu", "Phiếu thu", "receipts"),
        item("/cong-no", "Theo dõi công nợ", "debt"),
        item("/tong-quan-thu-phi", "Tổng quan thu phí", "feeOverview"),
        item("/bao-cao-thu-phi", "Báo cáo thu phí", "feeReport"),
        item("/tai-khoan-ngan-hang", "Tài khoản ngân hàng", "bank"),
        item("/van-dong", "Đợt vận động", "campaign"),
      ],
    },
    {
      title: "TƯƠNG TÁC CƯ DÂN",
      items: [
        item("/thong-bao-da-gui", "Thông báo đã gửi", "sent"),
        item("/quan-ly-gop-y", "Quản lý góp ý & đánh giá", "feedbackAdmin"),
        item("/quan-ly-sua-chua", "Yêu cầu sửa chữa", "repair"),
        item("/quan-ly-gui-xe", "Đăng ký gửi xe", "vehicle"),
      ],
    },
    {
      title: "QUẢN TRỊ HỆ THỐNG",
      items: [item("/tai-khoan", "Tài khoản & phân quyền", "accounts")],
    },
  ],
  RESIDENT: [
    {
      title: "THÔNG TIN CƯ DÂN",
      items: [
        item("/ho-cua-toi", "Hộ của tôi", "myHousehold"),
        item("/de-nghi", "Đề nghị của tôi", "myRequests"),
      ],
    },
    {
      title: "TÀI CHÍNH & THANH TOÁN",
      items: [
        item("/cong-no-cua-toi", "Công nợ & nộp phí", "wallet"),
        item("/chuyen-khoan", "Chuyển khoản & mã QR", "qr"),
        item("/van-dong", "Đợt vận động", "campaign"),
      ],
    },
    {
      title: "TƯƠNG TÁC & THÔNG TIN",
      items: [
        item("/thong-bao", "Thông báo", "bell", { badge: "unread" }),
        item("/gop-y", "Góp ý & đánh giá", "feedback"),
        item("/sua-chua", "Yêu cầu sửa chữa", "repair"),
        item("/gui-xe", "Gửi xe", "vehicle"),
      ],
    },
  ],
  ACCOUNTANT: [
    {
      title: "TRA CỨU THÔNG TIN",
      items: [
        item("/can-ho", "Căn hộ", "apartment"),
        item("/ho-gia-dinh", "Hộ gia đình", "household"),
        item("/nhan-khau", "Nhân khẩu", "residents"),
        item("/tim-kiem", "Tìm kiếm nhanh", "search"),
      ],
    },
    {
      title: "QUẢN LÝ KHOẢN THU",
      items: [
        item("/khoan-thu", "Danh mục khoản thu", "fees"),
        item("/ky-thu", "Kỳ thu", "periods"),
        item("/thu-ho", "Thu hộ điện nước", "utility"),
        item("/van-dong", "Đợt vận động", "campaign"),
      ],
    },
    {
      title: "QUẢN LÝ THANH TOÁN",
      items: [
        item("/thu-tien", "Thu tiền mặt", "cash"),
        item("/phieu-thu", "Phiếu thu", "receipts"),
        item("/tai-khoan-ngan-hang", "Tài khoản ngân hàng", "bank"),
      ],
    },
    {
      title: "CÔNG NỢ & BÁO CÁO",
      items: [
        item("/cong-no", "Theo dõi công nợ", "debt"),
        item("/tong-quan-thu-phi", "Tổng quan thu phí", "feeOverview"),
        item("/bao-cao-thu-phi", "Báo cáo thu phí", "feeReport"),
      ],
    },
    {
      title: "TƯƠNG TÁC CƯ DÂN",
      items: [
        item("/thong-bao-da-gui", "Thông báo đã gửi", "sent"),
        item("/quan-ly-sua-chua", "Yêu cầu sửa chữa", "repair"),
        item("/quan-ly-gui-xe", "Đăng ký gửi xe", "vehicle"),
      ],
    },
  ],
  // AUTHORITY chỉ có các trang tra cứu/báo cáo đã mở cho vai trò này; không có
  // nghiệp vụ "đề nghị cư trú" và không nhận thông báo nên không có các mục đó.
  AUTHORITY: [
    {
      title: "TRA CỨU DÂN CƯ",
      items: [item("/tra-cuu-cu-tru", "Tra cứu cư trú", "lookup")],
    },
    {
      title: "QUẢN LÝ CƯ TRÚ",
      items: [
        item("/bao-cao-cu-tru?tab=movements", "Biến động dân cư", "movement"),
      ],
    },
    {
      title: "BÁO CÁO & THỐNG KÊ",
      items: [
        item("/bao-cao-cu-tru", "Báo cáo dân cư", "report", {
          notTab: "movements",
        }),
      ],
    },
  ],
};

/**
 * Menu của tài khoản: nhóm của vai trò chính đứng trước; tài khoản nhiều vai trò được
 * gộp thêm nhóm/mục của vai trò khác (không lặp mục). Nhóm CÁ NHÂN luôn ở cuối.
 */
export function buildMenu(roles = []) {
  const groups = [];
  const seen = new Set([HOME_ITEM.to]);
  for (const role of ROLE_PRIORITY) {
    if (!roles.includes(role)) continue;
    for (const group of MENUS[role]) {
      let target = groups.find((g) => g.title === group.title);
      if (!target) {
        target = { title: group.title, items: [] };
        groups.push(target);
      }
      for (const entry of group.items) {
        if (seen.has(entry.to)) continue;
        seen.add(entry.to);
        target.items.push(entry);
      }
    }
  }
  groups.push({
    title: PERSONAL_GROUP,
    items: [
      item("/ho-so", "Hồ sơ cá nhân", "profile"),
      { action: "logout", label: "Đăng xuất", icon: "logout" },
    ],
  });
  return groups.filter((g) => g.items.length);
}

export const sidebarSubtitle = (roles = []) =>
  primaryRole(roles) === "BQT" ? "QUẢN LÝ CHUNG CƯ" : "KHÔNG GIAN LÀM VIỆC";

/** Mục có đang được chọn không, xét cả route con (vd. /ho-gia-dinh/12) và tham số tab. */
export function isItemActive(entry, pathname, search = "") {
  if (!entry.to) return false;
  const [path, query] = entry.to.split("?");
  if (path === "/") return pathname === "/";
  if (pathname !== path && !pathname.startsWith(path + "/")) return false;
  const tab = new URLSearchParams(search).get("tab");
  const wanted = query ? new URLSearchParams(query).get("tab") : null;
  if (wanted) return tab === wanted;
  if (entry.notTab) return tab !== entry.notTab;
  return true;
}
