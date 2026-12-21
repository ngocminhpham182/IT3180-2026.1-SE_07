// Nhãn và quy tắc kiểm tra cho US-29/33/34/35/36/37.
import { validDate, vietnamToday } from "./supplement.js";

export const serviceTypeLabel = {
  ELECTRICITY: "Tiền điện",
  WATER: "Tiền nước",
  INTERNET: "Internet",
  PARKING_CAR: "Gửi ô tô",
  PARKING_MOTORBIKE: "Gửi xe máy",
  PARKING_BICYCLE: "Gửi xe đạp",
};
export const SERVICE_TYPES = Object.keys(serviceTypeLabel);
export const inputModeLabel = {
  FIXED_AMOUNT: "Nhập số tiền theo thông báo",
  METER_READING: "Nhập chỉ số công tơ",
  QUANTITY: "Nhập số lượng xe",
};
/** Cách nhập hợp lệ theo loại dịch vụ (bảng ở mục 5.1 của contract). */
export const allowedInputModes = (serviceType) =>
  String(serviceType).startsWith("PARKING_")
    ? ["QUANTITY"]
    : serviceType === "INTERNET"
      ? ["FIXED_AMOUNT"]
      : ["FIXED_AMOUNT", "METER_READING"];
export const periodStatusLabel = { OPEN: "Đang mở", CLOSED: "Đã đóng sổ" };

export const feedbackTypeLabel = {
  SUGGESTION: "Góp ý",
  COMPLAINT: "Phản ánh",
  SERVICE_RATING: "Đánh giá dịch vụ",
};
export const serviceCategoryLabel = {
  SECURITY: "An ninh",
  CLEANING: "Vệ sinh",
  ELEVATOR: "Thang máy",
  PARKING: "Gửi xe",
  ELECTRICITY_WATER: "Điện, nước",
  TECHNICAL: "Kỹ thuật",
  RECEPTION: "Lễ tân",
  FEE_BILLING: "Thu phí",
  OTHER: "Khác",
};
export const feedbackStatusLabel = {
  NEW: "Mới",
  IN_PROGRESS: "Đang xử lý",
  RESOLVED: "Đã giải quyết",
  REJECTED: "Từ chối",
};
export const feedbackStatusTone = {
  NEW: "blue",
  IN_PROGRESS: "amber",
  RESOLVED: "green",
  REJECTED: "slate",
};
/** Vòng đời trạng thái xử lý góp ý (mục 5.2). */
export const feedbackTransitions = (status) =>
  ({
    NEW: ["IN_PROGRESS", "RESOLVED", "REJECTED"],
    IN_PROGRESS: ["RESOLVED", "REJECTED"],
    RESOLVED: ["IN_PROGRESS"],
    REJECTED: ["IN_PROGRESS"],
  })[status] || [];

export function validateFeedback(f) {
  const e = {};
  if (!f.feedbackType) e.feedbackType = "Vui lòng chọn loại góp ý";
  if (!f.category) e.category = "Vui lòng chọn hạng mục dịch vụ";
  const content = String(f.content || "").trim();
  if (!content) e.content = "Nội dung góp ý không được để trống";
  else if (content.length > 5000) e.content = "Nội dung tối đa 5000 ký tự";
  if (String(f.title || "").trim().length > 200)
    e.title = "Tiêu đề tối đa 200 ký tự";
  const rating = f.rating === "" || f.rating == null ? null : Number(f.rating);
  if (f.feedbackType === "SERVICE_RATING" && rating == null)
    e.rating = "Vui lòng chọn số sao đánh giá";
  else if (
    rating != null &&
    (!Number.isInteger(rating) || rating < 1 || rating > 5)
  )
    e.rating = "Đánh giá từ 1 đến 5 sao";
  return e;
}
export const feedbackBody = (f) => ({
  feedbackType: f.feedbackType,
  category: f.category,
  rating: f.rating === "" || f.rating == null ? null : Number(f.rating),
  title: String(f.title || "").trim() || null,
  content: String(f.content || "").trim(),
  attachmentUrls: [],
});

export const reportTypeLabel = {
  FEE_SUMMARY: "Tổng hợp theo loại phí",
  HOUSEHOLD_DETAIL: "Chi tiết theo hộ",
  RECEIPT_LIST: "Bảng kê phiếu thu",
  DEBT_LIST: "Danh sách nợ đọng",
};
export const agingBucketLabel = {
  NOT_DUE: "Chưa đến hạn",
  DAYS_1_30: "Quá hạn 1–30 ngày",
  DAYS_31_60: "Quá hạn 31–60 ngày",
  DAYS_61_90: "Quá hạn 61–90 ngày",
  OVER_90: "Quá hạn trên 90 ngày",
};

const pad = (n) => String(n).padStart(2, "0");
const lastDay = (y, m) => new Date(Date.UTC(y, m, 0)).getUTCDate();
/** Khoảng ngày chọn nhanh cho báo cáo: tháng này, tháng trước, năm nay. */
export function quickRange(kind, today = vietnamToday()) {
  let [y, m] = today.split("-").map(Number);
  if (kind === "THIS_YEAR")
    return { fromDate: `${y}-01-01`, toDate: `${y}-12-31` };
  if (kind === "LAST_MONTH") {
    m -= 1;
    if (m === 0) {
      m = 12;
      y -= 1;
    }
  }
  return {
    fromDate: `${y}-${pad(m)}-01`,
    toDate: `${y}-${pad(m)}-${pad(lastDay(y, m))}`,
  };
}
const dayDiff = (a, b) =>
  Math.round((Date.parse(b) - Date.parse(a)) / 86400000);

/** US-35 AC3: kiểm tra khoảng thời gian ngay trên form trước khi gọi API. */
export function validateFeeReport(f, today = vietnamToday()) {
  const e = {};
  if (f.reportType === "DEBT_LIST") {
    if (f.asOfDate && !validDate(f.asOfDate)) e.asOfDate = "Ngày không hợp lệ";
    else if (f.asOfDate && f.asOfDate > today)
      e.asOfDate = "Ngày chốt số liệu không được ở tương lai";
    return e;
  }
  if (!f.fromDate || !f.toDate) {
    e[!f.fromDate ? "fromDate" : "toDate"] =
      "Vui lòng chọn khoảng thời gian báo cáo";
    return e;
  }
  if (!validDate(f.fromDate)) e.fromDate = "Ngày không hợp lệ";
  else if (!validDate(f.toDate)) e.toDate = "Ngày không hợp lệ";
  else if (f.fromDate > f.toDate)
    e.fromDate = "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc";
  else if (dayDiff(f.fromDate, f.toDate) + 1 > 366)
    e.toDate = "Khoảng thời gian tối đa 366 ngày";
  return e;
}
/** Bộ tham số gửi lên API báo cáo thu phí theo loại báo cáo. */
export function feeReportParams(f) {
  const type = f.reportType || "FEE_SUMMARY";
  const p = { reportType: type };
  if (type === "DEBT_LIST") p.asOfDate = f.asOfDate;
  else {
    p.fromDate = f.fromDate;
    p.toDate = f.toDate;
  }
  if (type !== "RECEIPT_LIST") p.feeCategoryId = f.feeCategoryId;
  if (type === "HOUSEHOLD_DETAIL" && f.paymentStatus !== "ALL")
    p.paymentStatus = f.paymentStatus;
  if (type === "RECEIPT_LIST") p.paymentMethod = f.paymentMethod;
  if (type === "HOUSEHOLD_DETAIL" || type === "DEBT_LIST") p.floor = f.floor;
  return p;
}

export const handoverStatusLabel = { ACTIVE: "Hiệu lực", CANCELLED: "Đã hủy" };
export function validateHandover(f, stats, today = vietnamToday()) {
  const e = {};
  if (!validDate(f.handoverDate))
    e.handoverDate = "Vui lòng chọn ngày giao nhận";
  else if (f.handoverDate > today)
    e.handoverDate = "Ngày giao nhận không được ở tương lai";
  else if (stats?.startDate && f.handoverDate < stats.startDate)
    e.handoverDate = "Ngày giao nhận không sớm hơn ngày bắt đầu đợt";
  const amount = Number(String(f.amount ?? "").replace(/[\s.,]/g, ""));
  if (
    !/^\d+$/.test(String(f.amount ?? "").replace(/[\s.,]/g, "")) ||
    amount <= 0
  )
    e.amount = "Số tiền giao nhận phải là số nguyên dương";
  else if (
    stats?.availableToHandover != null &&
    amount > Number(stats.availableToHandover)
  )
    e.amount = "Số tiền vượt quá số còn lại chưa giao";
  [
    ["location", "Vui lòng nhập địa điểm giao nhận"],
    ["delivererRepresentative", "Vui lòng nhập người đại diện bên giao"],
    ["delivererPosition", "Vui lòng nhập chức vụ bên giao"],
    ["receiverOrganization", "Vui lòng nhập đơn vị nhận"],
    ["receiverRepresentative", "Vui lòng nhập người đại diện bên nhận"],
    ["receiverPosition", "Vui lòng nhập chức vụ bên nhận"],
  ].forEach(([k, msg]) => {
    if (!String(f[k] || "").trim()) e[k] = msg;
  });
  return e;
}
export const handoverBody = (f) => ({
  handoverDate: f.handoverDate,
  amount: Number(String(f.amount).replace(/[\s.,]/g, "")),
  location: f.location.trim(),
  delivererRepresentative: f.delivererRepresentative.trim(),
  delivererPosition: f.delivererPosition.trim(),
  receiverOrganization: f.receiverOrganization.trim(),
  receiverRepresentative: f.receiverRepresentative.trim(),
  receiverPosition: f.receiverPosition.trim(),
  receiverPhone: String(f.receiverPhone || "").trim() || null,
  witnesses:
    String(f.witnessName || "").trim() && String(f.witnessPosition || "").trim()
      ? [
          {
            fullName: f.witnessName.trim(),
            position: f.witnessPosition.trim(),
          },
        ]
      : [],
  note: String(f.note || "").trim() || null,
});

// US-37: dùng đúng enum cư trú của backend (TEMPORARY_RESIDENCE, không phải TEMPORARY_RESIDENT).
export const residencyFilterOptions = [
  ["ALL", "Tất cả tình trạng"],
  ["RESIDING", "Đang cư trú"],
  ["TEMPORARY_RESIDENCE", "Tạm trú"],
  ["TEMPORARILY_ABSENT", "Tạm vắng"],
];
export const movementTypeLabel = {
  MOVE_IN: "Chuyển đến",
  MOVE_OUT: "Chuyển đi",
  TRANSFER: "Chuyển hộ",
  BIRTH: "Khai sinh",
  DEATH: "Qua đời",
  TEMPORARY_ABSENCE: "Tạm vắng",
  TEMPORARY_RESIDENCE: "Tạm trú",
  RETURN: "Trở về",
};
/** US-37 AC4: mức PERSONAL cần mục đích; BQT cần thêm số văn bản yêu cầu. */
export function validatePersonalAccess(f, needReference) {
  const e = {};
  const purpose = String(f.purpose || "").trim();
  if (purpose.length < 5 || purpose.length > 255)
    e.purpose = "Vui lòng nhập mục đích sử dụng dữ liệu (5–255 ký tự)";
  const ref = String(f.requestReference || "").trim();
  if (needReference && !ref)
    e.requestReference =
      "Vui lòng nhập số văn bản yêu cầu của cơ quan có thẩm quyền";
  else if (ref.length > 100) e.requestReference = "Tối đa 100 ký tự";
  return e;
}
