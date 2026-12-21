import React, { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { Car, Download, Settings, Upload } from "lucide-react";
import { feeApi, periodApi, utilityApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import { StatGrid } from "../components/Finance";
import {
  Alert,
  Confirm,
  EmptyState,
  Field,
  HelpText,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Pagination,
  Panel,
  SaveButton,
  SelectInput,
  StatusBadge,
  TextInput,
} from "../components/UI";
import { formatDate } from "../utils/format";
import { money } from "../utils/supplement";
import {
  SERVICE_TYPES,
  allowedInputModes,
  inputModeLabel,
  periodStatusLabel,
  serviceTypeLabel,
} from "../utils/reports";
import useResource from "../utils/useResource";

const NUMBER_FIELDS = {
  FIXED_AMOUNT: ["amount"],
  METER_READING: ["previousIndex", "currentIndex"],
  QUANTITY: ["quantity"],
};
const FIELD_NAME = {
  amount: "Số tiền",
  previousIndex: "Chỉ số cũ",
  currentIndex: "Chỉ số mới",
  quantity: "Số lượng",
};
const NONE = {};
const text = (v) => (v === null || v === undefined ? "" : String(v));
const rowDraft = (row) => ({
  amount: text(row.amount),
  providerReference: text(row.providerReference),
  previousIndex: text(row.previousIndex),
  currentIndex: text(row.currentIndex),
  quantity: text(row.quantity),
  note: text(row.note),
});

/** US-29 AC2: kiểm tra số âm / ký tự ngay trên lưới trước khi gửi. */
function validateRow(draft, row, inputMode) {
  const errors = {};
  const num = (field, required, integer = false) => {
    const raw = draft[field].trim();
    if (!raw) {
      if (required) errors[field] = `${FIELD_NAME[field]} không được để trống`;
      return null;
    }
    const value = Number(raw.replace(",", "."));
    if (!/^-?\d+([.,]\d+)?$/.test(raw) || Number.isNaN(value))
      errors[field] = `${FIELD_NAME[field]} phải là số`;
    else if (value < 0) errors[field] = `${FIELD_NAME[field]} không được âm`;
    else if (integer && !Number.isInteger(value))
      errors[field] = `${FIELD_NAME[field]} phải là số nguyên`;
    return errors[field] ? null : value;
  };
  const item = { householdId: row.householdId };
  if (inputMode === "FIXED_AMOUNT") {
    item.amount = num("amount", true);
    item.providerReference = draft.providerReference.trim() || null;
    if (draft.providerReference.trim().length > 100)
      errors.providerReference = "Số thông báo tối đa 100 ký tự";
  } else if (inputMode === "METER_READING") {
    const previous = num("previousIndex", row.suggestedPreviousIndex == null);
    const current = num("currentIndex", true);
    const base = previous ?? row.suggestedPreviousIndex;
    if (previous != null) item.previousIndex = previous;
    item.currentIndex = current;
    if (current != null && base != null && current < Number(base))
      errors.currentIndex = `Chỉ số mới (${current}) không được nhỏ hơn chỉ số cũ (${base})`;
    if (
      previous != null &&
      row.suggestedPreviousIndex != null &&
      previous !== Number(row.suggestedPreviousIndex) &&
      !draft.note.trim()
    )
      errors.note = "Chỉ số cũ khác kỳ trước: vui lòng ghi chú lý do";
  } else {
    item.quantity = num("quantity", true, true);
  }
  item.note = draft.note.trim() || null;
  item.expectedVersion = row.chargeId != null ? row.version : null;
  return { item, errors };
}

function RateConfigModal({ initialType, onClose, onSaved }) {
  const rates = useResource((signal) => utilityApi.listRates({ signal }), []);
  const fees = useResource(
    (signal) =>
      feeApi.list({ feeKind: "MANDATORY", page: 1, size: 100 }, { signal }),
    [],
  );
  const feeList = (
    Array.isArray(fees.data) ? fees.data : fees.data?.content || []
  ).filter((f) => !f.feeKind || f.feeKind === "MANDATORY");
  const [serviceType, setServiceType] = useState(initialType);
  const [form, setForm] = useState(null);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  useEffect(() => {
    if (rates.loading) return;
    const r = (rates.data || []).find((x) => x.serviceType === serviceType);
    setErrors({});
    setForm({
      feeCategoryId: text(r?.feeCategoryId),
      providerName: text(r?.providerName),
      inputMode: r?.inputMode || allowedInputModes(serviceType)[0],
      pricingModel: r?.pricingModel || "FLAT",
      unitPrice: text(r?.unitPrice),
      unitLabel: text(r?.unitLabel),
      vatRate: text(r?.vatRate ?? 0),
      isActive: r?.isActive ?? true,
      tiers: (r?.tiers?.length
        ? r.tiers
        : [{ fromUnit: 0, toUnit: null, unitPrice: "" }]
      ).map((t) => ({
        fromUnit: text(t.fromUnit),
        toUnit: text(t.toUnit),
        unitPrice: text(t.unitPrice),
      })),
    });
  }, [serviceType, rates.loading, rates.data]);
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  const setTier = (i, k, v) =>
    setForm((f) => ({
      ...f,
      tiers: f.tiers.map((t, idx) => (idx === i ? { ...t, [k]: v } : t)),
    }));
  const priced = form && form.inputMode !== "FIXED_AMOUNT";
  const tiered =
    priced &&
    form.inputMode === "METER_READING" &&
    form.pricingModel === "TIERED";
  async function submit(e) {
    e.preventDefault();
    const v = {};
    if (!form.feeCategoryId) v.feeCategoryId = "Vui lòng chọn danh mục phí";
    const vat = Number(form.vatRate || 0);
    if (Number.isNaN(vat) || vat < 0 || vat > 100)
      v.vatRate = "Thuế suất từ 0 đến 100";
    if (priced && !tiered) {
      const p = Number(form.unitPrice);
      if (form.unitPrice === "" || Number.isNaN(p) || p < 0)
        v.unitPrice = "Đơn giá phải là số không âm";
    }
    if (tiered) {
      const bad = form.tiers.some(
        (t, i) =>
          t.unitPrice === "" ||
          Number(t.unitPrice) < 0 ||
          Number.isNaN(Number(t.unitPrice)) ||
          Number.isNaN(Number(t.fromUnit)) ||
          (i < form.tiers.length - 1 && t.toUnit === ""),
      );
      if (bad || Number(form.tiers[0].fromUnit) !== 0)
        v.tiers =
          "Bậc đầu bắt đầu từ 0, các bậc liên tục, chỉ bậc cuối để trống mức đến";
    }
    setErrors(v);
    if (Object.keys(v).length) return;
    setBusy(true);
    setError(null);
    try {
      const saved = await utilityApi.updateRate(serviceType, {
        feeCategoryId: Number(form.feeCategoryId),
        providerName: form.providerName.trim() || null,
        inputMode: form.inputMode,
        pricingModel: priced ? (tiered ? "TIERED" : "FLAT") : null,
        unitPrice: priced && !tiered ? Number(form.unitPrice) : null,
        unitLabel: form.unitLabel.trim() || null,
        vatRate: vat,
        tiers: tiered
          ? form.tiers.map((t) => ({
              fromUnit: Number(t.fromUnit),
              toUnit: t.toUnit === "" ? null : Number(t.toUnit),
              unitPrice: Number(t.unitPrice),
            }))
          : [],
        isActive: form.isActive,
      });
      onSaved(saved, serviceType);
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title="Cấu hình dịch vụ thu hộ"
      onClose={onClose}
      busy={busy}
      maxWidth={720}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="rate-form">
            Lưu cấu hình
          </SaveButton>
        </>
      }
    >
      {rates.error ? (
        <PageError error={rates.error} retry={rates.reload} />
      ) : rates.loading || !form ? (
        <LoadState />
      ) : (
        <form id="rate-form" onSubmit={submit} noValidate>
          <Alert>{error?.message}</Alert>
          <div className="form-grid">
            <Field label="Loại dịch vụ" name="rateServiceType">
              <SelectInput
                name="rateServiceType"
                value={serviceType}
                onChange={(e) => setServiceType(e.target.value)}
              >
                {SERVICE_TYPES.map((t) => (
                  <option key={t} value={t}>
                    {serviceTypeLabel[t]}
                  </option>
                ))}
              </SelectInput>
            </Field>
            <Field
              label="Danh mục phí (bắt buộc)"
              name="feeCategoryId"
              required
              error={errors.feeCategoryId}
            >
              <SelectInput
                name="feeCategoryId"
                value={form.feeCategoryId}
                onChange={(e) => set("feeCategoryId", e.target.value)}
              >
                <option value="">— Chọn danh mục —</option>
                {form.feeCategoryId &&
                  !feeList.some(
                    (f) => String(f.id) === String(form.feeCategoryId),
                  ) && (
                    <option value={form.feeCategoryId}>
                      Danh mục #{form.feeCategoryId}
                    </option>
                  )}
                {feeList.map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.name} ({f.code})
                  </option>
                ))}
              </SelectInput>
            </Field>
            <Field label="Nhà cung cấp" name="providerName">
              <TextInput
                name="providerName"
                maxLength={150}
                value={form.providerName}
                onChange={(e) => set("providerName", e.target.value)}
              />
            </Field>
            <Field label="Cách nhập" name="inputMode" error={errors.inputMode}>
              <SelectInput
                name="inputMode"
                value={form.inputMode}
                onChange={(e) => set("inputMode", e.target.value)}
              >
                {allowedInputModes(serviceType).map((m) => (
                  <option key={m} value={m}>
                    {inputModeLabel[m]}
                  </option>
                ))}
              </SelectInput>
            </Field>
            {priced && form.inputMode === "METER_READING" && (
              <Field label="Cách tính giá" name="pricingModel">
                <SelectInput
                  name="pricingModel"
                  value={form.pricingModel}
                  onChange={(e) => set("pricingModel", e.target.value)}
                >
                  <option value="FLAT">Đơn giá cố định</option>
                  <option value="TIERED">Bậc thang</option>
                </SelectInput>
              </Field>
            )}
            {priced && !tiered && (
              <Field
                label="Đơn giá (đ)"
                name="unitPrice"
                required
                error={errors.unitPrice}
              >
                <TextInput
                  name="unitPrice"
                  inputMode="decimal"
                  value={form.unitPrice}
                  onChange={(e) => set("unitPrice", e.target.value)}
                />
              </Field>
            )}
            {priced && (
              <>
                <Field label="Đơn vị tính" name="unitLabel">
                  <TextInput
                    name="unitLabel"
                    maxLength={20}
                    placeholder="kWh, m3, xe/tháng"
                    value={form.unitLabel}
                    onChange={(e) => set("unitLabel", e.target.value)}
                  />
                </Field>
                <Field label="VAT (%)" name="vatRate" error={errors.vatRate}>
                  <TextInput
                    name="vatRate"
                    inputMode="decimal"
                    value={form.vatRate}
                    onChange={(e) => set("vatRate", e.target.value)}
                  />
                </Field>
              </>
            )}
          </div>
          {tiered && (
            <div className="form-section">
              <div className="field-title">Bậc thang giá</div>
              {form.tiers.map((t, i) => (
                <div className="filter-bar" key={i}>
                  <input
                    aria-label={`Bậc ${i + 1} từ`}
                    placeholder="Từ"
                    value={t.fromUnit}
                    onChange={(e) => setTier(i, "fromUnit", e.target.value)}
                  />
                  <input
                    aria-label={`Bậc ${i + 1} đến`}
                    placeholder="Đến (trống = bậc cuối)"
                    value={t.toUnit}
                    onChange={(e) => setTier(i, "toUnit", e.target.value)}
                  />
                  <input
                    aria-label={`Bậc ${i + 1} đơn giá`}
                    placeholder="Đơn giá"
                    value={t.unitPrice}
                    onChange={(e) => setTier(i, "unitPrice", e.target.value)}
                  />
                  {form.tiers.length > 1 && (
                    <button
                      type="button"
                      className="text-button danger-text"
                      onClick={() =>
                        set(
                          "tiers",
                          form.tiers.filter((_, idx) => idx !== i),
                        )
                      }
                    >
                      Xóa bậc
                    </button>
                  )}
                </div>
              ))}
              <button
                type="button"
                className="btn btn-secondary btn-small"
                onClick={() =>
                  set("tiers", [
                    ...form.tiers,
                    { fromUnit: "", toUnit: "", unitPrice: "" },
                  ])
                }
              >
                Thêm bậc
              </button>
              {errors.tiers && (
                <span className="field-error" role="alert">
                  {errors.tiers}
                </span>
              )}
            </div>
          )}
          <label className="checkline">
            <input
              type="checkbox"
              checked={form.isActive}
              onChange={(e) => set("isActive", e.target.checked)}
            />
            Đang áp dụng
          </label>
          <HelpText>
            Đổi cấu hình không tính lại các khoản đã lưu; khoản lưu mới sẽ áp
            dụng cấu hình mới.
          </HelpText>
        </form>
      )}
    </Modal>
  );
}

function ImportModal({ periodId, serviceType, onClose, onImported }) {
  const [file, setFile] = useState(null);
  const [dryRun, setDryRun] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [result, setResult] = useState(null);
  async function submit(e) {
    e.preventDefault();
    if (!file) {
      setError({ message: "Vui lòng chọn file Excel (.xlsx)" });
      return;
    }
    if (!/\.xlsx$/i.test(file.name)) {
      setError({ message: "Chỉ hỗ trợ file .xlsx" });
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      setError({ message: "File tối đa 5 MB" });
      return;
    }
    setBusy(true);
    setError(null);
    setResult(null);
    try {
      const r = await utilityApi.importCharges(periodId, {
        file,
        serviceType,
        dryRun,
      });
      setResult(r);
      if (!r?.dryRun) onImported();
    } catch (err) {
      setError(err.fields?.file ? { ...err, message: err.fields.file } : err);
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title={`Import ${serviceTypeLabel[serviceType]} từ Excel`}
      onClose={onClose}
      busy={busy}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Đóng
          </button>
          <SaveButton busy={busy} form="import-form">
            {dryRun ? "Kiểm tra file" : "Import"}
          </SaveButton>
        </>
      }
    >
      <form id="import-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <Field label="File Excel (.xlsx, tối đa 5 MB)" name="importFile" wide>
          <input
            id="importFile"
            type="file"
            accept=".xlsx"
            onChange={(e) => {
              setFile(e.target.files?.[0] || null);
              setResult(null);
            }}
          />
        </Field>
        <label className="checkline">
          <input
            type="checkbox"
            checked={dryRun}
            onChange={(e) => {
              setDryRun(e.target.checked);
              setResult(null);
            }}
          />
          Chỉ kiểm tra, chưa lưu (chạy thử)
        </label>
        <HelpText>
          Dòng lỗi bị bỏ qua, dòng hợp lệ được lưu và cộng vào phần thu của hộ.
        </HelpText>
      </form>
      {result && (
        <div className="form-section">
          <Alert tone={result.failedCount ? "info" : "success"}>
            {result.dryRun ? "Kết quả kiểm tra: " : "Import hoàn tất: "}
            {result.successCount} dòng hợp lệ, {result.failedCount} dòng lỗi
            (tổng {result.totalRows} dòng).
          </Alert>
          {result.errors?.length > 0 && (
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Dòng</th>
                    <th>Mã hộ</th>
                    <th>Trường</th>
                    <th>Lỗi</th>
                  </tr>
                </thead>
                <tbody>
                  {result.errors.map((x, i) => (
                    <tr key={i}>
                      <td>{x.rowNumber}</td>
                      <td>{x.householdCode || "—"}</td>
                      <td>{FIELD_NAME[x.field] || x.field || "—"}</td>
                      <td className="danger-text">{x.message}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </Modal>
  );
}

function ChargeGrid({
  periodId,
  serviceType,
  revision,
  onChanged,
  canConfig,
  onConfig,
}) {
  const [entryStatus, setEntryStatus] = useState("ALL");
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(1);
  // Phần đang nhập dở gắn với đúng lần tải dữ liệu: đổi trang/bộ lọc hoặc
  // tải lại thì tự bỏ để không lưu nhầm hộ.
  const [edit, setEdit] = useState({ source: null, drafts: {}, errors: {} });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState("");
  const [removing, setRemoving] = useState(null);
  const {
    data,
    loading,
    error: loadError,
    reload,
  } = useResource(
    (signal) =>
      utilityApi.listCharges(
        periodId,
        { serviceType, entryStatus, keyword: keyword.trim(), page, size: 20 },
        { signal },
      ),
    [periodId, serviceType, entryStatus, keyword, page, revision],
    { delay: 250 },
  );
  const current = edit.source === data;
  const drafts = current ? edit.drafts : NONE;
  const rowErrors = current ? edit.errors : NONE;
  const setDrafts = (update) =>
    setEdit((prev) => {
      const same = prev.source === data;
      return {
        source: data,
        drafts: update(same ? prev.drafts : {}),
        errors: same ? prev.errors : {},
      };
    });
  const setRowErrors = (errors) =>
    setEdit((prev) => ({
      source: data,
      drafts: prev.source === data ? prev.drafts : {},
      errors,
    }));
  if (loadError?.code === "UTILITY_RATE_NOT_CONFIGURED")
    return (
      <EmptyState
        title={`Chưa cấu hình dịch vụ ${serviceTypeLabel[serviceType]}`}
        description="Ban quản trị cần chọn danh mục phí, cách nhập và đơn giá trước khi kế toán nhập khoản thu hộ."
        action={
          canConfig ? (
            <button className="btn btn-primary" onClick={onConfig}>
              Cấu hình ngay
            </button>
          ) : undefined
        }
      />
    );
  const rows = data?.charges?.content || [];
  const inputMode = data?.inputMode || "FIXED_AMOUNT";
  const editable = Boolean(data?.editable);
  const fields = NUMBER_FIELDS[inputMode] || [];
  const dirtyIds = Object.keys(drafts);
  const change = (row, field, value) => {
    setDrafts((d) => ({
      ...d,
      [row.householdId]: {
        ...(d[row.householdId] || rowDraft(row)),
        [field]: value,
      },
    }));
    setNotice("");
  };
  async function save() {
    const targets = rows.filter((r) => drafts[r.householdId]);
    const errs = {};
    const items = [];
    targets.forEach((row) => {
      const { item, errors } = validateRow(
        drafts[row.householdId],
        row,
        inputMode,
      );
      if (Object.keys(errors).length) errs[row.householdId] = errors;
      items.push(item);
    });
    setRowErrors(errs);
    setError(null);
    if (Object.keys(errs).length) {
      setError({ message: "Vui lòng kiểm tra các ô được đánh dấu." });
      return;
    }
    setBusy(true);
    try {
      const result = await utilityApi.saveCharges(periodId, {
        serviceType,
        items,
      });
      setNotice(
        `Đã lưu ${result?.savedCount ?? items.length} khoản thu hộ và cập nhật phần thu của hộ.`,
      );
      reload();
      onChanged();
    } catch (e) {
      // Lỗi từng ô trả theo khóa items[<index>].<field> (AC2).
      const mapped = {};
      Object.entries(e.fields || {}).forEach(([key, message]) => {
        const m = /^items\[(\d+)\]\.(\w+)$/.exec(key);
        const row = m && targets[Number(m[1])];
        if (row)
          mapped[row.householdId] = {
            ...(mapped[row.householdId] || {}),
            [m[2]]: message,
          };
      });
      setRowErrors(mapped);
      setError(e);
      if (
        ["VERSION_CONFLICT", "PERIOD_CLOSED", "PERIOD_NOT_OPEN"].includes(
          e.code,
        )
      ) {
        reload();
        onChanged();
      }
    } finally {
      setBusy(false);
    }
  }
  async function remove() {
    setBusy(true);
    setError(null);
    try {
      await utilityApi.deleteCharge(periodId, removing.chargeId);
      setNotice(`Đã xóa khoản thu hộ của hộ ${removing.householdCode}.`);
      setRemoving(null);
      reload();
      onChanged();
    } catch (e) {
      setError(e);
      setRemoving(null);
    } finally {
      setBusy(false);
    }
  }
  const cell = (row, field, props = {}) => {
    const locked = !editable || row.locked;
    const draft = drafts[row.householdId];
    const err = rowErrors[row.householdId]?.[field];
    const label = `${FIELD_NAME[field] || field} hộ ${row.householdCode}`;
    return (
      <td className={fields.includes(field) ? "num" : undefined}>
        <input
          className={`amount-input ${err ? "invalid" : ""}`}
          aria-label={label}
          aria-invalid={Boolean(err)}
          inputMode={fields.includes(field) ? "decimal" : undefined}
          disabled={locked || busy}
          value={draft ? draft[field] : rowDraft(row)[field]}
          onChange={(e) => change(row, field, e.target.value)}
          {...props}
        />
        {err && (
          <span className="field-error" role="alert">
            {err}
          </span>
        )}
      </td>
    );
  };
  return (
    <>
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <Alert>{error?.message}</Alert>
      {data && !editable && (
        <Alert tone="info">
          Kỳ thu đang ở trạng thái “
          {periodStatusLabel[data.billingPeriodStatus] ||
            data.billingPeriodStatus}
          ” nên không thể nhập hoặc sửa khoản thu hộ.
        </Alert>
      )}
      <div className="filter-bar">
        <input
          aria-label="Tìm hộ"
          placeholder="Mã hộ, căn hộ hoặc tên chủ hộ"
          value={keyword}
          onChange={(e) => {
            setKeyword(e.target.value);
            setPage(1);
          }}
        />
        <select
          aria-label="Lọc tình trạng nhập"
          value={entryStatus}
          onChange={(e) => {
            setEntryStatus(e.target.value);
            setPage(1);
          }}
        >
          <option value="ALL">Tất cả hộ</option>
          <option value="ENTERED">Đã nhập</option>
          <option value="NOT_ENTERED">Chưa nhập</option>
        </select>
        {data && (
          <span className="cell-note">
            Cách nhập: {inputModeLabel[inputMode] || inputMode}
          </span>
        )}
        <button
          className="btn btn-primary push-right"
          disabled={!editable || busy || !dirtyIds.length}
          onClick={save}
        >
          {busy ? "Đang lưu..." : `Lưu ${dirtyIds.length || ""} thay đổi`}
        </button>
      </div>
      {loadError ? (
        <PageError error={loadError} retry={reload} />
      ) : loading && !data ? (
        <LoadState />
      ) : !rows.length ? (
        <EmptyState title="Không có hộ phù hợp" />
      ) : (
        <>
          <div className="table-scroll">
            <table className="pay-table">
              <thead>
                <tr>
                  <th>Hộ / căn hộ</th>
                  <th>Chủ hộ</th>
                  {inputMode === "METER_READING" && (
                    <>
                      <th className="num">Chỉ số cũ</th>
                      <th className="num">Chỉ số mới</th>
                    </>
                  )}
                  {inputMode === "QUANTITY" && (
                    <th className="num">Số lượng xe</th>
                  )}
                  {inputMode === "FIXED_AMOUNT" ? (
                    <>
                      <th className="num">Số tiền (đ)</th>
                      <th>Số thông báo NCC</th>
                    </>
                  ) : (
                    <th className="num">Thành tiền</th>
                  )}
                  <th>Ghi chú</th>
                  <th>Tình trạng</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.householdId}>
                    <td>
                      <strong>{row.householdCode}</strong>
                      <small className="cell-note">
                        Căn {row.apartmentNo}
                        {row.floor != null && ` · Tầng ${row.floor}`}
                      </small>
                    </td>
                    <td>{row.headFullName || "—"}</td>
                    {inputMode === "METER_READING" && (
                      <>
                        {cell(row, "previousIndex", {
                          placeholder:
                            row.suggestedPreviousIndex != null
                              ? String(row.suggestedPreviousIndex)
                              : "",
                        })}
                        {cell(row, "currentIndex")}
                      </>
                    )}
                    {inputMode === "QUANTITY" && cell(row, "quantity")}
                    {inputMode === "FIXED_AMOUNT" ? (
                      <>
                        {cell(row, "amount")}
                        {cell(row, "providerReference", { maxLength: 100 })}
                      </>
                    ) : (
                      <td className="num">
                        <strong>{money(row.amount)}</strong>
                      </td>
                    )}
                    {cell(row, "note", { maxLength: 500 })}
                    <td>
                      {row.locked ? (
                        <StatusBadge tone="slate">Đã thu tiền</StatusBadge>
                      ) : row.entryStatus === "ENTERED" ? (
                        <StatusBadge tone="green">Đã nhập</StatusBadge>
                      ) : (
                        <StatusBadge tone="amber">Chưa nhập</StatusBadge>
                      )}
                      {Number(row.paidAmount) > 0 && (
                        <small className="cell-note">
                          Đã nộp {money(row.paidAmount)}
                        </small>
                      )}
                    </td>
                    <td>
                      {row.chargeId != null && editable && !row.locked && (
                        <button
                          className="table-action text-button danger-text"
                          disabled={busy}
                          onClick={() => setRemoving(row)}
                        >
                          Xóa
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination
            page={page}
            totalPages={data.charges.totalPages}
            totalElements={data.charges.totalElements}
            onChange={setPage}
          />
        </>
      )}
      {removing && (
        <Confirm
          danger
          busy={busy}
          title="Xóa khoản thu hộ?"
          description={`Khoản ${serviceTypeLabel[serviceType]} của hộ ${removing.householdCode} và dòng phải thu tương ứng sẽ bị xóa khỏi kỳ này.`}
          action="Xóa"
          onClose={() => setRemoving(null)}
          onConfirm={remove}
        />
      )}
    </>
  );
}

/** US-29: Kế toán nhập khoản thu hộ điện, nước, internet, gửi xe theo kỳ. */
export default function UtilityChargesPage() {
  const { hasRole } = useAuth();
  const canConfig = hasRole("BQT");
  const [params, setParams] = useSearchParams();
  const periods = useResource(
    (signal) => periodApi.list({ page: 1, size: 100 }, { signal }),
    [],
  );
  const list = periods.data?.content || [];
  const periodId =
    params.get("ky") ||
    String((list.find((p) => p.status === "OPEN") || list[0])?.id || "");
  const serviceType = SERVICE_TYPES.includes(params.get("dv"))
    ? params.get("dv")
    : "ELECTRICITY";
  const period = list.find((p) => String(p.id) === periodId) || null;
  const [revision, setRevision] = useState(0);
  const [modal, setModal] = useState(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState(null);
  const [downloading, setDownloading] = useState(false);
  const summary = useResource(
    (signal) => utilityApi.getSummary(periodId, { signal }),
    [periodId, revision],
    { enabled: Boolean(periodId) },
  );
  const pick = (key, value) => {
    const next = { ky: periodId, dv: serviceType, [key]: value };
    setParams(next);
    setNotice("");
    setError(null);
  };
  const bump = () => setRevision((x) => x + 1);
  async function template() {
    setDownloading(true);
    setError(null);
    try {
      const r = await utilityApi.downloadTemplate(periodId, serviceType);
      setNotice(`Đã tải file mẫu ${r.filename}.`);
    } catch (e) {
      setError(e);
    } finally {
      setDownloading(false);
    }
  }
  async function generateParking() {
    setDownloading(true);
    setError(null);
    try {
      const r = await utilityApi.generateParking(periodId);
      setNotice(
        `Đã lập phí gửi xe từ đăng ký: thêm ${r.createdCount}, cập nhật ${r.updatedCount}, giữ nguyên ${r.unchangedCount}` +
          (r.skippedPaidCount
            ? `, bỏ qua ${r.skippedPaidCount} khoản đã có tiền nộp`
            : "") +
          ".",
      );
      bump();
    } catch (e) {
      setError(e);
    } finally {
      setDownloading(false);
    }
  }
  const s = summary.data;
  const current = s?.services?.find((x) => x.serviceType === serviceType);
  const status = s?.billingPeriodStatus || period?.status;
  const open = status === "OPEN";
  return (
    <>
      <PageHeader
        title="Thu hộ điện, nước, internet"
        description="Nhập khoản thu hộ theo thông báo của đơn vị cung cấp. Khoản đã lưu được cộng ngay vào phần phải thu của đúng hộ trong kỳ."
        actions={
          canConfig && (
            <button
              className="btn btn-secondary"
              onClick={() => setModal("config")}
            >
              <Settings size={16} /> Cấu hình thu hộ
            </button>
          )
        }
      />
      <section className="panel">
        <div className="filter-bar period-picker">
          <label className="field-title" htmlFor="utility-period">
            Kỳ thu
          </label>
          <select
            id="utility-period"
            value={periodId}
            disabled={periods.loading || !list.length}
            onChange={(e) => pick("ky", e.target.value)}
          >
            {periods.loading && <option value="">Đang tải kỳ thu...</option>}
            {!periods.loading && !list.length && (
              <option value="">Chưa có kỳ thu</option>
            )}
            {list.map((p) => (
              <option key={p.id} value={p.id}>
                {p.name} ({p.code})
              </option>
            ))}
          </select>
          <label className="field-title" htmlFor="utility-service">
            Dịch vụ
          </label>
          <select
            id="utility-service"
            value={serviceType}
            onChange={(e) => pick("dv", e.target.value)}
          >
            {SERVICE_TYPES.map((t) => (
              <option key={t} value={t}>
                {serviceTypeLabel[t]}
              </option>
            ))}
          </select>
          {status && (
            <StatusBadge tone={open ? "green" : "slate"}>
              {periodStatusLabel[status] || status}
            </StatusBadge>
          )}
          {period && (
            <span className="cell-note">
              {formatDate(period.startDate)} – {formatDate(period.endDate)}
            </span>
          )}
        </div>
        {periods.error && (
          <PageError error={periods.error} retry={periods.reload} />
        )}
      </section>
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <Alert>{error?.message}</Alert>
      {!periodId ? (
        !periods.loading &&
        !periods.error && (
          <EmptyState
            title="Chưa có kỳ thu"
            description="Hãy tạo và mở một kỳ thu trước khi nhập khoản thu hộ."
          />
        )
      ) : (
        <>
          {s && (
            <StatGrid
              columns={4}
              items={[
                {
                  label: `Đã nhập · ${serviceTypeLabel[serviceType]}`,
                  value: `${current?.enteredCount ?? 0} / ${s.totalActiveHouseholds ?? 0} hộ`,
                  note: `${current?.notEnteredCount ?? s.totalActiveHouseholds ?? 0} hộ chưa nhập`,
                },
                {
                  label: "Tổng thu hộ",
                  value: money(current?.totalAmount ?? 0),
                  note: current?.providerName || undefined,
                },
                {
                  label: "Đã thu",
                  value: money(current?.totalPaid ?? 0),
                  tone: "green",
                },
                {
                  label: "Còn phải thu",
                  value: money(current?.totalOutstanding ?? 0),
                  tone: "red",
                },
              ]}
            />
          )}
          <Panel
            title={`Bảng nhập ${serviceTypeLabel[serviceType]}`}
            extra={
              <div className="action-row">
                {serviceType.startsWith("PARKING_") && (
                  <button
                    className="btn btn-secondary btn-small"
                    disabled={!open || downloading}
                    title={
                      open
                        ? "Tính theo số xe đang gửi của từng hộ, cho mọi loại xe đã có đơn giá"
                        : "Kỳ thu không ở trạng thái mở"
                    }
                    onClick={generateParking}
                  >
                    <Car size={15} /> Lấy từ đăng ký gửi xe
                  </button>
                )}
                <button
                  className="btn btn-secondary btn-small"
                  disabled={downloading}
                  onClick={template}
                >
                  <Download size={15} /> Tải file mẫu
                </button>
                <button
                  className="btn btn-secondary btn-small"
                  disabled={!open}
                  title={open ? undefined : "Kỳ thu không ở trạng thái mở"}
                  onClick={() => setModal("import")}
                >
                  <Upload size={15} /> Import Excel
                </button>
              </div>
            }
          >
            <ChargeGrid
              key={`${periodId}-${serviceType}`}
              periodId={periodId}
              serviceType={serviceType}
              revision={revision}
              onChanged={bump}
              canConfig={canConfig}
              onConfig={() => setModal("config")}
            />
          </Panel>
        </>
      )}
      {modal === "config" && (
        <RateConfigModal
          initialType={serviceType}
          onClose={() => setModal(null)}
          onSaved={(_, type) => {
            setModal(null);
            setNotice(`Đã lưu cấu hình ${serviceTypeLabel[type]}.`);
            bump();
          }}
        />
      )}
      {modal === "import" && (
        <ImportModal
          periodId={periodId}
          serviceType={serviceType}
          onClose={() => setModal(null)}
          onImported={bump}
        />
      )}
    </>
  );
}
