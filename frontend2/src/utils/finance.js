// Nhãn, quy tắc kiểm tra và tiện ích tài chính cho Sprint 2 (US-15/16/17/18).
import { validDate, vietnamToday } from "./supplement.js";

export const paymentStatusLabel = {
  PAID: "Đã nộp đủ",
  PARTIALLY_PAID: "Nộp một phần",
  UNPAID: "Chưa nộp",
  OVERDUE: "Quá hạn",
};
export const paymentStatusTone = {
  PAID: "green",
  PARTIALLY_PAID: "amber",
  UNPAID: "red",
  OVERDUE: "red",
};
export const debtFilterOptions = [
  ["ALL", "Tất cả trạng thái"],
  ["PAID", "Đã nộp đủ"],
  ["PARTIALLY_PAID", "Nộp một phần"],
  ["UNPAID", "Chưa nộp"],
  ["OVERDUE", "Còn nợ quá hạn"],
];
export const paymentMethodLabel = {
  CASH: "Tiền mặt",
  TRANSFER: "Chuyển khoản",
};
export const campaignStatusLabel = { OPEN: "Đang vận động", CLOSED: "Đã đóng" };
export const feeKindLabel = { MANDATORY: "Bắt buộc", VOLUNTARY: "Tự nguyện" };
export const searchTypeOptions = [
  ["", "Tự động nhận diện"],
  ["IDENTITY_NUMBER", "Số CCCD/CMND"],
  ["FULL_NAME", "Họ và tên"],
  ["HOUSEHOLD_CODE", "Mã hộ khẩu"],
  ["APARTMENT_NO", "Số căn hộ"],
];

/** Số tiền VND luôn là số nguyên dương, cho phép người dùng gõ dấu chấm/phẩy/khoảng trắng phân tách. */
export const parseMoney = (value) => {
  const raw = String(value ?? "").replace(/[\s.,]/g, "");
  return /^\d+$/.test(raw) ? Number(raw) : NaN;
};
export const outstandingOf = (item) =>
  Math.max(
    0,
    Number(
      item?.outstandingAmount ??
        Number(item?.amountDue || 0) - Number(item?.paidAmount || 0),
    ),
  );
export const percent = (part, total) =>
  Number(total) > 0
    ? Math.min(100, Math.round((Number(part || 0) / Number(total)) * 1000) / 10)
    : 0;
export const formatPercent = (v) =>
  `${Number(v || 0).toLocaleString("vi-VN", { maximumFractionDigits: 1 })}%`;

/** Đợt vận động không còn nhận đóng góp khi đã đóng hoặc đã qua ngày kết thúc (AC4 – US-18). */
export const campaignAcceptsDonations = (c, today = vietnamToday()) =>
  Boolean(c) && c.status === "OPEN" && (!c.endDate || today <= c.endDate);

const MAX_MONEY = 100_000_000_000;

/** Kiểm tra form thu tiền mặt (US-15). `selection` = { [receivableId]: "số tiền" }. */
export function validateCashPayment(form, items, today = vietnamToday()) {
  const e = {};
  if (!form.householdId) e.householdId = "Chọn hộ gia đình nộp tiền.";
  if (!validDate(form.paymentDate) || form.paymentDate > today)
    e.paymentDate = "Ngày nộp hợp lệ, không được ở tương lai.";
  if ((form.note || "").length > 500) e.note = "Ghi chú tối đa 500 ký tự.";
  const chosen = Object.keys(form.selection || {});
  if (!chosen.length) e.items = "Chọn ít nhất một khoản cần thu.";
  for (const id of chosen) {
    const item = items.find((x) => String(x.receivableId) === String(id));
    const amount = parseMoney(form.selection[id]);
    const outstanding = outstandingOf(item);
    if (!item) e[`amount-${id}`] = "Khoản thu không còn trong danh sách nợ.";
    else if (!Number.isFinite(amount) || amount <= 0)
      e[`amount-${id}`] = "Số tiền phải là số nguyên lớn hơn 0.";
    else if (amount > outstanding)
      e[`amount-${id}`] = "Không được vượt quá số còn nợ.";
  }
  return e;
}
export const cashPaymentBody = (form, items) => ({
  householdId: Number(form.householdId),
  paymentDate: form.paymentDate,
  note: (form.note || "").trim(),
  items: Object.keys(form.selection).map((id) => {
    const item = items.find((x) => String(x.receivableId) === String(id));
    return {
      receivableId: Number(id),
      amount: parseMoney(form.selection[id]),
      expectedVersion: Number(item?.version ?? 0),
    };
  }),
});

/** Kiểm tra form đợt vận động (US-18 AC1, AC3). */
export function validateCampaign(f, editing = false) {
  const e = {};
  const code = (f.code || "").trim();
  if (!editing && !/^[A-Za-z0-9_]{2,30}$/.test(code))
    e.code = "Mã gồm 2–30 ký tự: chữ không dấu, số hoặc dấu _.";
  const title = (f.title || "").trim();
  if (title.length < 3 || title.length > 200)
    e.title = "Tên đợt vận động gồm 3–200 ký tự.";
  if ((f.description || "").length > 2000)
    e.description = "Mô tả tối đa 2000 ký tự.";
  if (String(f.targetAmount ?? "").trim() !== "") {
    const target = parseMoney(f.targetAmount);
    if (!Number.isFinite(target) || target > MAX_MONEY)
      e.targetAmount = "Mục tiêu là số tiền nguyên, không âm.";
  }
  if (!validDate(f.startDate)) e.startDate = "Chọn ngày bắt đầu hợp lệ.";
  if (!validDate(f.endDate)) e.endDate = "Chọn ngày kết thúc hợp lệ.";
  else if (validDate(f.startDate) && f.endDate < f.startDate)
    e.endDate = "Ngày kết thúc không được sớm hơn ngày bắt đầu.";
  return e;
}
export function campaignBody(f, editing = false) {
  const body = {
    title: f.title.trim(),
    description: (f.description || "").trim(),
    targetAmount:
      String(f.targetAmount ?? "").trim() === ""
        ? 0
        : parseMoney(f.targetAmount),
    startDate: f.startDate,
    endDate: f.endDate,
  };
  if (!editing) body.code = f.code.trim().toUpperCase();
  return body;
}

/** Kiểm tra form ghi nhận đóng góp (US-18 AC2, AC3). */
export function validateDonation(f, today = vietnamToday()) {
  const e = {};
  const name = (f.donorName || "").trim();
  if (!name || name.length > 150)
    e.donorName = "Tên người/hộ đóng góp gồm 1–150 ký tự.";
  const amount = parseMoney(f.amount);
  if (!Number.isFinite(amount) || amount <= 0 || amount > MAX_MONEY)
    e.amount = "Số tiền đóng góp phải là số nguyên lớn hơn 0.";
  if (!validDate(f.donationDate) || f.donationDate > today)
    e.donationDate = "Ngày đóng góp hợp lệ, không được ở tương lai.";
  if (f.fromHousehold && !f.householdId)
    e.householdId = "Chọn hộ đóng góp hoặc bỏ chọn “Hộ trong tòa nhà”.";
  if ((f.note || "").length > 500) e.note = "Ghi chú tối đa 500 ký tự.";
  return e;
}
export const donationBody = (f) => ({
  householdId: f.fromHousehold && f.householdId ? Number(f.householdId) : null,
  residentId: f.fromHousehold && f.residentId ? Number(f.residentId) : null,
  donorName: f.donorName.trim(),
  amount: parseMoney(f.amount),
  donationDate: f.donationDate,
  note: (f.note || "").trim(),
});
