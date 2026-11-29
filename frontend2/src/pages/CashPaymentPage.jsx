import React, { useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { HandCoins, RefreshCcw } from "lucide-react";
import { debtApi, householdApi, paymentApi } from "../api/services";
import HouseholdPicker from "../components/HouseholdPicker";
import { PaymentStatus } from "../components/Finance";
import {
  Alert,
  EmptyState,
  Field,
  HelpText,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Panel,
  StatusBadge,
  TextInput,
} from "../components/UI";
import { formatDate, householdLabel } from "../utils/format";
import { money, vietnamToday } from "../utils/supplement";
import {
  cashPaymentBody,
  outstandingOf,
  parseMoney,
  validateCashPayment,
} from "../utils/finance";

// Các lỗi nghiệp vụ mà số liệu trên màn hình đã cũ → tải lại công nợ trước khi thu tiếp.
const STALE = [
  "VERSION_CONFLICT",
  "RECEIVABLE_ALREADY_PAID",
  "INVALID_PAYMENT_AMOUNT",
  "PERIOD_CLOSED",
];
const UNCERTAIN = [
  "TIMEOUT",
  "NETWORK_ERROR",
  "SERVER_ERROR",
  "INVALID_RESPONSE",
];

/** US-15: Kế toán ghi nhận thu tiền mặt tại quầy và cập nhật công nợ. */
export default function CashPaymentPage() {
  const navigate = useNavigate();
  const [params, setParams] = useSearchParams();
  const householdId = params.get("householdId") || "";
  const [house, setHouse] = useState(null);
  const [houseError, setHouseError] = useState(null);
  const [debt, setDebt] = useState(null);
  const [loading, setLoading] = useState(false);
  const [loadError, setLoadError] = useState(null);
  const [revision, setRevision] = useState(0);
  const [form, setForm] = useState({
    paymentDate: vietnamToday(),
    note: "",
    selection: {},
  });
  const [errors, setErrors] = useState({});
  const [submitError, setSubmitError] = useState(null);
  const [notice, setNotice] = useState("");
  const [confirming, setConfirming] = useState(false);
  const [busy, setBusy] = useState(false);

  // Thông tin hộ (khi mở từ trang chi tiết hộ / công nợ bằng ?householdId=).
  useEffect(() => {
    if (!householdId) {
      setHouse(null);
      return undefined;
    }
    if (String(house?.id) === householdId) return undefined;
    const ctrl = new AbortController();
    setHouseError(null);
    householdApi
      .get(householdId)
      .then((h) => {
        if (!ctrl.signal.aborted) setHouse(h);
      })
      .catch((e) => {
        if (!ctrl.signal.aborted) setHouseError(e);
      });
    return () => ctrl.abort();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [householdId]);

  // Danh sách khoản phải thu của hộ, kèm version để chống ghi nhận đồng thời (AC5).
  useEffect(() => {
    if (!householdId) {
      setDebt(null);
      return undefined;
    }
    const ctrl = new AbortController();
    setLoading(true);
    setLoadError(null);
    debtApi
      .householdDetails(householdId, undefined, { signal: ctrl.signal })
      .then((v) => {
        if (ctrl.signal.aborted) return;
        setDebt(v);
        // Bỏ các khoản không còn nợ khỏi lựa chọn sau khi tải lại.
        setForm((f) => ({
          ...f,
          selection: Object.fromEntries(
            Object.entries(f.selection).filter(([id]) =>
              v.items?.some(
                (i) => String(i.receivableId) === id && outstandingOf(i) > 0,
              ),
            ),
          ),
        }));
      })
      .catch((e) => {
        if (!ctrl.signal.aborted) setLoadError(e);
      })
      .finally(() => {
        if (!ctrl.signal.aborted) setLoading(false);
      });
    return () => ctrl.abort();
  }, [householdId, revision]);

  const payable = useMemo(
    () => (debt?.items || []).filter((i) => outstandingOf(i) > 0),
    [debt],
  );
  const selectedIds = Object.keys(form.selection);
  const total = selectedIds.reduce((sum, id) => {
    const v = parseMoney(form.selection[id]);
    return sum + (Number.isFinite(v) ? v : 0);
  }, 0);
  const inactive = house && house.status !== "ACTIVE";
  const allSelected =
    payable.length > 0 &&
    payable.every((i) => form.selection[i.receivableId] !== undefined);

  function chooseHousehold(id, h) {
    setForm({ paymentDate: form.paymentDate, note: "", selection: {} });
    setErrors({});
    setSubmitError(null);
    setNotice("");
    setDebt(null);
    setHouse(h || null);
    setParams(id ? { householdId: id } : {});
  }
  function toggle(item) {
    const key = String(item.receivableId);
    const selection = { ...form.selection };
    if (selection[key] !== undefined) delete selection[key];
    else selection[key] = String(outstandingOf(item));
    setForm({ ...form, selection });
    setErrors({ ...errors, items: undefined, [`amount-${key}`]: undefined });
  }
  function toggleAll() {
    setForm({
      ...form,
      selection: allSelected
        ? {}
        : Object.fromEntries(
            payable.map((i) => [
              String(i.receivableId),
              form.selection[i.receivableId] ?? String(outstandingOf(i)),
            ]),
          ),
    });
    setErrors({});
  }
  function review(e) {
    e.preventDefault();
    setNotice("");
    setSubmitError(null);
    const invalid = validateCashPayment(
      { ...form, householdId },
      debt?.items || [],
    );
    setErrors(invalid);
    if (!Object.keys(invalid).length) setConfirming(true);
  }
  async function submit() {
    if (busy) return;
    setBusy(true);
    setSubmitError(null);
    try {
      const result = await paymentApi.payCash(
        cashPaymentBody({ ...form, householdId }, debt?.items || []),
      );
      navigate(`/phieu-thu/${result.receiptId}`, {
        state: { created: result },
      });
    } catch (e) {
      setConfirming(false);
      setSubmitError(e);
      if (e.fields && Object.keys(e.fields).length) setErrors(e.fields);
      if (STALE.includes(e.code)) setRevision((x) => x + 1);
      if (e.code === "HOUSEHOLD_INACTIVE")
        setHouse((h) => (h ? { ...h, status: "INACTIVE" } : h));
      if (UNCERTAIN.includes(e.code) || e.status >= 500) {
        // Không rõ phiếu đã được lập hay chưa: xóa lựa chọn để tránh thu trùng.
        setForm((f) => ({ ...f, selection: {} }));
        setRevision((x) => x + 1);
        setNotice(
          "Chưa xác định được kết quả lần thu vừa rồi. Công nợ đã được tải lại — hãy kiểm tra danh sách phiếu thu trước khi thu lại.",
        );
      }
    } finally {
      setBusy(false);
    }
  }
  const failedId = submitError?.details?.receivableId;
  return (
    <>
      <PageHeader
        eyebrow="KẾ TOÁN"
        title="Thu tiền mặt tại quầy"
        description="Chọn hộ, đánh dấu các khoản cư dân nộp và nhập số tiền. Hệ thống tự cập nhật trạng thái đã nộp đủ hoặc nộp một phần."
        actions={
          <Link className="btn btn-secondary" to="/phieu-thu">
            Danh sách phiếu thu
          </Link>
        }
      />
      {!householdId ? (
        <Panel title="1. Chọn hộ nộp tiền">
          <div className="form-grid">
            <HouseholdPicker
              name="payHouseholdId"
              label="Hộ nộp tiền"
              value=""
              onChange={chooseHousehold}
            />
          </div>
          <HelpText>
            Chỉ hiển thị hộ đang hoạt động. Có thể mở nhanh trang này từ nút
            “Thu tiền mặt” ở trang chi tiết hộ hoặc trang Theo dõi công nợ.
          </HelpText>
        </Panel>
      ) : (
        <>
          <section className="panel selected-house">
            <div>
              <span className="eyebrow">HỘ NỘP TIỀN</span>
              {houseError ? (
                <Alert>{houseError.message}</Alert>
              ) : (
                <>
                  <h2>
                    {house
                      ? `${house.householdCode} · Căn ${house.apartmentNo}`
                      : debt
                        ? `${debt.householdCode} · Căn ${debt.apartmentNo}`
                        : "Đang tải..."}
                  </h2>
                  <p>
                    Chủ hộ:{" "}
                    <strong>
                      {house?.head?.fullName || debt?.headFullName || "—"}
                    </strong>
                    {house && (
                      <StatusBadge
                        tone={house.status === "ACTIVE" ? "green" : "slate"}
                      >
                        {householdLabel[house.status] || house.status}
                      </StatusBadge>
                    )}
                  </p>
                </>
              )}
            </div>
            <div className="action-row">
              <Link
                className="btn btn-ghost"
                to={`/ho-gia-dinh/${householdId}`}
              >
                Xem hộ
              </Link>
              <button
                className="btn btn-secondary"
                disabled={busy}
                onClick={() => chooseHousehold("")}
              >
                Đổi hộ
              </button>
            </div>
          </section>
          {inactive && (
            <Alert>
              Hộ đã ngừng hoạt động nên không thể ghi nhận thu tiền.
            </Alert>
          )}
          <Alert tone="info">{notice}</Alert>
          <Alert>
            {submitError && !UNCERTAIN.includes(submitError.code)
              ? submitError.message
              : ""}
            {submitError?.code === "INVALID_PAYMENT_AMOUNT" &&
              submitError.details?.outstandingAmount != null &&
              ` Còn nợ: ${money(submitError.details.outstandingAmount)}.`}
            {STALE.includes(submitError?.code) &&
              " Số liệu bên dưới đã được tải lại."}
          </Alert>
          <form noValidate onSubmit={review}>
            <Panel
              title="2. Chọn khoản cần thu"
              extra={
                <button
                  type="button"
                  className="btn btn-ghost btn-small"
                  disabled={loading || busy}
                  onClick={() => setRevision((x) => x + 1)}
                >
                  <RefreshCcw size={15} /> Tải lại công nợ
                </button>
              }
            >
              {loadError ? (
                <PageError
                  error={loadError}
                  retry={() => setRevision((x) => x + 1)}
                />
              ) : loading && !debt ? (
                <LoadState />
              ) : !payable.length ? (
                <EmptyState
                  title="Hộ không còn khoản nợ"
                  description="Tất cả khoản bắt buộc của hộ đã được nộp đủ. Khoản tự nguyện không phát sinh công nợ."
                />
              ) : (
                <>
                  <div className="table-scroll">
                    <table className="pay-table">
                      <thead>
                        <tr>
                          <th>
                            <input
                              type="checkbox"
                              aria-label="Chọn tất cả khoản còn nợ"
                              checked={allSelected}
                              disabled={busy || inactive}
                              onChange={toggleAll}
                            />
                          </th>
                          <th>Khoản thu / kỳ</th>
                          <th className="num">Phải thu</th>
                          <th className="num">Đã nộp</th>
                          <th className="num">Còn nợ</th>
                          <th>Hạn nộp</th>
                          <th>Trạng thái</th>
                          <th className="num">Số tiền thu</th>
                        </tr>
                      </thead>
                      <tbody>
                        {payable.map((i) => {
                          const key = String(i.receivableId);
                          const checked = form.selection[key] !== undefined;
                          const fieldError = errors[`amount-${key}`];
                          return (
                            <tr
                              key={key}
                              className={`${checked ? "row-selected" : ""} ${String(failedId) === key ? "row-error" : ""}`}
                            >
                              <td>
                                <input
                                  type="checkbox"
                                  aria-label={`Thu ${i.feeCategoryName || i.feeName} ${i.billingPeriodName}`}
                                  checked={checked}
                                  disabled={busy || inactive}
                                  onChange={() => toggle(i)}
                                />
                              </td>
                              <td>
                                <strong>
                                  {i.feeCategoryName || i.feeName}
                                </strong>
                                <small className="cell-note">
                                  {i.billingPeriodName}
                                </small>
                              </td>
                              <td className="num">{money(i.amountDue)}</td>
                              <td className="num">{money(i.paidAmount)}</td>
                              <td className="num">
                                <strong>{money(outstandingOf(i))}</strong>
                              </td>
                              <td>{formatDate(i.dueDate)}</td>
                              <td>
                                <PaymentStatus
                                  status={i.status}
                                  overdue={i.isOverdue}
                                />
                              </td>
                              <td className="num">
                                <input
                                  className={`amount-input ${fieldError ? "invalid" : ""}`}
                                  inputMode="numeric"
                                  aria-label={`Số tiền thu ${i.feeCategoryName || i.feeName}`}
                                  aria-invalid={Boolean(fieldError)}
                                  disabled={!checked || busy}
                                  value={checked ? form.selection[key] : ""}
                                  placeholder="—"
                                  onChange={(e) => {
                                    setForm({
                                      ...form,
                                      selection: {
                                        ...form.selection,
                                        [key]: e.target.value,
                                      },
                                    });
                                    setErrors({
                                      ...errors,
                                      [`amount-${key}`]: undefined,
                                    });
                                  }}
                                />
                                {fieldError && (
                                  <span className="field-error" role="alert">
                                    {fieldError}
                                  </span>
                                )}
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>
                  {errors.items && (
                    <span className="field-error" role="alert">
                      {errors.items}
                    </span>
                  )}
                  <HelpText>
                    Mặc định thu đủ số còn nợ. Sửa số tiền nếu cư dân chỉ nộp
                    một phần — khoản sẽ chuyển sang “Nộp một phần”.
                  </HelpText>
                </>
              )}
            </Panel>
            <Panel title="3. Thông tin phiếu thu">
              <div className="form-grid">
                <Field
                  name="paymentDate"
                  label="Ngày nộp"
                  required
                  error={errors.paymentDate}
                >
                  <TextInput
                    name="paymentDate"
                    type="date"
                    max={vietnamToday()}
                    value={form.paymentDate}
                    disabled={busy}
                    onChange={(e) => {
                      setForm({ ...form, paymentDate: e.target.value });
                      setErrors({ ...errors, paymentDate: undefined });
                    }}
                  />
                </Field>
                <Field name="paymentMethod" label="Hình thức">
                  <TextInput name="paymentMethod" value="Tiền mặt" disabled />
                </Field>
                <Field
                  name="paymentNote"
                  label="Ghi chú"
                  error={errors.note}
                  wide
                >
                  <TextInput
                    name="paymentNote"
                    value={form.note}
                    maxLength={500}
                    disabled={busy}
                    placeholder="Ví dụ: Cư dân nộp tiền mặt tại quầy"
                    onChange={(e) => setForm({ ...form, note: e.target.value })}
                  />
                </Field>
              </div>
              <div className="pay-footer">
                <div>
                  <span>{selectedIds.length} khoản được chọn · Tổng thu</span>
                  <strong className="pay-total">{money(total)}</strong>
                </div>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={busy || inactive || !selectedIds.length || loading}
                >
                  <HandCoins size={16} /> Ghi nhận thu tiền
                </button>
              </div>
            </Panel>
          </form>
        </>
      )}
      {confirming && (
        <Modal
          title="Xác nhận thu tiền mặt"
          busy={busy}
          onClose={() => setConfirming(false)}
          maxWidth={600}
          footer={
            <>
              <button
                className="btn btn-ghost"
                disabled={busy}
                onClick={() => setConfirming(false)}
              >
                Kiểm tra lại
              </button>
              <button
                className="btn btn-primary"
                disabled={busy}
                onClick={submit}
              >
                {busy ? "Đang ghi nhận..." : `Xác nhận thu ${money(total)}`}
              </button>
            </>
          }
        >
          <p className="confirm-text">
            Hộ{" "}
            <strong>
              {house?.householdCode || debt?.householdCode} · Căn{" "}
              {house?.apartmentNo || debt?.apartmentNo}
            </strong>{" "}
            nộp tiền mặt ngày <strong>{formatDate(form.paymentDate)}</strong>.
          </p>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Khoản thu</th>
                  <th className="num">Số tiền thu</th>
                  <th className="num">Còn nợ sau thu</th>
                </tr>
              </thead>
              <tbody>
                {selectedIds.map((id) => {
                  const item = payable.find(
                    (i) => String(i.receivableId) === id,
                  );
                  const amount = parseMoney(form.selection[id]);
                  return (
                    <tr key={id}>
                      <td>
                        {item?.feeCategoryName || item?.feeName}
                        <small className="cell-note">
                          {item?.billingPeriodName}
                        </small>
                      </td>
                      <td className="num">{money(amount)}</td>
                      <td className="num">
                        {money(outstandingOf(item) - amount)}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
          <p className="pay-confirm-total">
            Tổng cộng: <strong>{money(total)}</strong>
          </p>
        </Modal>
      )}
    </>
  );
}
