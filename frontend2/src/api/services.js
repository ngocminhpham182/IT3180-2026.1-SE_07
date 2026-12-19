import { api, download, fetchBlob, upload } from "./http";
export const meApi = {
  household: (opts) => api.get("/me/household", undefined, opts),
  requests: (params, opts) => api.get("/me/resident-requests", params, opts),
  request: (id, opts) =>
    api.get(`/me/resident-requests/${id}`, undefined, opts),
  submit: (data) => api.post("/me/resident-requests", data),
  cancel: (id) => api.post(`/me/resident-requests/${id}/cancel`),
};
export const requestApi = {
  list: (params, opts) => api.get("/resident-requests", params, opts),
  get: (id, opts) => api.get(`/resident-requests/${id}`, undefined, opts),
  approve: (id, note) =>
    api.post(`/resident-requests/${id}/approve`, note ? { note } : {}),
  reject: (id, reason) =>
    api.post(`/resident-requests/${id}/reject`, { reason }),
};
// Các API cũ và bổ sung US-03/04/12/13/14 theo API Contract Sprint 1 v5.
export const authApi = {
  login: (data) => api.post("/auth/login", data, { skipAuth: true }),
  me: () => api.get("/me"),
  updateMe: (data) => api.put("/me", data),
  changePassword: (data) => api.patch("/me/password", data),
};
export const apartmentApi = {
  list: (params, opts) => api.get("/apartments", params, opts),
  get: (id) => api.get(`/apartments/${id}`),
  create: (data) => api.post("/apartments", data),
  update: (id, data) => api.put(`/apartments/${id}`, data),
};
export const householdApi = {
  list: (params, opts) => api.get("/households", params, opts),
  get: (id) => api.get(`/households/${id}`),
  create: (data) => api.post("/households", data),
  update: (id, data) => api.put(`/households/${id}`, data),
  updateHead: (id, residentId) =>
    api.put(`/households/${id}/head`, { residentId }),
  updateStatus: (id, status) =>
    api.patch(`/households/${id}/status`, { status }),
  residents: (id, status) =>
    api.get(`/households/${id}/residents`, status ? { status } : undefined),
  addResident: (id, data) => api.post(`/households/${id}/residents`, data),
};
export const residentApi = {
  list: (params, opts) => api.get("/residents", params, opts),
  get: (id) => api.get(`/residents/${id}`),
  update: (id, data) => api.put(`/residents/${id}`, data),
  remove: (id) => api.delete(`/residents/${id}`),
};
export const movementApi = {
  list: (id, opts) => api.get(`/residents/${id}/movements`, undefined, opts),
  create: (id, data) => api.post(`/residents/${id}/movements`, data),
};
export const searchApi = {
  search: (params, opts) => api.get("/search", params, opts),
};
export const feeApi = {
  list: (params, opts) => api.get("/fee-categories", params, opts),
  get: (id) => api.get(`/fee-categories/${id}`),
  create: (data) => api.post("/fee-categories", data),
  update: (id, data) => api.put(`/fee-categories/${id}`, data),
  updateStatus: (id, active) =>
    api.patch(`/fee-categories/${id}/status`, { active }),
  preview: (data) => api.post("/fee-calculation/preview", data),
};
export const periodApi = {
  list: (params, opts) => api.get("/billing-periods", params, opts),
  get: (id) => api.get(`/billing-periods/${id}`),
  create: (data) => api.post("/billing-periods", data),
  update: (id, data) => api.put(`/billing-periods/${id}`, data),
  remove: (id) => api.delete(`/billing-periods/${id}`),
  generate: (id, dryRun = false) =>
    api.post(`/billing-periods/${id}/generate${dryRun ? "?dryRun=true" : ""}`),
  receivables: (id, params, opts) =>
    api.get(`/billing-periods/${id}/receivables`, params, opts),
  updateStatus: (id, status) =>
    api.patch(`/billing-periods/${id}/status`, { status }),
};
export const userApi = {
  roles: () => api.get("/roles"),
  list: (params, opts) => api.get("/users", params, opts),
  get: (id) => api.get(`/users/${id}`),
  create: (data) => api.post("/users", data),
  updateRoles: (id, roles) => api.put(`/users/${id}/roles`, { roles }),
  updateStatus: (id, active) => api.patch(`/users/${id}/status`, { active }),
  resetPassword: (id, data) =>
    api.post(`/users/${id}/password-reset`, data || {}),
};
// Sprint 2 – US-07/15/16/17/18 theo API_CONTRACT_SPRINT2.
export const authorityApi = {
  verify: (params, opts) =>
    api.get("/authority/residence/verify", params, opts),
  household: (id, opts) =>
    api.get(`/authority/households/${id}`, undefined, opts),
  resident: (id, opts) =>
    api.get(`/authority/residents/${id}`, undefined, opts),
};
export const paymentApi = {
  payCash: (data) => api.post("/payments/cash", data),
  receipts: (params, opts) => api.get("/payments/receipts", params, opts),
  receipt: (id, opts) => api.get(`/payments/receipts/${id}`, undefined, opts),
};
export const debtApi = {
  householdDebts: (periodId, params, opts) =>
    api.get(`/billing-periods/${periodId}/household-debts`, params, opts),
  summary: (periodId, opts) =>
    api.get(`/billing-periods/${periodId}/debt-summary`, undefined, opts),
  householdDetails: (householdId, params, opts) =>
    api.get(`/households/${householdId}/debt-details`, params, opts),
};
export const meFinanceApi = {
  receivables: (params, opts) => api.get("/me/receivables", params, opts),
  summary: (opts) => api.get("/me/receivables/summary", undefined, opts),
  payments: (params, opts) => api.get("/me/payments", params, opts),
  payment: (id, opts) => api.get(`/me/payments/${id}`, undefined, opts),
  donations: (params, opts) => api.get("/me/donations", params, opts),
};
export const donationApi = {
  list: (params, opts) => api.get("/donation-campaigns", params, opts),
  get: (id, opts) => api.get(`/donation-campaigns/${id}`, undefined, opts),
  create: (data) => api.post("/donation-campaigns", data),
  update: (id, data) => api.put(`/donation-campaigns/${id}`, data),
  updateStatus: (id, status) =>
    api.patch(`/donation-campaigns/${id}/status`, { status }),
  record: (id, data) => api.post(`/donation-campaigns/${id}/donations`, data),
  donations: (id, params, opts) =>
    api.get(`/donation-campaigns/${id}/donations`, params, opts),
};
// US-21/24/25/26/27 theo API_CONTRACT_US21_24_25_26_27.
export const paymentConfigApi = {
  getBankTransfer: (opts) =>
    api.get("/payment-settings/bank-transfer", undefined, opts),
  updateBankTransfer: (data) =>
    api.put("/payment-settings/bank-transfer", data),
};
export const mePaymentApi = {
  getPaymentInfo: (params, opts) => api.get("/me/payment-info", params, opts),
};
export const notificationApi = {
  sendFeeNotices: (periodId, data) =>
    api.post(
      `/billing-periods/${periodId}/notifications/fee-notices`,
      data || {},
    ),
  sendDebtReminders: (periodId, data) =>
    api.post(
      `/billing-periods/${periodId}/notifications/debt-reminders`,
      data || {},
    ),
  broadcast: (data) => api.post("/notifications/broadcast", data),
  listBatches: (params, opts) =>
    api.get("/notifications/batches", params, opts),
  getBatch: (batchId, opts) =>
    api.get(`/notifications/batches/${batchId}`, undefined, opts),
  getBatchDeliveries: (batchId, params, opts) =>
    api.get(`/notifications/batches/${batchId}/deliveries`, params, opts),
  retryBatch: (batchId) => api.post(`/notifications/batches/${batchId}/retry`),
};
export const meNotificationApi = {
  list: (params, opts) => api.get("/me/notifications", params, opts),
  get: (id, opts) => api.get(`/me/notifications/${id}`, undefined, opts),
  markRead: (id) => api.patch(`/me/notifications/${id}/read`),
  markAllRead: () => api.patch("/me/notifications/read-all"),
};
// US-29/33/34/35/36/37 theo API_CONTRACT_US29_33_34_35_36_37.
export const utilityApi = {
  listRates: (opts) => api.get("/utility-rates", undefined, opts),
  updateRate: (serviceType, data) =>
    api.put(`/utility-rates/${serviceType}`, data),
  listCharges: (periodId, params, opts) =>
    api.get(`/billing-periods/${periodId}/utility-charges`, params, opts),
  saveCharges: (periodId, data) =>
    api.put(`/billing-periods/${periodId}/utility-charges`, data),
  // US-28: lập khoản thu hộ gửi xe của kỳ từ danh sách xe đang gửi.
  generateParking: (periodId) =>
    api.post(`/billing-periods/${periodId}/utility-charges/parking/generate`),
  deleteCharge: (periodId, chargeId) =>
    api.delete(`/billing-periods/${periodId}/utility-charges/${chargeId}`),
  downloadTemplate: (periodId, serviceType) =>
    download(`/billing-periods/${periodId}/utility-charges/import-template`, {
      serviceType,
    }),
  importCharges: (periodId, { file, serviceType, dryRun = false }) => {
    const fd = new FormData();
    fd.append("file", file);
    fd.append("serviceType", serviceType);
    fd.append("dryRun", String(dryRun));
    return upload(`/billing-periods/${periodId}/utility-charges/import`, fd);
  },
  getSummary: (periodId, opts) =>
    api.get(
      `/billing-periods/${periodId}/utility-charges/summary`,
      undefined,
      opts,
    ),
};
export const meFeedbackApi = {
  create: (data) => api.post("/me/feedbacks", data),
  list: (params, opts) => api.get("/me/feedbacks", params, opts),
  get: (id, opts) => api.get(`/me/feedbacks/${id}`, undefined, opts),
};
export const feedbackApi = {
  list: (params, opts) => api.get("/feedbacks", params, opts),
  get: (id, opts) => api.get(`/feedbacks/${id}`, undefined, opts),
  respond: (id, data) => api.post(`/feedbacks/${id}/responses`, data),
  updateStatus: (id, data) => api.patch(`/feedbacks/${id}/status`, data),
  statistics: (params, opts) => api.get("/feedbacks/statistics", params, opts),
};
// US-31, US-32: yêu cầu sửa chữa.
export const meRepairApi = {
  create: (data) => api.post("/me/repair-requests", data),
  list: (params, opts) => api.get("/me/repair-requests", params, opts),
  get: (id, opts) => api.get(`/me/repair-requests/${id}`, undefined, opts),
  uploadAttachment: (file) => {
    const fd = new FormData();
    fd.append("file", file);
    return upload("/me/repair-requests/attachments", fd);
  },
  attachmentBlob: (id) => fetchBlob(`/me/repair-requests/attachments/${id}`),
};
export const repairApi = {
  list: (params, opts) => api.get("/repair-requests", params, opts),
  get: (id, opts) => api.get(`/repair-requests/${id}`, undefined, opts),
  updateStatus: (id, data) => api.patch(`/repair-requests/${id}/status`, data),
  attachmentBlob: (id) => fetchBlob(`/repair-requests/attachments/${id}`),
};
// US-28, US-30: đăng ký gửi xe.
export const meVehicleApi = {
  mine: (opts) => api.get("/me/vehicles", undefined, opts),
  register: (data) => api.post("/me/vehicles", data),
  cancel: (id) => api.post(`/me/vehicles/${id}/cancel`),
};
export const vehicleApi = {
  list: (params, opts) => api.get("/vehicles", params, opts),
  review: (id, data) => api.patch(`/vehicles/${id}/status`, data),
};
export const dashboardApi = {
  feeOverview: (params, opts) =>
    api.get("/dashboard/fee-overview", params, opts),
  feeStatistics: (params, opts) =>
    api.get("/dashboard/fee-statistics", params, opts),
  topDebtors: (params, opts) => api.get("/dashboard/top-debtors", params, opts),
};
export const feeReportApi = {
  generate: (params, opts) => api.get("/reports/fee-collection", params, opts),
  export: (params) => download("/reports/fee-collection/export", params),
};
export const donationReportApi = {
  statistics: (campaignId, params, opts) =>
    api.get(`/donation-campaigns/${campaignId}/statistics`, params, opts),
  exportStatistics: (campaignId, format) =>
    download(`/donation-campaigns/${campaignId}/statistics/export`, {
      format,
    }),
  exportHandoverDraft: (campaignId, format = "PDF") =>
    download(`/donation-campaigns/${campaignId}/handover-draft/export`, {
      format,
    }),
  createHandover: (campaignId, data) =>
    api.post(`/donation-campaigns/${campaignId}/handovers`, data),
  listHandovers: (campaignId, params, opts) =>
    api.get(`/donation-campaigns/${campaignId}/handovers`, params, opts),
  getHandover: (handoverId, opts) =>
    api.get(`/donation-handovers/${handoverId}`, undefined, opts),
  cancelHandover: (handoverId, reason) =>
    api.patch(`/donation-handovers/${handoverId}/cancel`, { reason }),
  exportHandover: (handoverId, format = "PDF") =>
    download(`/donation-handovers/${handoverId}/export`, { format }),
};
export const authorityReportApi = {
  // Tổng quan cư trú cho trang chủ (Cơ quan chức năng, BQT); granularity: MONTH | QUARTER.
  dashboard: (params, opts) =>
    api.get("/authority/reports/dashboard", params, opts),
  residence: (params, opts) =>
    api.get("/authority/reports/residence", params, opts),
  exportResidence: (params) =>
    download("/authority/reports/residence/export", params),
  movements: (params, opts) =>
    api.get("/authority/reports/movements", params, opts),
  exportMovements: (params) =>
    download("/authority/reports/movements/export", params),
  fireSafety: (params, opts) =>
    api.get("/authority/reports/fire-safety", params, opts),
  exportFireSafety: (params) =>
    download("/authority/reports/fire-safety/export", params),
};
