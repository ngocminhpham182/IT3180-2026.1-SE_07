// US-28, US-30, US-31, US-32: nhãn hiển thị, luồng trạng thái và kiểm tra form
// của yêu cầu sửa chữa và đăng ký gửi xe.

export const repairStatusLabel = {
  NEW: "Mới",
  IN_PROGRESS: "Đang xử lý",
  DONE: "Đã xong",
  REJECTED: "Từ chối",
};
export const repairStatusTone = {
  NEW: "blue",
  IN_PROGRESS: "amber",
  DONE: "green",
  REJECTED: "slate",
};
export const repairCategoryLabel = {
  ELECTRICITY: "Điện",
  WATER: "Nước",
  ELEVATOR: "Thang máy",
  STRUCTURE: "Kết cấu, tường, trần",
  EQUIPMENT: "Thiết bị chung",
  OTHER: "Khác",
};
// Đã xong / Từ chối là trạng thái kết thúc (US-32 AC3).
export const repairTransitions = (status) =>
  ({
    NEW: ["IN_PROGRESS", "DONE", "REJECTED"],
    IN_PROGRESS: ["DONE", "REJECTED"],
  })[status] || [];

export function validateRepair(f, now = new Date()) {
  const e = {};
  if (!f.category) e.category = "Vui lòng chọn hạng mục";
  const description = String(f.description || "").trim();
  if (!description) e.description = "Mô tả sự cố không được để trống";
  else if (description.length > 5000) e.description = "Mô tả tối đa 5000 ký tự";
  const location = String(f.location || "").trim();
  if (!location) e.location = "Vị trí xảy ra sự cố không được để trống";
  else if (location.length > 200) e.location = "Vị trí tối đa 200 ký tự";
  if (String(f.title || "").trim().length > 200)
    e.title = "Tiêu đề tối đa 200 ký tự";
  if (f.occurredAt && new Date(f.occurredAt) > now)
    e.occurredAt = "Thời điểm xảy ra không được ở tương lai";
  return e;
}
export const repairBody = (f) => ({
  category: f.category,
  title: String(f.title || "").trim() || null,
  description: String(f.description || "").trim(),
  location: String(f.location || "").trim(),
  // input datetime-local trả "yyyy-MM-ddTHH:mm"; backend nhận giờ địa phương.
  occurredAt: f.occurredAt
    ? f.occurredAt.length === 16
      ? `${f.occurredAt}:00`
      : f.occurredAt
    : null,
  attachmentUrls: [],
  attachmentIds: (f.attachments || []).map((a) => a.id),
});

export const MAX_REPAIR_ATTACHMENTS = 5;
export const MAX_REPAIR_ATTACHMENT_BYTES = 5 * 1024 * 1024;
/** Kiểm tra ảnh trước khi tải lên; trả thông báo lỗi hoặc chuỗi rỗng. */
export function repairAttachmentError(file, currentCount = 0) {
  if (currentCount >= MAX_REPAIR_ATTACHMENTS)
    return `Tối đa ${MAX_REPAIR_ATTACHMENTS} ảnh cho một yêu cầu`;
  if (!["image/jpeg", "image/png", "image/webp"].includes(file?.type))
    return "Chỉ nhận ảnh JPG, PNG hoặc WEBP";
  if (file.size > MAX_REPAIR_ATTACHMENT_BYTES) return "Ảnh tối đa 5 MB";
  return "";
}

export const vehicleTypeLabel = {
  MOTORBIKE: "Xe máy",
  CAR: "Ô tô",
  BICYCLE: "Xe đạp",
};
export const vehicleStatusLabel = {
  PENDING: "Chờ duyệt",
  ACTIVE: "Đang gửi",
  REJECTED: "Từ chối",
  CANCELLED: "Đã ngừng",
};
export const vehicleStatusTone = {
  PENDING: "amber",
  ACTIVE: "green",
  REJECTED: "red",
  CANCELLED: "slate",
};
export const vehicleTransitions = (status) =>
  ({
    PENDING: ["ACTIVE", "REJECTED", "CANCELLED"],
    ACTIVE: ["CANCELLED"],
  })[status] || [];
/** Thao tác trên màn hình duyệt: xe đang gửi còn đổi được chỗ để xe (vẫn ACTIVE). */
export const vehicleReviewChoices = (status) =>
  status === "ACTIVE" ? ["ACTIVE", "CANCELLED"] : vehicleTransitions(status);
export const vehicleReviewLabel = (from, to) =>
  from === "ACTIVE" && to === "ACTIVE"
    ? "Đổi chỗ để xe"
    : vehicleActionLabel[to];
export const vehicleActionLabel = {
  ACTIVE: "Duyệt đăng ký",
  REJECTED: "Từ chối",
  CANCELLED: "Ngừng gửi xe",
};

export const normalizePlate = (v) =>
  String(v || "")
    .replace(/\s+/g, "")
    .toUpperCase();

export function validateVehicle(f) {
  const e = {};
  if (!f.vehicleType) e.vehicleType = "Vui lòng chọn loại xe";
  const plate = normalizePlate(f.licensePlate);
  if (f.vehicleType && f.vehicleType !== "BICYCLE" && !plate)
    e.licensePlate = "Vui lòng nhập biển số xe";
  else if (plate && !/^[0-9A-ZĐ.-]{4,20}$/.test(plate))
    e.licensePlate =
      "Biển số chỉ gồm chữ, số, dấu chấm và gạch nối (4 đến 20 ký tự)";
  if (String(f.brand || "").trim().length > 100)
    e.brand = "Nhãn hiệu tối đa 100 ký tự";
  if (String(f.color || "").trim().length > 50)
    e.color = "Màu xe tối đa 50 ký tự";
  if (String(f.note || "").trim().length > 500)
    e.note = "Ghi chú tối đa 500 ký tự";
  return e;
}
export const vehicleBody = (f) => ({
  vehicleType: f.vehicleType,
  licensePlate: normalizePlate(f.licensePlate) || null,
  brand: String(f.brand || "").trim() || null,
  color: String(f.color || "").trim() || null,
  note: String(f.note || "").trim() || null,
});

export function validateVehicleReview(f) {
  const e = {};
  if (!f.status) e.status = "Vui lòng chọn thao tác";
  if (f.status === "REJECTED" && !String(f.reason || "").trim())
    e.reason = "Vui lòng nhập lý do từ chối";
  else if (String(f.reason || "").trim().length > 500)
    e.reason = "Lý do tối đa 500 ký tự";
  if (String(f.parkingSlot || "").trim().length > 30)
    e.parkingSlot = "Chỗ để xe tối đa 30 ký tự";
  return e;
}
export const vehicleReviewBody = (f) => ({
  status: f.status,
  parkingSlot:
    f.status === "ACTIVE" ? String(f.parkingSlot || "").trim() || null : null,
  reason: String(f.reason || "").trim() || null,
});
