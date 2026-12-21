const BASE_URL = (import.meta.env?.VITE_API_BASE_URL || "/api/v1").replace(
  /\/$/,
  "",
);
const messages = {
  PENDING_REQUEST_EXISTS: "Đã có đề nghị đang chờ duyệt.",
  REQUEST_NOT_PENDING:
    "Đề nghị này đã được xử lý. Vui lòng xem trạng thái mới nhất.",
  REQUEST_OUTDATED: "Thông tin đã thay đổi kể từ khi cư dân gửi.",
  NO_CHANGES: "Chưa có thay đổi nào so với thông tin hiện tại.",
  RESIDENT_NOT_IN_HOUSEHOLD: "Nhân khẩu không thuộc hộ của bạn.",
  INVALID_CREDENTIALS: "Sai tài khoản hoặc mật khẩu",
  TOKEN_EXPIRED: "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.",
  TOKEN_INVALID: "Phiên đăng nhập không còn hợp lệ. Vui lòng đăng nhập lại.",
  UNAUTHORIZED: "Vui lòng đăng nhập để tiếp tục.",
  FORBIDDEN: "Bạn không có quyền thực hiện thao tác này.",
  NOT_FOUND: "Không tìm thấy dữ liệu được yêu cầu.",
  DUPLICATE: "Dữ liệu bị trùng. Vui lòng kiểm tra các trường được đánh dấu.",
  HAS_TRANSACTIONS: "Hộ đã có giao dịch. Hãy chuyển sang ngừng hoạt động.",
  HAS_HISTORY: "Nhân khẩu đã có lịch sử biến động nên không thể xóa.",
  HAS_ACCOUNT: "Nhân khẩu đang liên kết với tài khoản nên không thể xóa.",
  INVALID_NEW_HEAD: "Chủ hộ được chọn không hợp lệ.",
  HEAD_REQUIRED: "Hãy chọn chủ hộ mới trước khi ghi nhận biến động.",
  RESIDENT_NOT_RESIDING: "Nhân khẩu không còn cư trú.",
  INVALID_TRANSITION: "Biến động không phù hợp với trạng thái cư trú hiện tại.",
  ALREADY_GENERATED: "Kỳ này đã được lập danh sách.",
  NO_ACTIVE_FEE:
    "Chưa có khoản thu bắt buộc nào đang hiệu lực. Hãy tạo khoản thu trước.",
  NOTHING_TO_GENERATE:
    "Không có khoản phải thu nào được tạo. Hãy kiểm tra dữ liệu các hộ.",
  PERIOD_CLOSED: "Kỳ thu đã đóng sổ, không thể ghi nhận thêm.",
  PERIOD_NOT_GENERATED: "Kỳ thu chưa được lập danh sách khoản phải thu.",
  ALREADY_NOTIFIED: "Kỳ thu này đã được phát thông báo trước đó.",
  NO_OVERDUE_HOUSEHOLDS: "Không có hộ nào quá hạn hoặc còn nợ phí cần nhắc.",
  NO_TARGET_HOUSEHOLDS:
    "Không có hộ gia đình hợp lệ nào thuộc đối tượng đã chọn.",
  VERSION_CONFLICT:
    "Dữ liệu khoản thu vừa được người khác cập nhật. Đã tải lại số liệu mới nhất, vui lòng kiểm tra rồi thu lại.",
  RECEIVABLE_ALREADY_PAID: "Khoản này đã được nộp đủ trước đó.",
  INVALID_PAYMENT_AMOUNT: "Số tiền thu lớn hơn dư nợ còn lại của khoản thu.",
  CAMPAIGN_CLOSED:
    "Đợt vận động đã kết thúc, không thể tiếp nhận thêm đóng góp.",
  PERIOD_OVERLAP: "Khoảng ngày chồng lấn với một kỳ thu khác.",
  MISSING_AREA: "Hộ chưa có diện tích.",
  FEE_INACTIVE: "Khoản thu đã ngừng sử dụng.",
  FEE_NOT_BILLABLE: "Khoản tự nguyện không tính công nợ.",
  HOUSEHOLD_INACTIVE: "Hộ không còn hoạt động.",
  SELF_LOCKOUT: "Bạn không thể tự khóa hoặc tự gỡ quyền Ban quản trị.",
  RESIDENT_LINK_REQUIRED:
    "Tài khoản cư dân phải liên kết với nhân khẩu đang cư trú.",
  PERIOD_NOT_OPEN: "Kỳ thu chưa mở, không thể nhập khoản thu hộ.",
  UTILITY_CHARGE_LOCKED:
    "Khoản thu hộ đã phát sinh thanh toán, không thể sửa hoặc xóa.",
  UTILITY_RATE_NOT_CONFIGURED: "Chưa cấu hình dịch vụ thu hộ này.",
  INVALID_STATUS_TRANSITION: "Không thể chuyển sang trạng thái này.",
  FEEDBACK_LIMIT_EXCEEDED:
    "Bạn đã gửi quá số góp ý cho phép trong ngày. Vui lòng thử lại vào ngày mai.",
  REPORT_TOO_LARGE: "Dữ liệu báo cáo quá lớn, vui lòng thu hẹp điều kiện lọc.",
  NO_DONATIONS:
    "Đợt vận động chưa có khoản đóng góp nào, không thể xuất biên bản.",
  CAMPAIGN_NOT_ENDED:
    "Đợt vận động chưa kết thúc, chỉ có thể xuất bản nháp biên bản.",
  HANDOVER_AMOUNT_EXCEEDED:
    "Số tiền giao nhận vượt quá số tiền còn lại của đợt vận động.",
  VALIDATION_ERROR: "Vui lòng kiểm tra thông tin đã nhập.",
  NETWORK_ERROR:
    "Không thể kết nối máy chủ. Vui lòng kiểm tra kết nối và thử lại.",
  TIMEOUT:
    "Máy chủ phản hồi quá lâu. Hãy kiểm tra dữ liệu trước khi gửi lại thao tác.",
  INVALID_RESPONSE: "Phản hồi máy chủ không đúng định dạng. Vui lòng thử lại.",
};
const codes = {
  400: "VALIDATION_ERROR",
  401: "UNAUTHORIZED",
  403: "FORBIDDEN",
  404: "NOT_FOUND",
  409: "DUPLICATE",
  422: "VALIDATION_ERROR",
  429: "FEEDBACK_LIMIT_EXCEEDED",
};
export class ApiError extends Error {
  constructor(payload = {}, status = 0) {
    const code =
      payload?.code ||
      codes[status] ||
      (status === 0 ? "NETWORK_ERROR" : "SERVER_ERROR");
    super(
      code === "INVALID_CREDENTIALS"
        ? messages[code]
        : typeof payload?.message === "string" && payload.message.trim()
          ? payload.message
          : messages[code] || "Đã xảy ra lỗi máy chủ. Vui lòng thử lại.",
    );
    this.name = "ApiError";
    this.code = code;
    this.status = status;
    const rawErrors = payload?.errors || payload?.details?.errors || {};
    this.fields = Object.fromEntries(
      Object.entries(rawErrors).map(([key, value]) => [
        key,
        typeof value === "string"
          ? value
          : Array.isArray(value)
            ? value.filter((v) => typeof v === "string").join(" ")
            : "Thông tin không hợp lệ.",
      ]),
    );
    this.details = payload?.details || {};
  }
}
export async function request(
  method,
  path,
  {
    body,
    params,
    signal,
    skipAuth = false,
    timeoutMs = 15000,
    suppressSessionExpired = false,
  } = {},
) {
  const url = new URL(BASE_URL + path, window.location.origin);
  Object.entries(params || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && String(value) !== "")
      url.searchParams.set(key, String(value));
  });
  const token = sessionStorage.getItem("bluemoon_access_token");
  const headers = { Accept: "application/json" };
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (token && !skipAuth) headers.Authorization = `Bearer ${token}`;
  const controller = new AbortController();
  let timedOut = false;
  const cancel = () => controller.abort();
  signal?.addEventListener("abort", cancel, { once: true });
  if (signal?.aborted) cancel();
  const timer = setTimeout(() => {
    timedOut = true;
    controller.abort();
  }, timeoutMs);
  try {
    const response = await fetch(url.toString(), {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      signal: controller.signal,
    });
    let payload = null;
    if (response.status !== 204) {
      try {
        payload = await response.json();
      } catch (error) {
        if (controller.signal.aborted) throw error;
        if (response.ok)
          throw new ApiError({ code: "INVALID_RESPONSE" }, response.status);
      }
    }
    if (!response.ok || payload?.success === false) {
      const error = new ApiError(payload || {}, response.status);
      // A late response from an older session must not invalidate a new login.
      if (
        response.status === 401 &&
        !skipAuth &&
        !suppressSessionExpired &&
        token === sessionStorage.getItem("bluemoon_access_token")
      ) {
        window.dispatchEvent(
          new CustomEvent("bluemoon:session-expired", {
            detail: messages[error.code] || messages.UNAUTHORIZED,
          }),
        );
      }
      throw error;
    }
    if (response.status === 204) return null;
    if (
      payload?.success !== true ||
      !Object.prototype.hasOwnProperty.call(payload || {}, "data")
    )
      throw new ApiError({ code: "INVALID_RESPONSE" }, response.status);
    return payload.data;
  } catch (error) {
    if (timedOut) throw new ApiError({ code: "TIMEOUT" });
    if (signal?.aborted || error?.name === "AbortError") throw error;
    if (error instanceof ApiError) throw error;
    throw new ApiError();
  } finally {
    clearTimeout(timer);
    signal?.removeEventListener("abort", cancel);
  }
}
export const api = {
  get: (path, params, opts) => request("GET", path, { params, ...opts }),
  post: (path, body, opts) => request("POST", path, { body, ...opts }),
  put: (path, body, opts) => request("PUT", path, { body, ...opts }),
  patch: (path, body, opts) => request("PATCH", path, { body, ...opts }),
  delete: (path, opts) => request("DELETE", path, opts),
};

// ----- US-29/35/36/37: tải file (export) và gửi multipart (import) -----
const TOKEN_KEY = "bluemoon_access_token";
function buildUrl(path, params) {
  const url = new URL(BASE_URL + path, window.location.origin);
  Object.entries(params || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && String(value) !== "")
      url.searchParams.set(key, String(value));
  });
  return url;
}
function notifyExpired(error, status, token) {
  if (status === 401 && token === sessionStorage.getItem(TOKEN_KEY))
    window.dispatchEvent(
      new CustomEvent("bluemoon:session-expired", {
        detail: messages[error.code] || messages.UNAUTHORIZED,
      }),
    );
}
async function rawFetch(url, init, timeoutMs) {
  const controller = new AbortController();
  let timedOut = false;
  const timer = setTimeout(() => {
    timedOut = true;
    controller.abort();
  }, timeoutMs);
  try {
    return await fetch(url.toString(), { ...init, signal: controller.signal });
  } catch (error) {
    throw new ApiError(timedOut ? { code: "TIMEOUT" } : {});
  } finally {
    clearTimeout(timer);
  }
}
const headerOf = (response, name) => response.headers?.get?.(name) || "";
export function parseFilename(disposition = "") {
  const utf8 = /filename\*=UTF-8''([^;]+)/i.exec(disposition);
  if (utf8) {
    try {
      return decodeURIComponent(utf8[1].trim());
    } catch {
      /* dùng tên ASCII bên dưới */
    }
  }
  const ascii = /filename="?([^";]+)"?/i.exec(disposition);
  return ascii ? ascii[1].trim() : "download";
}
/**
 * Tải file nhị phân từ endpoint `/export`. Khi lỗi, server vẫn trả JSON
 * (ApiErrorResponse) nên phải kiểm tra Content-Type trước khi xử lý blob.
 */
export async function download(path, params = {}, { timeoutMs = 60000 } = {}) {
  const token = sessionStorage.getItem(TOKEN_KEY);
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await rawFetch(
    buildUrl(path, params),
    { method: "GET", headers },
    timeoutMs,
  );
  const contentType = headerOf(response, "Content-Type");
  if (!response.ok || contentType.includes("application/json")) {
    const body = await response.json().catch(() => ({}));
    const error = new ApiError(body || {}, response.status);
    notifyExpired(error, response.status, token);
    throw error;
  }
  const filename = parseFilename(headerOf(response, "Content-Disposition"));
  const blob = await response.blob();
  const href = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = href;
  a.download = filename;
  a.style.display = "none";
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(href);
  return {
    filename,
    exportId: headerOf(response, "X-Export-Id") || null,
    documentStatus: headerOf(response, "X-Document-Status") || null,
  };
}
/** Lấy nội dung nhị phân (ảnh) cần kèm token; trả Blob để hiển thị bằng URL.createObjectURL. */
export async function fetchBlob(path, { timeoutMs = 30000 } = {}) {
  const token = sessionStorage.getItem(TOKEN_KEY);
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await rawFetch(
    buildUrl(path),
    { method: "GET", headers },
    timeoutMs,
  );
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    const error = new ApiError(body || {}, response.status);
    notifyExpired(error, response.status, token);
    throw error;
  }
  return response.blob();
}
/** Gửi FormData: không tự đặt Content-Type để trình duyệt thêm boundary. */
export async function upload(path, formData, { timeoutMs = 60000 } = {}) {
  const token = sessionStorage.getItem(TOKEN_KEY);
  const headers = { Accept: "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await rawFetch(
    buildUrl(path),
    { method: "POST", headers, body: formData },
    timeoutMs,
  );
  let payload = null;
  try {
    payload = await response.json();
  } catch {
    if (response.ok)
      throw new ApiError({ code: "INVALID_RESPONSE" }, response.status);
  }
  if (!response.ok || payload?.success === false) {
    const error = new ApiError(payload || {}, response.status);
    notifyExpired(error, response.status, token);
    throw error;
  }
  if (
    payload?.success !== true ||
    !Object.prototype.hasOwnProperty.call(payload, "data")
  )
    throw new ApiError({ code: "INVALID_RESPONSE" }, response.status);
  return payload.data;
}
