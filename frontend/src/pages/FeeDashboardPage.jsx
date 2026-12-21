import React, { useState } from "react";
import { Link } from "react-router-dom";
import { dashboardApi, periodApi } from "../api/services";
import { ProgressBar, StatGrid } from "../components/Finance";
import {
  Alert,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Panel,
  StatusBadge,
} from "../components/UI";
import { formatDate } from "../utils/format";
import { money, vietnamToday } from "../utils/supplement";
import { formatPercent, paymentMethodLabel } from "../utils/finance";
import { agingBucketLabel } from "../utils/reports";
import useResource from "../utils/useResource";

const ZERO_KPI = {
  totalHouseholds: 0,
  paidHouseholdsCount: 0,
  partiallyPaidHouseholdsCount: 0,
  unpaidHouseholdsCount: 0,
  overdueHouseholdsCount: 0,
  totalAmountDue: 0,
  totalAmountPaid: 0,
  totalOutstandingAmount: 0,
  completionRate: 0,
  householdCompletionRate: 0,
};
const signed = (v) =>
  `${Number(v) > 0 ? "+" : ""}${Number(v || 0).toLocaleString("vi-VN", { maximumFractionDigits: 1 })}`;

function Statistics({ year }) {
  const [granularity, setGranularity] = useState("MONTH");
  const { data, loading, error, reload } = useResource(
    (signal) =>
      dashboardApi.feeStatistics(
        granularity === "MONTH" ? { granularity, year } : { granularity },
        { signal },
      ),
    [granularity, year],
  );
  const items = data?.items || [];
  const max = Math.max(1, ...items.map((i) => Number(i.totalAmountDue) || 0));
  return (
    <Panel
      title={
        granularity === "MONTH"
          ? `Thống kê theo tháng năm ${year}`
          : "Thống kê theo năm"
      }
      extra={
        <div className="tabs" role="tablist" aria-label="Đơn vị thống kê">
          {[
            ["MONTH", "Theo tháng"],
            ["YEAR", "Theo năm"],
          ].map(([v, l]) => (
            <button
              key={v}
              role="tab"
              aria-selected={granularity === v}
              className={granularity === v ? "tab-active" : ""}
              onClick={() => setGranularity(v)}
            >
              {l}
            </button>
          ))}
        </div>
      }
    >
      {error ? (
        <PageError error={error} retry={reload} />
      ) : loading || !data ? (
        <LoadState />
      ) : (
        <>
          <div
            className="bar-chart"
            role="img"
            aria-label="Biểu đồ phải thu và đã thu"
          >
            {items.map((i) => (
              <div className="bar-col" key={i.label}>
                <div
                  className="bar-track"
                  title={`${i.label}: đã thu ${money(i.totalAmountPaid)} / ${money(i.totalAmountDue)}`}
                >
                  <div
                    className="bar bar-due"
                    style={{
                      height: `${(Number(i.totalAmountDue) / max) * 100}%`,
                    }}
                  />
                  <div
                    className="bar bar-paid"
                    style={{
                      height: `${(Number(i.totalAmountPaid) / max) * 100}%`,
                    }}
                  />
                </div>
                <span>{i.label}</span>
              </div>
            ))}
          </div>
          <p className="cell-note chart-legend">
            <span className="legend legend-due" /> Phải thu{" "}
            <span className="legend legend-paid" /> Đã thu
          </p>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>{granularity === "MONTH" ? "Tháng" : "Năm"}</th>
                  <th className="num">Số kỳ</th>
                  <th className="num">Phải thu</th>
                  <th className="num">Đã thu</th>
                  <th className="num">Còn thiếu</th>
                  <th className="num">Tỷ lệ</th>
                </tr>
              </thead>
              <tbody>
                {items.map((i) => (
                  <tr key={i.label}>
                    <td>{i.label}</td>
                    <td className="num">{i.periodCount ?? 0}</td>
                    <td className="num">{money(i.totalAmountDue)}</td>
                    <td className="num">{money(i.totalAmountPaid)}</td>
                    <td className="num">{money(i.totalOutstandingAmount)}</td>
                    <td className="num">{formatPercent(i.completionRate)}</td>
                  </tr>
                ))}
                {data.totals && (
                  <tr className="total-row">
                    <td>
                      <strong>Tổng cộng</strong>
                    </td>
                    <td></td>
                    <td className="num">
                      <strong>{money(data.totals.totalAmountDue)}</strong>
                    </td>
                    <td className="num">
                      <strong>{money(data.totals.totalAmountPaid)}</strong>
                    </td>
                    <td className="num">
                      <strong>
                        {money(data.totals.totalOutstandingAmount)}
                      </strong>
                    </td>
                    <td className="num">
                      <strong>
                        {formatPercent(data.totals.completionRate)}
                      </strong>
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </Panel>
  );
}

function TopDebtors() {
  const { data, loading, error, reload } = useResource(
    (signal) => dashboardApi.topDebtors({ limit: 10 }, { signal }),
    [],
  );
  return (
    <Panel title="Hộ nợ nhiều nhất (cộng dồn mọi kỳ)">
      {error ? (
        <PageError error={error} retry={reload} />
      ) : loading ? (
        <LoadState />
      ) : !data?.length ? (
        <EmptyState
          title="Không có hộ nợ"
          description="Hiện không có hộ nào còn nợ khoản bắt buộc."
        />
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr>
                <th>Hộ / căn hộ</th>
                <th>Chủ hộ</th>
                <th className="num">Tổng nợ</th>
                <th className="num">Số kỳ quá hạn</th>
                <th>Hạn cũ nhất</th>
                <th className="num">Quá hạn (ngày)</th>
              </tr>
            </thead>
            <tbody>
              {data.map((h) => (
                <tr key={h.householdId}>
                  <td>
                    <Link
                      className="table-link"
                      to={`/ho-gia-dinh/${h.householdId}`}
                    >
                      {h.householdCode}
                    </Link>
                    <small className="cell-note">Căn {h.apartmentNo}</small>
                  </td>
                  <td>
                    {h.headFullName || "—"}
                    {h.phone && <small className="cell-note">{h.phone}</small>}
                  </td>
                  <td className="num">
                    <strong className="danger-text">
                      {money(h.totalOutstanding)}
                    </strong>
                  </td>
                  <td className="num">{h.overduePeriodsCount ?? 0}</td>
                  <td>{formatDate(h.oldestDueDate)}</td>
                  <td className="num">{h.maxOverdueDays ?? 0}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </Panel>
  );
}

/** US-34: Bảng điều khiển tổng quan tình hình thu phí (BQT, Kế toán). */
export default function FeeDashboardPage() {
  const today = vietnamToday();
  const [mode, setMode] = useState("LATEST");
  const [periodId, setPeriodId] = useState("");
  const [year, setYear] = useState(today.slice(0, 4));
  const [month, setMonth] = useState(String(Number(today.slice(5, 7))));
  const periods = useResource(
    (signal) => periodApi.list({ page: 1, size: 100 }, { signal }),
    [],
  );
  const list = periods.data?.content || [];
  const yearValid = /^\d{4}$/.test(year);
  const params =
    mode === "PERIOD"
      ? { billingPeriodId: periodId }
      : mode === "MONTH"
        ? { year, month }
        : mode === "YEAR"
          ? { year }
          : {};
  const ready =
    mode === "LATEST" || (mode === "PERIOD" ? Boolean(periodId) : yearValid);
  const { data, loading, error, reload } = useResource(
    (signal) => dashboardApi.feeOverview(params, { signal }),
    [mode, periodId, year, month],
    { enabled: ready, delay: 200 },
  );
  const kpi = { ...ZERO_KPI, ...(data?.kpi || {}) };
  const cmp = data?.comparisonWithPrevious;
  const collections = data?.collectionsThisMonth;
  const aging = data?.debtAging;
  return (
    <>
      <PageHeader
        title="Tổng quan thu phí"
        description="Số tiền đã thu, còn thiếu và tỷ lệ hoàn thành của các khoản bắt buộc (gồm khoản thu hộ). Khoản tự nguyện và tiền đóng góp không được tính."
        actions={
          <Link className="btn btn-secondary" to="/bao-cao-thu-phi">
            Lập báo cáo thu phí
          </Link>
        }
      />
      <section className="panel">
        <div className="filter-bar period-picker">
          <label className="field-title" htmlFor="scope-mode">
            Phạm vi
          </label>
          <select
            id="scope-mode"
            value={mode}
            onChange={(e) => {
              const next = e.target.value;
              if (next === "PERIOD" && !periodId && list[0])
                setPeriodId(String(list[0].id));
              setMode(next);
            }}
          >
            <option value="LATEST">Kỳ gần nhất</option>
            <option value="PERIOD">Theo kỳ thu</option>
            <option value="MONTH">Theo tháng</option>
            <option value="YEAR">Theo năm</option>
          </select>
          {mode === "PERIOD" && (
            <select
              aria-label="Kỳ thu"
              value={periodId}
              disabled={periods.loading || !list.length}
              onChange={(e) => setPeriodId(e.target.value)}
            >
              {!list.length && <option value="">Chưa có kỳ thu</option>}
              {list.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.name} ({p.code})
                </option>
              ))}
            </select>
          )}
          {mode === "MONTH" && (
            <select
              aria-label="Tháng"
              value={month}
              onChange={(e) => setMonth(e.target.value)}
            >
              {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                <option key={m} value={m}>
                  Tháng {m}
                </option>
              ))}
            </select>
          )}
          {(mode === "MONTH" || mode === "YEAR") && (
            <input
              aria-label="Năm"
              type="number"
              min="2000"
              max="2100"
              value={year}
              onChange={(e) => setYear(e.target.value)}
            />
          )}
          {data?.scope?.label && (
            <StatusBadge tone="blue">{data.scope.label}</StatusBadge>
          )}
          {data?.asOfDate && (
            <span className="cell-note">
              Số liệu tính đến {formatDate(data.asOfDate)}
            </span>
          )}
        </div>
      </section>
      {!ready ? (
        <EmptyState
          title="Chọn phạm vi thống kê"
          description="Hãy chọn kỳ thu hoặc nhập năm hợp lệ."
        />
      ) : error ? (
        <PageError
          error={
            error.code === "NOT_FOUND"
              ? { message: "Kỳ thu không tồn tại." }
              : error
          }
          retry={reload}
        />
      ) : loading || !data ? (
        <LoadState />
      ) : (
        <>
          {/* AC2: chưa có giao dịch → số 0 kèm chú thích, không báo lỗi. */}
          {data.hasData === false && (
            <Alert tone="info">
              Chưa có dữ liệu thu trong phạm vi đã chọn. Các số liệu hiển thị
              bằng 0.
            </Alert>
          )}
          <StatGrid
            columns={4}
            items={[
              {
                label: "Tổng phải thu",
                value: money(kpi.totalAmountDue),
                note: `${kpi.totalHouseholds} hộ trong phạm vi`,
              },
              {
                label: "Đã thu",
                value: money(kpi.totalAmountPaid),
                tone: "green",
                note: `${kpi.paidHouseholdsCount} hộ đã nộp đủ`,
              },
              {
                label: "Còn thiếu",
                value: money(kpi.totalOutstandingAmount),
                tone: "red",
                note: `${kpi.partiallyPaidHouseholdsCount} hộ nộp một phần · ${kpi.unpaidHouseholdsCount} hộ chưa nộp`,
              },
              {
                label: "Nợ quá hạn",
                value: `${kpi.overdueHouseholdsCount} hộ`,
                tone: "amber",
                note: `Tỷ lệ hộ nộp đủ ${formatPercent(kpi.householdCompletionRate)}`,
              },
            ]}
          />
          <section className="panel">
            <div className="panel-header">
              <h2>Tỷ lệ hoàn thành thu phí</h2>
            </div>
            <ProgressBar
              value={kpi.completionRate}
              label="Tỷ lệ số tiền đã thu"
            />
            {cmp && (
              <p className="info-inline">
                So với {cmp.label}: {formatPercent(cmp.completionRate)} (
                <strong
                  className={
                    Number(cmp.completionRateChange) < 0 ? "danger-text" : ""
                  }
                >
                  {signed(cmp.completionRateChange)} điểm %
                </strong>
                )
              </p>
            )}
          </section>
          <Panel title="Theo loại phí">
            {!data.byFeeCategory?.length ? (
              <EmptyState
                title="Chưa có khoản phải thu"
                description="Phạm vi đã chọn chưa phát sinh khoản bắt buộc nào."
              />
            ) : (
              <div className="table-scroll">
                <table>
                  <thead>
                    <tr>
                      <th>Loại phí</th>
                      <th className="num">Phải thu</th>
                      <th className="num">Đã thu</th>
                      <th className="num">Còn thiếu</th>
                      <th>Tỷ lệ</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.byFeeCategory.map((c) => (
                      <tr key={c.feeCategoryId}>
                        <td>
                          {c.feeCategoryName}{" "}
                          {c.isCollectionOnBehalf && (
                            <StatusBadge tone="blue">Thu hộ</StatusBadge>
                          )}
                        </td>
                        <td className="num">{money(c.totalDue)}</td>
                        <td className="num">{money(c.totalPaid)}</td>
                        <td className="num">{money(c.outstanding)}</td>
                        <td className="progress-cell">
                          <ProgressBar
                            value={c.completionRate}
                            label={`Tỷ lệ thu ${c.feeCategoryName}`}
                          />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Panel>
          <div className="two-col">
            <Panel
              title={`Thực thu trong tháng ${collections?.month ? collections.month.split("-").reverse().join("/") : ""}`}
            >
              <dl className="data-list">
                <div className="data-line">
                  <dt>Tổng thực thu</dt>
                  <dd>
                    <strong>{money(collections?.totalCollected ?? 0)}</strong>
                  </dd>
                </div>
                <div className="data-line">
                  <dt>Số phiếu thu</dt>
                  <dd>{collections?.receiptCount ?? 0}</dd>
                </div>
                {(collections?.byPaymentMethod || []).map((m) => (
                  <div className="data-line" key={m.paymentMethod}>
                    <dt>
                      {paymentMethodLabel[m.paymentMethod] || m.paymentMethod}
                    </dt>
                    <dd>
                      {money(m.amount)} · {m.receiptCount} phiếu
                    </dd>
                  </div>
                ))}
              </dl>
            </Panel>
            <Panel title="Tuổi nợ toàn tòa nhà (mọi kỳ)">
              <dl className="data-list">
                <div className="data-line">
                  <dt>Tổng nợ tồn đọng</dt>
                  <dd>
                    <strong className="danger-text">
                      {money(aging?.totalOutstanding ?? 0)}
                    </strong>
                  </dd>
                </div>
                {(aging?.buckets || []).map((b) => (
                  <div className="data-line" key={b.bucket}>
                    <dt>{agingBucketLabel[b.bucket] || b.bucket}</dt>
                    <dd>
                      {money(b.amount)} · {b.householdCount} hộ
                    </dd>
                  </div>
                ))}
              </dl>
            </Panel>
          </div>
        </>
      )}
      <Statistics year={yearValid ? year : today.slice(0, 4)} />
      <TopDebtors />
    </>
  );
}
