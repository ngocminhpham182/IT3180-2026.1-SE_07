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
// US-33: cư dân, BQT, kế toán gửi góp ý; chỉ BQT xem toàn bộ và phản hồi.
export const canSendFeedback = (roles = []) =>
  roles.some((r) => ["RESIDENT", "BQT", "ACCOUNTANT"].includes(r));
export const canManageFeedback = canManage;
// US-36: BQT lập/hủy biên bản giao nhận; Kế toán xem thống kê và xuất file.
export const canViewDonationStatistics = canReadResidents;
export const canManageHandovers = canManage;
// US-37: báo cáo dân cư cho Cơ quan chức năng và BQT.
export const canViewAuthorityReports = (roles = []) =>
  roles.some((r) => ["AUTHORITY", "BQT"].includes(r));
export const homeForRoles = (roles = []) =>
  canReadResidents(roles)
    ? "/ho-gia-dinh"
    : isResident(roles)
      ? "/ho-cua-toi"
      : isAuthority(roles)
        ? "/tra-cuu-cu-tru"
        : "/ho-so";
export const isSelf = (current, target) =>
  String(current?.id) === String(target?.id);
export const canAssignRoles = (current, target, roles) =>
  roles.length > 0 &&
  roles.every((r) => ROLES.includes(r)) &&
  new Set(roles).size === roles.length &&
  (!isSelf(current, target) || roles.includes("BQT")) &&
  (!roles.includes("RESIDENT") || Boolean(target.residentId));
