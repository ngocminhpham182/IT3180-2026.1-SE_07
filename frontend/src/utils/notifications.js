// US-21/24/25/26/27: nhãn hiển thị, kiểm tra biểu mẫu và dựng body theo API Contract.
export const notificationTypeLabel = {
  FEE_NOTICE: "Thông báo phí",
  DEBT_REMINDER: "Nhắc nợ",
  MAINTENANCE: "Bảo trì",
  UTILITY: "Điện / nước",
  SECURITY: "An ninh trật tự",
  GENERAL: "Thông báo chung",
};
export const notificationTypeTone = {
  FEE_NOTICE: "blue",
  DEBT_REMINDER: "red",
  MAINTENANCE: "amber",
  UTILITY: "amber",
  SECURITY: "red",
  GENERAL: "slate",
};
/** Loại Ban quản trị tự soạn (US-26); phí và nhắc nợ phát từ màn hình kỳ thu. */
export const broadcastTypes = ["MAINTENANCE", "UTILITY", "SECURITY", "GENERAL"];
export const priorityLabel = {
  IMPORTANT: "Quan trọng",
  NORMAL: "Thông thường",
};
export const targetTypeLabel = {
  SINGLE_HOUSEHOLD: "Một hộ",
  HOUSEHOLD_GROUP: "Nhóm hộ",
  BY_FLOOR: "Theo tầng",
  ALL_HOUSEHOLDS: "Toàn bộ tòa nhà",
};
export const batchStatusLabel = {
  COMPLETED: "Hoàn tất",
  PARTIAL_FAILURE: "Gửi một phần",
  FAILED: "Gửi thất bại",
};
export const batchStatusTone = {
  COMPLETED: "green",
  PARTIAL_FAILURE: "amber",
  FAILED: "red",
};
export const deliveryStatusLabel = {
  SENT: "Đã gửi",
  FAILED: "Gửi lỗi",
  SKIPPED: "Bỏ qua",
};
export const deliveryStatusTone = {
  SENT: "green",
  FAILED: "red",
  SKIPPED: "amber",
};
export const deliveryReasonLabel = {
  MISSING_CONTACT: "Hộ chưa có tài khoản cư dân hoặc thông tin liên hệ",
  DELIVERY_CHANNEL_ERROR: "Lỗi kết nối kênh gửi thông báo",
};
export const reasonText = (item) =>
  item?.detail ||
  item?.failureDetail ||
  deliveryReasonLabel[item?.reason || item?.failureReason] ||
  item?.reason ||
  item?.failureReason ||
  "—";

/** US-27 AC4: bảo trì, điện/nước, an ninh luôn là thông báo quan trọng. */
export const priorityFor = (type, priority) =>
  type === "GENERAL" ? priority || "NORMAL" : "IMPORTANT";

export const TITLE_MAX = 200;
export const CONTENT_MAX = 5000;
export const CUSTOM_MESSAGE_MAX = 1000;

/** "2, 3 5" -> { floors: [2, 3, 5], invalid: false }. */
export function parseFloors(text) {
  const parts = String(text || "")
    .split(/[\s,;]+/)
    .filter(Boolean);
  const invalid = parts.some(
    (p) => !/^-?\d{1,3}$/.test(p) || Math.abs(Number(p)) > 200,
  );
  return {
    floors: invalid ? [] : [...new Set(parts.map(Number))],
    invalid,
  };
}

export function validateBroadcast(f) {
  const e = {};
  if (!broadcastTypes.includes(f.type))
    e.type = "Vui lòng chọn loại thông báo.";
  const title = (f.title || "").trim();
  if (!title) e.title = "Vui lòng nhập tiêu đề.";
  else if (title.length > TITLE_MAX)
    e.title = `Tiêu đề tối đa ${TITLE_MAX} ký tự.`;
  const content = (f.content || "").trim();
  if (!content) e.content = "Vui lòng nhập nội dung thông báo.";
  else if (content.length > CONTENT_MAX)
    e.content = `Nội dung tối đa ${CONTENT_MAX} ký tự.`;
  if (!targetTypeLabel[f.targetType])
    e.targetType = "Vui lòng chọn đối tượng nhận.";
  const count = (f.households || []).length;
  if (f.targetType === "SINGLE_HOUSEHOLD" && count !== 1)
    e.householdIds = "Vui lòng chọn đúng một hộ gia đình.";
  if (f.targetType === "HOUSEHOLD_GROUP" && count === 0)
    e.householdIds = "Vui lòng chọn ít nhất một hộ gia đình.";
  if (f.targetType === "BY_FLOOR") {
    const { floors, invalid } = parseFloors(f.floors);
    if (invalid)
      e.floors = "Tầng phải là số, cách nhau bằng dấu phẩy. Ví dụ: 2, 3.";
    else if (!floors.length) e.floors = "Vui lòng nhập ít nhất một tầng.";
  }
  return e;
}

export function broadcastBody(f) {
  const byHousehold = ["SINGLE_HOUSEHOLD", "HOUSEHOLD_GROUP"].includes(
    f.targetType,
  );
  return {
    type: f.type,
    priority: priorityFor(f.type, f.priority),
    title: f.title.trim(),
    content: f.content.trim(),
    targetType: f.targetType,
    householdIds: byHousehold ? f.households.map((h) => h.id) : null,
    floors: f.targetType === "BY_FLOOR" ? parseFloors(f.floors).floors : null,
  };
}

// ----- US-21: tài khoản ngân hàng & mã QR tĩnh -----
export const QR_MAX_BYTES = 500 * 1024;
export const QR_FILE_TYPES = [
  "image/png",
  "image/jpeg",
  "image/webp",
  "image/gif",
];
const QR_URL = /^https?:\/\/\S+$/i;
const QR_DATA = /^data:image\/(png|jpeg|webp|gif);base64,[A-Za-z0-9+/=]+$/;
/** Chỉ hiển thị ảnh QR từ http(s) hoặc ảnh nhúng, không nhận lược đồ khác. */
export const isSafeImageUrl = (url) =>
  typeof url === "string" && (QR_URL.test(url) || QR_DATA.test(url));

export function validateBankConfig(f) {
  const e = {};
  const need = (key, label, max) => {
    const v = (f[key] || "").trim();
    if (!v) e[key] = `Vui lòng nhập ${label}.`;
    else if (v.length > max) e[key] = `Tối đa ${max} ký tự.`;
    return v;
  };
  need("bankCode", "mã ngân hàng", 30);
  need("bankName", "tên ngân hàng", 150);
  const account = need("accountNumber", "số tài khoản", 50);
  if (account && !/^[0-9A-Za-z]+$/.test(account))
    e.accountNumber = "Số tài khoản chỉ gồm chữ số hoặc chữ cái không dấu.";
  need("accountHolder", "tên chủ tài khoản", 150);
  const qr = (f.qrImageUrl || "").trim();
  if (!qr) e.qrImageUrl = "Vui lòng nhập đường dẫn hoặc tải ảnh mã QR.";
  else if (!isSafeImageUrl(qr))
    e.qrImageUrl =
      "Ảnh mã QR phải là đường dẫn http(s) hoặc tệp ảnh PNG/JPEG/WEBP/GIF.";
  return e;
}

export const bankConfigBody = (f) => ({
  bankCode: f.bankCode.trim().toUpperCase(),
  bankName: f.bankName.trim(),
  accountNumber: f.accountNumber.trim(),
  accountHolder: f.accountHolder.trim(),
  qrImageUrl: f.qrImageUrl.trim(),
});

/** Báo cho thanh điều hướng cập nhật số thông báo chưa đọc. */
export const notifyUnreadChanged = () =>
  window.dispatchEvent(new CustomEvent("bluemoon:notifications-changed"));
