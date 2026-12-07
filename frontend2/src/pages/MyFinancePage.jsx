import React, { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { ChevronDown, ChevronRight } from "lucide-react";
import { meFinanceApi } from "../api/services";
import { PaymentStatus, StatGrid } from "../components/Finance";
import {
  EmptyState,
  HelpText,
  LoadState,
  PageError,
  PageHeader,
  Pagination,
  Panel,
} from "../components/UI";
import { formatDate } from "../utils/format";
import { methodLabels, money } from "../utils/supplement";
import {
  debtFilterOptions,
  outstandingOf,
  paymentMethodLabel,
} from "../utils/finance";
import useResource from "../utils/useResource";

const linkMessage = {
  message:
    "Tài khoản chưa liên kết nhân khẩu thuộc hộ gia đình. Vui lòng liên hệ Ban quản trị để được hỗ trợ.",
};
const friendly = (e) =>
  e?.code === "RESIDENT_LINK_REQUIRED" ? linkMessage : e;

function Receivables() {
  const [status, setStatus] = useState("ALL");
  const [period, setPeriod] = useState(null);
  const [page, setPage] = useState(1);
  const { data, loading, error, reload } = useResource(
    (signal) =>
      meFinanceApi.receivables(
        {
          status: status === "ALL" ? undefined : status,
          billingPeriodId: period?.id,
          page,
          size: 20,
        },
        { signal },
      ),
    [status, period?.id, page],
  );
  return (
    <>
      <div className="filter-bar">
        <select
          aria-label="Lọc trạng thái khoản thu"
          value={status}
          onChange={(e) => {
            setStatus(e.target.value);
            setPage(1);
          }}
        >
          {debtFilterOptions.map(([v, l]) => (
            <option key={v} value={v}>
              {l}
            </option>
          ))}
        </select>
        {period && (
          <button
            className="btn btn-secondary btn-small"
            onClick={() => {
              setPeriod(null);
              setPage(1);
            }}
          >
            Kỳ: {period.name} ✕
          </button>
        )}
      </div>
      {error ? (
        <PageError error={friendly(error)} retry={reload} />
      ) : loading ? (
        <LoadState />
      ) : !data?.content?.length ? (
        <EmptyState
          title="Không có khoản thu phù hợp"
          description={
            status === "ALL" && !period
              ? "Hộ của bạn chưa phát sinh khoản phải thu nào."
              : "Không có khoản thu nào khớp bộ lọc đã chọn."
          }
        />
      ) : (
        <>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Khoản thu</th>
                  <th>Kỳ thu</th>
                  <th>Cách tính</th>
                  <th className="num">Phải thu</th>
                  <th className="num">Đã nộp</th>
                  <th className="num">Còn nợ</th>
                  <th>Hạn nộp</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((r) => (
                  <tr key={r.receivableId}>
                    <td>
                      <strong>{r.feeName}</strong>
                    </td>
                    <td>
                      <button
                        className="table-link text-button"
                        title="Lọc theo kỳ này"
                        onClick={() => {
                          setPeriod({
                            id: r.billingPeriodId,
                            name: r.billingPeriodName,
                          });
                          setPage(1);
                        }}
                      >
                        {r.billingPeriodName}
                      </button>
                    </td>
                    <td>
                      {methodLabels[r.calculationMethod] ||
                        r.calculationMethod ||
                        "—"}
                      <small className="cell-note">
                        {r.quantity != null
                          ? `${r.quantity} m² × ${money(r.unitPriceApplied)}`
                          : money(r.unitPriceApplied)}
                      </small>
                    </td>
                    <td className="num">{money(r.amountDue)}</td>
                    <td className="num">{money(r.paidAmount)}</td>
                    <td className="num">
                      <strong
                        className={outstandingOf(r) > 0 ? "danger-text" : ""}
                      >
                        {money(outstandingOf(r))}
                      </strong>
                    </td>
                    <td>{formatDate(r.dueDate)}</td>
                    <td>
                      <PaymentStatus status={r.status} overdue={r.isOverdue} />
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
      <HelpText>
        Còn nợ = Phải thu − Đã nộp. Bấm vào tên kỳ thu để xem riêng các khoản
        của kỳ đó.
      </HelpText>
    </>
  );
}

function Payments() {
  const [year, setYear] = useState("");
  const [page, setPage] = useState(1);
  const [open, setOpen] = useState({});
  const { data, loading, error, reload } = useResource(
    (signal) =>
      meFinanceApi.payments(
        { year: /^\d{4}$/.test(year) ? year : undefined, page, size: 20 },
        { signal },
      ),
    [year, page],
    { delay: 250 },
  );
  return (
    <>
      <div className="filter-bar">
        <input
          type="number"
          aria-label="Lọc theo năm"
          placeholder="Năm"
          min={2000}
          max={2100}
          value={year}
          onChange={(e) => {
            setYear(e.target.value);
            setPage(1);
          }}
        />
      </div>
      {error ? (
        <PageError error={friendly(error)} retry={reload} />
      ) : loading ? (
        <LoadState />
      ) : !data?.content?.length ? (
        <EmptyState
          title="Chưa có lần nộp phí nào"
          description="Các phiếu thu của hộ sẽ xuất hiện tại đây sau khi nộp tiền tại quầy."
        />
      ) : (
        <>
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th></th>
                  <th>Mã phiếu</th>
                  <th>Ngày nộp</th>
                  <th>Hình thức</th>
                  <th className="num">Số tiền</th>
                  <th>Người thu</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((p) => {
                  const expanded = open[p.receiptId];
                  return (
                    <React.Fragment key={p.receiptId}>
                      <tr>
                        <td>
                          <button
                            className="icon-btn"
                            aria-expanded={Boolean(expanded)}
                            aria-label={`Xem chi tiết phiếu ${p.receiptCode}`}
                            onClick={() =>
                              setOpen({ ...open, [p.receiptId]: !expanded })
                            }
                          >
                            {expanded ? (
                              <ChevronDown size={16} />
                            ) : (
                              <ChevronRight size={16} />
                            )}
                          </button>
                        </td>
                        <td>
                          <strong>{p.receiptCode}</strong>
                          {p.note && (
                            <small className="cell-note">{p.note}</small>
                          )}
                        </td>
                        <td>{formatDate(p.paymentDate)}</td>
                        <td>
                          {paymentMethodLabel[p.paymentMethod] ||
                            p.paymentMethod}
                        </td>
                        <td className="num">
                          <strong>{money(p.totalAmount)}</strong>
                        </td>
                        <td>{p.collectorName || "—"}</td>
                      </tr>
                      {expanded && (
                        <tr className="row-detail">
                          <td></td>
                          <td colSpan={5}>
                            <ul className="receipt-lines">
                              {(p.details || []).map((d, i) => (
                                <li key={i}>
                                  <span>{d.feeName}</span>
                                  <strong>{money(d.amountPaid)}</strong>
                                </li>
                              ))}
                            </ul>
                          </td>
                        </tr>
                      )}
                    </React.Fragment>
                  );
                })}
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
    </>
  );
}

function Donations() {
  const [page, setPage] = useState(1);
  const { data, loading, error, reload } = useResource(
    (signal) => meFinanceApi.donations({ page, size: 20 }, { signal }),
    [page],
  );
  return error ? (
    <PageError error={friendly(error)} retry={reload} />
  ) : loading ? (
    <LoadState />
  ) : !data?.content?.length ? (
    <EmptyState
      title="Hộ chưa tham gia đóng góp"
      description="Đóng góp tự nguyện không bắt buộc và không phát sinh công nợ."
      action={
        <Link className="btn btn-secondary" to="/van-dong">
          Xem các đợt vận động
        </Link>
      }
    />
  ) : (
    <>
      <div className="table-scroll">
        <table>
          <thead>
            <tr>
              <th>Đợt vận động</th>
              <th>Ngày đóng góp</th>
              <th className="num">Số tiền</th>
              <th>Ghi chú</th>
            </tr>
          </thead>
          <tbody>
            {data.content.map((d) => (
              <tr key={d.id}>
                <td>
                  <Link className="table-link" to={`/van-dong/${d.campaignId}`}>
                    {d.campaignTitle}
                  </Link>
                </td>
                <td>{formatDate(d.donationDate)}</td>
                <td className="num">
                  <strong>{money(d.amount)}</strong>
                </td>
                <td>{d.note || "—"}</td>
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
  );
}

const TABS = [
  ["khoan-thu", "Khoản phải thu", Receivables],
  ["lich-su", "Lịch sử nộp phí", Payments],
  ["dong-gop", "Đóng góp tự nguyện", Donations],
];

/** US-17: Cư dân tra cứu công nợ và lịch sử nộp phí của chính hộ mình. */
export default function MyFinancePage() {
  const [params, setParams] = useSearchParams();
  const tab = TABS.find(([k]) => k === params.get("tab")) || TABS[0];
  const Current = tab[2];
  const {
    data: s,
    loading,
    error,
    reload,
  } = useResource((signal) => meFinanceApi.summary({ signal }), []);
  if (error?.code === "RESIDENT_LINK_REQUIRED")
    return (
      <>
        <PageHeader title="Công nợ & nộp phí" />
        <PageError error={linkMessage} />
      </>
    );
  return (
    <>
      <PageHeader
        title="Công nợ & nộp phí"
        description={
          s
            ? `Hộ ${s.householdCode} · Căn ${s.apartmentNo} — chỉ hiển thị dữ liệu của hộ bạn.`
            : "Các khoản phải thu, đã nộp và còn nợ của hộ bạn."
        }
        actions={
          <div className="action-row">
            <Link className="btn btn-primary" to="/chuyen-khoan">
              Chuyển khoản & mã QR
            </Link>
            <Link className="btn btn-secondary" to="/ho-cua-toi">
              Hộ của tôi
            </Link>
          </div>
        }
      />
      {error ? (
        <PageError error={error} retry={reload} />
      ) : loading || !s ? (
        <LoadState />
      ) : (
        <StatGrid
          columns={4}
          items={[
            {
              label: "Phải thu kỳ hiện tại",
              value: money(s.totalCurrentPeriodDue),
              note: `Đã nộp ${money(s.totalCurrentPeriodPaid)}`,
            },
            {
              label: "Còn nợ kỳ hiện tại",
              value: money(s.currentPeriodOutstanding),
              tone: s.currentPeriodOutstanding > 0 ? "amber" : "green",
            },
            {
              label: "Nợ quá hạn",
              value: money(s.totalOverdueDebt),
              tone: s.totalOverdueDebt > 0 ? "red" : "green",
              note: "Các khoản đã quá hạn nộp",
            },
            {
              label: "Tổng cần nộp",
              value: money(s.totalPayableAmount),
              tone: s.totalPayableAmount > 0 ? "red" : "green",
              note:
                s.totalPayableAmount > 0
                  ? "Vui lòng nộp tại quầy Ban quản trị"
                  : "Hộ đã hoàn thành nghĩa vụ",
            },
          ]}
        />
      )}
      <Panel title="Chi tiết tài chính của hộ">
        <div className="tabs" role="tablist" aria-label="Thông tin tài chính">
          {TABS.map(([key, label]) => (
            <button
              key={key}
              role="tab"
              aria-selected={tab[0] === key}
              className={tab[0] === key ? "tab-active" : ""}
              onClick={() => setParams(key === TABS[0][0] ? {} : { tab: key })}
            >
              {label}
            </button>
          ))}
        </div>
        <Current />
      </Panel>
    </>
  );
}
