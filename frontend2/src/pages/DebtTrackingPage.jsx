import React, { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { debtApi, periodApi } from "../api/services";
import {
  HouseholdDebtPanel,
  PaymentStatus,
  ProgressBar,
  StatGrid,
} from "../components/Finance";
import {
  EmptyState,
  HelpText,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Pagination,
  Panel,
  StatusBadge,
} from "../components/UI";
import { formatDate } from "../utils/format";
import { money } from "../utils/supplement";
import useResource from "../utils/useResource";

const TABS = [
  ["ALL", "Tất cả", "totalHouseholds"],
  ["PAID", "Đã nộp đủ", "paidHouseholdsCount"],
  ["PARTIALLY_PAID", "Nộp một phần", "partiallyPaidHouseholdsCount"],
  ["UNPAID", "Chưa nộp", "unpaidHouseholdsCount"],
  ["OVERDUE", "Nợ quá hạn", "overdueHouseholdsCount"],
];

function DebtList({ periodId, period, summary }) {
  const [status, setStatus] = useState("ALL");
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(1);
  const [detail, setDetail] = useState(null);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      debtApi.householdDebts(
        periodId,
        {
          status: status === "ALL" ? undefined : status,
          keyword: keyword.trim(),
          page,
          size: 20,
        },
        { signal },
      ),
    [periodId, status, keyword, page],
    { delay: 250 },
  );
  return (
    <Panel title="Tình trạng nộp phí theo hộ">
      <div className="tabs" role="tablist" aria-label="Lọc theo tình trạng nộp">
        {TABS.map(([value, label, countKey]) => (
          <button
            key={value}
            role="tab"
            aria-selected={status === value}
            className={status === value ? "tab-active" : ""}
            onClick={() => {
              setStatus(value);
              setPage(1);
            }}
          >
            {label}
            {summary?.[countKey] != null && (
              <span className="tab-count">{summary[countKey]}</span>
            )}
          </button>
        ))}
      </div>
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
      </div>
      {error?.code === "PERIOD_NOT_GENERATED" ? (
        <EmptyState
          title="Kỳ thu chưa được lập danh sách"
          description="Kỳ này chưa có khoản phải thu nên chưa thể theo dõi công nợ."
        />
      ) : error ? (
        <PageError error={error} retry={reload} />
      ) : loading ? (
        <LoadState />
      ) : !data?.content?.length ? (
        <EmptyState
          title="Không có hộ phù hợp"
          description="Không có hộ nào khớp với tình trạng hoặc từ khóa đã chọn."
        />
      ) : (
        <>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Hộ / căn hộ</th>
                  <th>Chủ hộ</th>
                  <th className="num">Phải thu</th>
                  <th className="num">Đã nộp</th>
                  <th className="num">Còn nợ</th>
                  <th>Hạn sớm nhất</th>
                  <th>Trạng thái</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((h) => (
                  <tr key={h.householdId}>
                    <td>
                      <Link
                        className="table-link"
                        to={`/ho-gia-dinh/${h.householdId}`}
                      >
                        {h.householdCode}
                      </Link>
                      <small className="cell-note">
                        Căn {h.apartmentNo} · {h.receivablesCount} khoản
                      </small>
                    </td>
                    <td>
                      {h.headFullName || "—"}
                      {h.phone && (
                        <small className="cell-note">{h.phone}</small>
                      )}
                    </td>
                    <td className="num">{money(h.totalDue)}</td>
                    <td className="num">{money(h.totalPaid)}</td>
                    <td className="num">
                      <strong
                        className={h.outstandingAmount > 0 ? "danger-text" : ""}
                      >
                        {money(h.outstandingAmount)}
                      </strong>
                    </td>
                    <td>{formatDate(h.earliestDueDate)}</td>
                    <td>
                      <PaymentStatus status={h.status} overdue={h.isOverdue} />
                    </td>
                    <td>
                      <button
                        className="table-action text-button"
                        onClick={() => setDetail(h)}
                      >
                        Chi tiết
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination
            page={page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            onChange={setPage}
          />
        </>
      )}
      {detail && (
        <Modal
          title={`Công nợ hộ ${detail.householdCode} · Căn ${detail.apartmentNo}`}
          onClose={() => setDetail(null)}
          maxWidth={900}
        >
          <p className="confirm-text">
            Chủ hộ: <strong>{detail.headFullName || "—"}</strong> · Kỳ{" "}
            <strong>{period?.name}</strong>
          </p>
          <HouseholdDebtPanel
            householdId={detail.householdId}
            billingPeriodId={periodId}
            canCollect={period?.status === "OPEN"}
          />
        </Modal>
      )}
    </Panel>
  );
}

/** US-16: Ban quản trị / Kế toán theo dõi hộ đã nộp, chưa nộp và nợ đọng theo kỳ. */
export default function DebtTrackingPage() {
  const [params, setParams] = useSearchParams();
  const periods = useResource(
    (signal) =>
      periodApi.list({ generated: true, page: 1, size: 100 }, { signal }),
    [],
  );
  const list = periods.data?.content || [];
  const periodId = params.get("ky") || (list[0] ? String(list[0].id) : "");
  const period = list.find((p) => String(p.id) === periodId) || null;
  const summary = useResource(
    (signal) => debtApi.summary(periodId, { signal }),
    [periodId],
    { enabled: Boolean(periodId) },
  );
  // Chuyển kỳ thì xóa số liệu cũ để không hiển thị nhầm.
  const { setData: setSummary } = summary;
  useEffect(() => setSummary(null), [periodId, setSummary]);
  const s = summary.data;
  const notGenerated = summary.error?.code === "PERIOD_NOT_GENERATED";
  return (
    <>
      <PageHeader
        title="Theo dõi công nợ"
        description="Danh sách hộ đã nộp đủ, nộp một phần, chưa nộp và nợ quá hạn theo từng kỳ thu. Khoản tự nguyện không được tính là nợ."
        actions={
          <Link className="btn btn-secondary" to="/thu-tien">
            Thu tiền mặt
          </Link>
        }
      />
      <section className="panel">
        <div className="filter-bar period-picker">
          <label className="field-title" htmlFor="debt-period">
            Kỳ thu
          </label>
          <select
            id="debt-period"
            value={periodId}
            disabled={periods.loading || !list.length}
            onChange={(e) => setParams({ ky: e.target.value })}
          >
            {periods.loading && <option value="">Đang tải kỳ thu...</option>}
            {!periods.loading && !list.length && (
              <option value="">Chưa có kỳ đã lập danh sách</option>
            )}
            {params.get("ky") && !period && !periods.loading && (
              <option value={periodId}>Kỳ #{periodId}</option>
            )}
            {list.map((p) => (
              <option key={p.id} value={p.id}>
                {p.name} ({p.code})
              </option>
            ))}
          </select>
          {period && (
            <>
              <StatusBadge tone={period.status === "OPEN" ? "green" : "slate"}>
                {period.status === "OPEN" ? "Đang mở" : "Đã đóng sổ"}
              </StatusBadge>
              <span className="cell-note">
                {formatDate(period.startDate)} – {formatDate(period.endDate)}
              </span>
              <Link
                className="table-action push-right"
                to={`/ky-thu/${period.id}`}
              >
                Xem kỳ thu →
              </Link>
            </>
          )}
        </div>
        {periods.error && (
          <PageError error={periods.error} retry={periods.reload} />
        )}
      </section>
      {!periodId ? (
        !periods.loading &&
        !periods.error && (
          <EmptyState
            title="Chưa có kỳ thu nào được lập danh sách"
            description="Hãy lập danh sách khoản phải thu cho một kỳ trước khi theo dõi công nợ."
            action={
              <Link className="btn btn-primary" to="/ky-thu">
                Đến trang Kỳ thu
              </Link>
            }
          />
        )
      ) : notGenerated ? (
        <EmptyState
          title="Kỳ thu chưa được lập danh sách"
          description="Kỳ này chưa có khoản phải thu nên chưa thể theo dõi công nợ."
          action={
            <Link className="btn btn-primary" to={`/ky-thu/${periodId}`}>
              Lập danh sách kỳ thu
            </Link>
          }
        />
      ) : summary.error ? (
        <PageError error={summary.error} retry={summary.reload} />
      ) : (
        <>
          {summary.loading || !s ? (
            <LoadState />
          ) : (
            <>
              <StatGrid
                columns={4}
                items={[
                  {
                    label: "Tổng phải thu",
                    value: money(s.totalAmountDue),
                    note: `${s.totalHouseholds} hộ trong kỳ`,
                  },
                  {
                    label: "Đã thu",
                    value: money(s.totalAmountPaid),
                    tone: "green",
                    note: `${s.paidHouseholdsCount} hộ đã nộp đủ`,
                  },
                  {
                    label: "Còn nợ",
                    value: money(s.totalOutstandingAmount),
                    tone: "red",
                    note: `${s.partiallyPaidHouseholdsCount} hộ nộp một phần · ${s.unpaidHouseholdsCount} hộ chưa nộp`,
                  },
                  {
                    label: "Nợ quá hạn",
                    value: `${s.overdueHouseholdsCount} hộ`,
                    tone: "amber",
                    note: "Còn nợ và đã quá hạn nộp",
                  },
                ]}
              />
              <section className="panel">
                <div className="panel-header">
                  <h2>Tỷ lệ hoàn thành thu phí</h2>
                </div>
                <ProgressBar
                  value={s.completionRate}
                  label="Tỷ lệ số tiền đã thu"
                />
                <HelpText>
                  Tỷ lệ = Tổng đã thu / Tổng phải thu của các khoản bắt buộc
                  trong kỳ.
                </HelpText>
              </section>
            </>
          )}
          <DebtList
            key={periodId}
            periodId={periodId}
            period={period}
            summary={s}
          />
        </>
      )}
    </>
  );
}
