export const ROLES = ["BQT", "ACCOUNTANT", "RESIDENT", "AUTHORITY"];
export const canReadResidents = (roles = []) =>
  roles.some((r) => ["BQT", "ACCOUNTANT"].includes(r));
export const canManage = (roles = []) => roles.includes("BQT");
export const isResident = (roles = []) => roles.includes("RESIDENT");
export const isAuthority = (roles = []) => roles.includes("AUTHORITY");
// US-15/16: thu tiền, xem công nợ và ghi nhận đóng góp do BQT hoặc Kế toán.
export const canCollectPayment = canReadResidents;
// US-18: chỉ Ban quản trị tạo, sửa, đóng/mở đợt vận động.
export const canManageCampaigns = canManage;
export const canViewCampaigns = (roles = []) =>
  roles.some((r) => ["BQT", "ACCOUNTANT", "RESIDENT"].includes(r));
// US-24/25: Kế toán hoặc BQT phát thông báo thu phí, nhắc nợ và xem lịch sử gửi.
export const canSendBillingNotifications = canReadResidents;
// US-26: chỉ Ban quản trị soạn thông báo chung; US-21: chỉ BQT sửa tài khoản nhận tiền.
export const canBroadcast = canManage;
export const canEditBankConfig = canManage;
// US-29/34/35: thu hộ, tổng quan và báo cáo thu phí do BQT hoặc Kế toán.
export const canManageUtilityCharges = canReadResidents;
export const canConfigureUtilityRates = canManage;
export const canViewFeeReports = canReadResidents;
// US-33: chỉ cư dân gửi góp ý & đánh giá; BQT xem toàn bộ và phản hồi.
export const canSendFeedback = isResident;
export const canManageFeedback = canManage;
// US-31/32: cư dân gửi yêu cầu sửa chữa; BQT và Kế toán tiếp nhận, cập nhật tiến độ.
export const canSendRepairRequests = isResident;
export const canManageRepairRequests = canReadResidents;
// US-28/30: cư dân đăng ký gửi xe; BQT và Kế toán duyệt, xếp chỗ.
export const canRegisterVehicles = isResident;
export const canManageVehicles = canReadResidents;
// US-36: BQT lập/hủy biên bản giao nhận; Kế toán xem thống kê và xuất file.
export const canViewDonationStatistics = canReadResidents;
export const canManageHandovers = canManage;
// US-37: báo cáo dân cư cho Cơ quan chức năng và BQT.
export const canViewAuthorityReports = (roles = []) =>
  roles.some((r) => ["AUTHORITY", "BQT"].includes(r));
// Mọi vai trò đều có dashboard riêng ở Trang chủ; tài khoản chưa có vai trò về hồ sơ.
export const homeForRoles = (roles = []) =>
  roles.some((r) => ROLES.includes(r)) ? "/" : "/ho-so";
export const isSelf = (current, target) =>
  String(current?.id) === String(target?.id);
export const canAssignRoles = (current, target, roles) =>
  roles.length > 0 &&
  roles.every((r) => ROLES.includes(r)) &&
  new Set(roles).size === roles.length &&
  (!isSelf(current, target) || roles.includes("BQT")) &&
  (!roles.includes("RESIDENT") || Boolean(target.residentId));
