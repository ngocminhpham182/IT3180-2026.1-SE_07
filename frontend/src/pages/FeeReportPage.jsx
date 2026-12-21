import React, { useState } from "react";
import { FileBarChart } from "lucide-react";
import { feeApi, feeReportApi } from "../api/services";
import ExportButtons from "../components/ExportButtons";
import { PaymentStatus, StatGrid } from "../components/Finance";
import {
  Alert,
  EmptyState,
  Field,
  LoadState,
  PageHeader,
  Pagination,
  Panel,
  SelectInput,
  StatusBadge,
  TextInput,
} from "../components/UI";
import { formatDate, formatDateTime } from "../utils/format";
import { money, vietnamToday } from "../utils/supplement";
import {
  debtFilterOptions,
  feeKindLabel,
  formatPercent,
  paymentMethodLabel,
} from "../utils/finance";
import {
  agingBucketLabel,
  feeReportParams,
  quickRange,
  reportTypeLabel,
  validateFeeReport,
} from "../utils/reports";
import useResource from "../utils/useResource";

const pct = (v) => (v == null ? "—" : formatPercent(v));
const COLUMNS = {
  FEE_SUMMARY: [
    ["Loại phí", (r) => r.feeCategoryName],
    ["Tính chất", (r) => feeKindLabel[r.feeKind] || r.feeKind || "—"],
    ["Số hộ", (r) => r.householdCount ?? "—", true],
    ["Phải thu", (r) => money(r.totalDue), true],
    ["Đã thu", (r) => money(r.totalPaid), true],
    ["Còn nợ", (r) => money(r.outstanding), true],
    ["Tỷ lệ", (r) => pct(r.completionRate), true],
  ],
  HOUSEHOLD_DETAIL: [
    ["Mã hộ", (r) => r.householdCode],
    ["Căn hộ", (r) => r.apartmentNo],
    ["Tầng", (r) => r.floor ?? "—"],
    ["Chủ hộ", (r) => r.headFullName || "—"],
    ["Phải thu", (r) => money(r.totalDue), true],
    ["Đã thu", (r) => money(r.totalPaid), true],
    ["Còn nợ", (r) => money(r.outstanding), true],
    [
      "Trạng thái",
      (r) => <PaymentStatus status={r.status} overdue={r.isOverdue} />,
    ],
    ["Nộp gần nhất", (r) => formatDate(r.lastPaymentDate)],
  ],
  RECEIPT_LIST: [
    ["Mã phiếu", (r) => r.receiptCode],
    ["Ngày nộp", (r) => formatDate(r.paymentDate)],
    ["Hộ / căn hộ", (r) => `${r.householdCode} · ${r.apartmentNo}`],
    ["Người nộp", (r) => r.payerHeadName || "—"],
    ["Số tiền", (r) => money(r.totalAmount), true],
    [
      "Hình thức",
      (r) => paymentMethodLabel[r.paymentMethod] || r.paymentMethod,
    ],
    ["Người thu", (r) => r.collectorName || "—"],
    ["Ghi chú", (r) => r.note || "—"],
  ],
  DEBT_LIST: [
    ["Mã hộ", (r) => r.householdCode],
    ["Căn hộ", (r) => r.apartmentNo],
    ["Chủ hộ", (r) => r.headFullName || "—"],
    ["Điện thoại", (r) => r.phone || "—"],
    ["Tổng nợ", (r) => money(r.totalOutstanding), true],
    ["Số kỳ quá hạn", (r) => r.overduePeriodsCount ?? 0, true],
    ["Hạn cũ nhất", (r) => formatDate(r.oldestDueDate)],
    ["Quá hạn (ngày)", (r) => r.maxOverdueDays ?? 0, true],
  ],
};
const rowKey = (r, i) =>
  r.feeCategoryId ?? r.receiptId ?? r.householdId ?? r.receiptCode ?? i;

function Summary({ type, s }) {
  if (!s) return null;
  if (type === "RECEIPT_LIST")
    return (
      <StatGrid
        items={[
          { label: "Số phiếu thu", value: s.receiptCount ?? 0 },
          {
            label: "Tổng thực thu",
            value: money(s.totalCollected ?? 0),
            tone: "green",
          },
          {
            label: "Theo hình thức",
            value:
              (s.byPaymentMethod || [])
                .map(
                  (m) =>
                    `${paymentMethodLabel[m.paymentMethod] || m.paymentMethod}: ${money(m.amount)}`,
                )
                .join(" · ") || "—",
          },
        ]}
      />
    );
  if (type === "DEBT_LIST")
    return (
      <>
        <StatGrid
          items={[
            { label: "Ngày chốt số liệu", value: formatDate(s.asOfDate) },
            { label: "Số hộ còn nợ", value: s.debtorHouseholdsCount ?? 0 },
            {
              label: "Tổng nợ đọng",
              value: money(s.totalOutstanding ?? 0),
              tone: "red",
            },
          ]}
        />
        {s.buckets?.length > 0 && (
          <p className="info-inline">
            {s.buckets
              .map(
                (b) =>
                  `${agingBucketLabel[b.bucket] || b.bucket}: ${money(b.amount)}`,
              )
              .join(" · ")}
          </p>
        )}
      </>
    );
  return (
    <StatGrid
      columns={4}
      items={[
        {
          label: "Tổng phải thu",
          value: money(s.totalAmountDue ?? 0),
          note: `${s.totalHouseholds ?? 0} hộ · ${s.billingPeriods?.length ?? 0} kỳ thu`,
        },
        {
          label: "Tổng đã thu",
          value: money(s.totalAmountPaid ?? 0),
          tone: "green",
        },
        {
          label: "Tổng còn nợ",
          value: money(s.totalOutstandingAmount ?? 0),
          tone: "red",
        },
        {
          label: "Tỷ lệ hoàn thành",
          value: formatPercent(s.completionRate),
          tone: "amber",
        },
      ]}
    />
  );
}

/** US-35: Kế toán / BQT lập báo cáo thu phí và xuất Excel/PDF. */
export default function FeeReportPage() {
  const today = vietnamToday();
  const [form, setForm] = useState({
    reportType: "FEE_SUMMARY",
    ...quickRange("THIS_MONTH", today),
    asOfDate: today,
    feeCategoryId: "",
    paymentStatus: "ALL",
    paymentMethod: "",
    floor: "",
  });
  const [errors, setErrors] = useState({});
  // Bộ tham số của báo cáo đang hiển thị: file xuất dùng đúng bộ này (AC2).
  const [applied, setApplied] = useState(null);
  const [page, setPage] = useState(1);
  const fees = useResource(
    (signal) => feeApi.list({ page: 1, size: 100 }, { signal }),
    [],
  );
  const feeList = Array.isArray(fees.data)
    ? fees.data
    : fees.data?.content || [];
  const { data, loading, error } = useResource(
    (signal) =>
      feeReportApi.generate({ ...applied, page, size: 20 }, { signal }),
    [applied, page],
    { enabled: Boolean(applied) },
  );
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  const type = form.reportType;
  const ranged = type !== "DEBT_LIST";
  function submit(e) {
    e.preventDefault();
    const v = validateFeeReport(form, today);
    setErrors(v);
    if (Object.keys(v).length) {
      setApplied(null);
      return;
    }
    setPage(1);
    setApplied(feeReportParams(form));
  }
  const shownType = data?.reportType || applied?.reportType;
  const columns = COLUMNS[shownType] || [];
  const rows = data?.rows?.content || [];
  const rec = data?.reconciliation;
  const ready = Boolean(applied && data && !loading && !error);
  const serverFields = error?.fields || {};
  return (
    <>
      <PageHeader
        title="Báo cáo thu phí"
        description="Lập bảng kê, báo cáo tình hình thu phí theo tháng, năm và xuất file Excel hoặc PDF."
      />
      <Panel title="Điều kiện báo cáo">
        <form onSubmit={submit} noValidate>
          <div className="form-grid">
            <Field label="Loại báo cáo" name="reportType">
              <SelectInput
                name="reportType"
                value={type}
                onChange={(e) => set("reportType", e.target.value)}
              >
                {Object.entries(reportTypeLabel).map(([v, l]) => (
                  <option key={v} value={v}>
                    {l}
                  </option>
                ))}
              </SelectInput>
            </Field>
            {ranged ? (
              <>
                <Field
                  label="Từ ngày"
                  name="fromDate"
                  required
                  error={errors.fromDate || serverFields.fromDate}
                >
                  <TextInput
                    name="fromDate"
                    type="date"
                    value={form.fromDate}
                    onChange={(e) => set("fromDate", e.target.value)}
                  />
                </Field>
                <Field
                  label="Đến ngày"
                  name="toDate"
                  required
                  error={errors.toDate || serverFields.toDate}
                >
                  <TextInput
                    name="toDate"
                    type="date"
                    value={form.toDate}
                    onChange={(e) => set("toDate", e.target.value)}
                  />
                </Field>
              </>
            ) : (
              <Field
                label="Ngày chốt số liệu"
                name="asOfDate"
                error={errors.asOfDate || serverFields.asOfDate}
              >
                <TextInput
                  name="asOfDate"
                  type="date"
                  max={today}
                  value={form.asOfDate}
                  onChange={(e) => set("asOfDate", e.target.value)}
                />
              </Field>
            )}
            {type !== "RECEIPT_LIST" && (
              <Field label="Loại phí" name="feeCategoryId">
                <SelectInput
                  name="feeCategoryId"
                  value={form.feeCategoryId}
                  onChange={(e) => set("feeCategoryId", e.target.value)}
                >
                  <option value="">Tất cả loại phí</option>
                  {feeList.map((f) => (
                    <option key={f.id} value={f.id}>
                      {f.name}
                    </option>
                  ))}
                </SelectInput>
              </Field>
            )}
            {type === "HOUSEHOLD_DETAIL" && (
              <Field label="Tình trạng nộp" name="paymentStatus">
                <SelectInput
                  name="paymentStatus"
                  value={form.paymentStatus}
                  onChange={(e) => set("paymentStatus", e.target.value)}
                >
                  {debtFilterOptions.map(([v, l]) => (
                    <option key={v} value={v}>
                      {l}
                    </option>
                  ))}
                </SelectInput>
              </Field>
            )}
            {type === "RECEIPT_LIST" && (
              <Field label="Hình thức thu" name="paymentMethod">
                <SelectInput
                  name="paymentMethod"
                  value={form.paymentMethod}
                  onChange={(e) => set("paymentMethod", e.target.value)}
                >
                  <option value="">Tất cả hình thức</option>
                  {Object.entries(paymentMethodLabel).map(([v, l]) => (
                    <option key={v} value={v}>
                      {l}
                    </option>
                  ))}
                </SelectInput>
              </Field>
            )}
            {(type === "HOUSEHOLD_DETAIL" || type === "DEBT_LIST") && (
              <Field label="Tầng" name="floor">
                <TextInput
                  name="floor"
                  type="number"
                  value={form.floor}
                  onChange={(e) => set("floor", e.target.value)}
                />
              </Field>
            )}
          </div>
          <div className="action-row">
            {ranged &&
              [
                ["THIS_MONTH", "Tháng này"],
                ["LAST_MONTH", "Tháng trước"],
                ["THIS_YEAR", "Năm nay"],
              ].map(([k, l]) => (
                <button
                  key={k}
                  type="button"
                  className="btn btn-ghost btn-small"
                  onClick={() => {
                    setForm((f) => ({ ...f, ...quickRange(k, today) }));
                    setErrors({});
                  }}
                >
                  {l}
                </button>
              ))}
            <button type="submit" className="btn btn-primary push-right">
              <FileBarChart size={16} /> Lập báo cáo
            </button>
          </div>
        </form>
      </Panel>
      {Object.keys(errors).length > 0 && (
        <Alert>Khoảng thời gian không hợp lệ, vui lòng chọn lại.</Alert>
      )}
      <Panel
        title={data?.title && ready ? data.title : "Kết quả báo cáo"}
        extra={
          <ExportButtons
            small
            disabled={!ready}
            title="Hãy lập báo cáo trước khi xuất file"
            onExport={(format) => feeReportApi.export({ ...applied, format })}
          />
        }
      >
        {!applied ? (
          <EmptyState
            title="Chưa lập báo cáo"
            description="Chọn điều kiện rồi nhấn “Lập báo cáo”. Nút xuất file chỉ bật sau khi báo cáo đã hiển thị."
          />
        ) : error ? (
          <Alert>{error.message}</Alert>
        ) : loading || !data ? (
          <LoadState />
        ) : (
          <>
            <p className="cell-note">
              Lập lúc {formatDateTime(data.generatedAt)}
              {data.generatedBy && ` · Người lập: ${data.generatedBy}`}
            </p>
            <Summary type={shownType} s={data.summary} />
            {rec && (
              <p className="info-inline">
                Đối soát với giao dịch gốc:{" "}
                <StatusBadge tone={rec.matched ? "green" : "red"}>
                  {rec.matched ? "Khớp 100%" : "Không khớp"}
                </StatusBadge>{" "}
                {rec.receiptDetailTotal != null &&
                  `Tổng chi tiết phiếu thu ${money(rec.receiptDetailTotal)} · `}
                {rec.receivableCount != null &&
                  `${rec.receivableCount} khoản phải thu`}
              </p>
            )}
            {data.byMonth?.length > 1 && (
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Tháng</th>
                      <th className="num">Phải thu</th>
                      <th className="num">Đã thu</th>
                      <th className="num">Còn nợ</th>
                      <th className="num">Tỷ lệ</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.byMonth.map((m) => (
                      <tr key={m.label}>
                        <td>{m.label}</td>
                        <td className="num">{money(m.totalAmountDue)}</td>
                        <td className="num">{money(m.totalAmountPaid)}</td>
                        <td className="num">
                          {money(m.totalOutstandingAmount)}
                        </td>
                        <td className="num">{pct(m.completionRate)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            {!rows.length ? (
              <EmptyState
                title="Không có dữ liệu"
                description="Không có dữ liệu thu phí trong phạm vi đã chọn. Các số liệu tổng hợp bằng 0."
              />
            ) : (
              <>
                <div className="table-scroll">
                  <table>
                    <thead>
                      <tr>
                        {columns.map(([label, , num]) => (
                          <th key={label} className={num ? "num" : undefined}>
                            {label}
                          </th>
                        ))}
                      </tr>
                    </thead>
                    <tbody>
                      {rows.map((r, i) => (
                        <tr key={rowKey(r, i)}>
                          {columns.map(([label, render, num]) => (
                            <td key={label} className={num ? "num" : undefined}>
                              {render(r)}
                            </td>
                          ))}
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
                <Pagination
                  page={page}
                  totalPages={data.rows.totalPages}
                  totalElements={data.rows.totalElements}
                  onChange={setPage}
                />
              </>
            )}
          </>
        )}
      </Panel>
    </>
  );
}
