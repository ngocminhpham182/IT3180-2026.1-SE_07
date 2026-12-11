import React from "react";
import { Link } from "react-router-dom";
import {
  ArrowUpRight,
  Bell,
  Building2,
  CalendarDays,
  ChevronRight,
  CircleDollarSign,
  RefreshCw,
  ShieldCheck,
  UsersRound,
} from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import {
  dashboardApi,
  householdApi,
  residentApi,
  requestApi,
  notificationApi,
} from "../api/services";
import useResource from "../utils/useResource";
import { formatDate } from "../utils/format";
import { requestTypes } from "../utils/residentRequests";
import PersonalHomePage from "./PersonalHomePage";
import "./Dashboard.css";

const number = (value) =>
  value == null ? "—" : Number(value).toLocaleString("vi-VN");
const currency = (value) => {
  if (value == null) return "—";
  const amount = Number(value);
  const divisor = amount >= 1e9 ? 1e9 : amount >= 1e6 ? 1e6 : 1;
  const unit = divisor === 1e9 ? " tỷ" : divisor === 1e6 ? " triệu" : "";
  return (
    (amount / divisor).toLocaleString("vi-VN", { maximumFractionDigits: 2 }) +
    unit
  );
};
function Section({ title, subtitle, action, children, className = "" }) {
  return (
    <section className={`dash-panel ${className}`}>
      <div className="dash-panel-head">
        <div>
          <h2>{title}</h2>
          {subtitle && <p>{subtitle}</p>}
        </div>
        {action}
      </div>
      {children}
    </section>
  );
}
function RevenueChart({ items }) {
  if (!items.length)
    return <div className="dash-empty">Chưa có số liệu thu phí trong năm.</div>;
  const max = Math.max(
    1,
    ...items.flatMap((i) => [
      Number(i.totalAmountDue) || 0,
      Number(i.totalAmountPaid) || 0,
    ]),
  );
  const magnitude = Math.max(1000000, 10 ** Math.floor(Math.log10(max)));
  const ceiling = Math.ceil(max / magnitude) * magnitude;
  const width = 680,
    height = 210,
    left = 64,
    bottom = 175,
    step = 590 / items.length;
  return (
    <svg
      className="dash-chart"
      viewBox={`0 0 ${width} ${height}`}
      role="img"
      aria-label="Biểu đồ số tiền phải thu và đã thu theo tháng, đơn vị triệu đồng"
    >
      {[0, 1, 2, 3, 4].map((i) => (
        <g key={i}>
          <line
            x1={left}
            y1={bottom - i * 36}
            x2="665"
            y2={bottom - i * 36}
            stroke="var(--bm-border)"
            strokeDasharray="3 4"
          />
          <text x="50" y={bottom - i * 36 + 4} textAnchor="end">
            {number(((ceiling / 1000000) * i) / 4)}
          </text>
        </g>
      ))}
      {items.map((item, i) => {
        const x = left + i * step + step * 0.16;
        const bar = Math.min(24, step * 0.29);
        return (
          <g key={item.label}>
            <title>
              {item.label}: Đã thu {number(item.totalAmountPaid)} / Phải thu{" "}
              {number(item.totalAmountDue)} VNĐ
            </title>
            <rect
              x={x}
              y={bottom - ((item.totalAmountPaid || 0) / ceiling) * 144}
              width={bar}
              height={((item.totalAmountPaid || 0) / ceiling) * 144}
              rx="4"
              fill="var(--bm-blue)"
            />
            <rect
              x={x + bar + 5}
              y={bottom - ((item.totalAmountDue || 0) / ceiling) * 144}
              width={bar}
              height={((item.totalAmountDue || 0) / ceiling) * 144}
              rx="4"
              fill="var(--bm-ice)"
            />
            <text x={x + bar} y="201" textAnchor="middle">
              {item.label}
            </text>
          </g>
        );
      })}
    </svg>
  );
}
function ManagementDashboard() {
  const { user, hasRole } = useAuth();
  const manager = hasRole("BQT");
  const date = new Date();
  const year = Number(
    new Intl.DateTimeFormat("en", {
      year: "numeric",
      timeZone: "Asia/Ho_Chi_Minh",
    }).format(date),
  );
  const month = Number(
    new Intl.DateTimeFormat("en", {
      month: "numeric",
      timeZone: "Asia/Ho_Chi_Minh",
    }).format(date),
  );
  const { data, loading, reload } = useResource(
    async (signal) => {
      const jobs = {
        residents: residentApi.list({ page: 1, size: 1 }, { signal }),
        households: householdApi.list({ page: 1, size: 1 }, { signal }),
        overview: dashboardApi.feeOverview({ year, month }, { signal }),
        statistics: dashboardApi.feeStatistics(
          { granularity: "MONTH", year },
          { signal },
        ),
        notices: notificationApi.listBatches({ page: 1, size: 3 }, { signal }),
        ...(manager
          ? {
              requests: requestApi.list(
                { status: "PENDING", page: 1, size: 4 },
                { signal },
              ),
            }
          : {}),
      };
      const results = await Promise.allSettled(Object.values(jobs));
      const output = { failed: [] };
      Object.keys(jobs).forEach((key, i) => {
        if (results[i].status === "fulfilled") output[key] = results[i].value;
        else output.failed.push(key);
      });
      return output;
    },
    [manager, user?.id, year, month],
  );
  const kpi = data?.overview?.kpi;
  const breakdown = [
    {
      label: "Đã nộp đủ",
      value: kpi?.paidHouseholdsCount,
      color: "var(--bm-navy)",
    },
    {
      label: "Nộp một phần",
      value: kpi?.partiallyPaidHouseholdsCount,
      color: "var(--bm-blue)",
    },
    {
      label: "Chưa nộp",
      value: kpi?.unpaidHouseholdsCount,
      color: "var(--bm-ice)",
    },
  ];
  const total = breakdown.reduce(
    (sum, item) => sum + (Number(item.value) || 0),
    0,
  );
  let offset = 0;
  const tiles = [
    {
      label: "Tổng số cư dân",
      value: number(data?.residents?.totalElements),
      unit: "cư dân",
      note: "Nhân khẩu trong hệ thống",
      icon: UsersRound,
      to: "/nhan-khau",
    },
    {
      label: "Hộ gia đình",
      value: number(data?.households?.totalElements),
      unit: "hộ",
      note: "Hồ sơ hộ gia đình đã đăng ký",
      icon: Building2,
      to: "/ho-gia-dinh",
    },
    {
      label: `Đã thu tháng ${month}`,
      value: currency(kpi?.totalAmountPaid),
      unit: "VNĐ",
      note: `Phải thu: ${currency(kpi?.totalAmountDue)} VNĐ`,
      icon: CircleDollarSign,
      to: "/tong-quan-thu-phi",
    },
    manager
      ? {
          label: "Đề nghị chờ duyệt",
          value: number(data?.requests?.totalElements),
          unit: "đề nghị",
          note: "Cần Ban quản trị xem xét",
          icon: ShieldCheck,
          to: "/duyet-de-nghi",
        }
      : {
          label: "Còn phải thu",
          value: currency(kpi?.totalOutstandingAmount),
          unit: "VNĐ",
          note: "Theo phạm vi tháng hiện tại",
          icon: ShieldCheck,
          to: "/cong-no",
        },
  ];
  return (
    <div className="dashboard" aria-busy={loading}>
      <header className="dash-heading">
        <div>
          <div className="dash-eyebrow">TỔNG QUAN VẬN HÀNH</div>
          <h1>Xin chào, {user?.fullName || user?.username}!</h1>
          <p>Theo dõi cư dân, thu phí và các hoạt động của chung cư.</p>
        </div>
        <div className="dash-heading-actions">
          <span className="dash-date">
            <CalendarDays size={15} />
            {new Intl.DateTimeFormat("vi-VN", {
              dateStyle: "long",
              timeZone: "Asia/Ho_Chi_Minh",
            }).format(date)}
          </span>
          <button
            className="dash-refresh"
            onClick={reload}
            disabled={loading}
            aria-label="Tải lại dashboard"
          >
            <RefreshCw size={16} />
          </button>
          <Link className="dash-primary" to="/thu-tien">
            <CircleDollarSign size={16} />
            Lập phiếu thu
          </Link>
        </div>
      </header>
      {loading && (
        <p className="dash-feedback" role="status">
          Đang tải số liệu dashboard…
        </p>
      )}
      {!!data?.failed.length && (
        <div className="dash-feedback" role="alert">
          Một số số liệu chưa tải được. Vui lòng kiểm tra kết nối và thử tải
          lại. <button onClick={reload}>Thử lại</button>
        </div>
      )}
      <div className="dash-stats">
        {tiles.map(({ icon: Icon, ...tile }) => (
          <Link key={tile.label} className="dash-stat" to={tile.to}>
            <div className="dash-stat-label">
              {tile.label}
              <span className="dash-stat-icon">
                <Icon size={20} />
              </span>
            </div>
            <div className="dash-stat-value">
              {loading ? "…" : tile.value}
              <span>{tile.unit}</span>
            </div>
            <div className="dash-stat-note">
              {tile.note}
              <ArrowUpRight size={14} />
            </div>
          </Link>
        ))}
      </div>
      <div className="dash-grid">
        <Section
          title={`Thống kê thu phí (${year})`}
          subtitle="Đơn vị: triệu VNĐ"
          action={
            <div className="dash-legend">
              <span>
                <i style={{ background: "var(--bm-blue)" }} />
                Đã thu
              </span>
              <span>
                <i style={{ background: "var(--bm-ice)" }} />
                Phải thu
              </span>
            </div>
          }
        >
          <RevenueChart items={data?.statistics?.items?.slice(-6) || []} />
        </Section>
        <Section
          title="Tình trạng thanh toán"
          subtitle={`Theo hộ gia đình · Tháng ${month}/${year}`}
        >
          <div className="dash-payment">
            <div className="dash-donut">
              <svg
                viewBox="0 0 120 120"
                role="img"
                aria-label={`Tình trạng thanh toán của ${total} hộ`}
              >
                <circle
                  cx="60"
                  cy="60"
                  r="48"
                  fill="none"
                  stroke="var(--bm-soft)"
                  strokeWidth="17"
                />
                {breakdown.map((item) => {
                  const length = total
                    ? (Number(item.value || 0) / total) * 301.59
                    : 0;
                  const start = offset;
                  offset += length;
                  return (
                    <circle
                      key={item.label}
                      cx="60"
                      cy="60"
                      r="48"
                      fill="none"
                      stroke={item.color}
                      strokeWidth="17"
                      strokeDasharray={`${length} ${301.59 - length}`}
                      strokeDashoffset={-start}
                      transform="rotate(-90 60 60)"
                    />
                  );
                })}
              </svg>
              <div>
                <strong>{kpi ? number(total) : "—"}</strong>
                <span>hộ gia đình</span>
              </div>
            </div>
            <div className="dash-payment-legend">
              {breakdown.map((item) => (
                <div key={item.label}>
                  <span>
                    <i style={{ background: item.color }} />
                    {item.label}
                  </span>
                  <strong>{number(item.value)}</strong>
                </div>
              ))}
            </div>
          </div>
          <Link className="dash-panel-bottom" to="/cong-no">
            Xem chi tiết công nợ
            <ChevronRight size={15} />
          </Link>
        </Section>
        <Section
          title={manager ? "Đề nghị đang chờ duyệt" : "Tổng kết thu phí"}
          subtitle={
            manager
              ? "Ưu tiên xử lý các đề nghị đang chờ"
              : "Số liệu trong tháng hiện tại"
          }
          action={
            <Link
              className="dash-text-link"
              to={manager ? "/duyet-de-nghi" : "/tong-quan-thu-phi"}
            >
              Xem tất cả
              <ChevronRight size={14} />
            </Link>
          }
        >
          {manager ? (
            <div className="dash-table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Cư dân</th>
                    <th>Căn hộ</th>
                    <th>Loại đề nghị</th>
                    <th>Ngày gửi</th>
                    <th>Trạng thái</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {(data?.requests?.content || []).map((item) => (
                    <tr key={item.id}>
                      <td>
                        <strong>
                          {item.resident?.fullName ||
                            item.proposed?.person?.fullName ||
                            "—"}
                        </strong>
                      </td>
                      <td>{item.household?.apartmentNo || "—"}</td>
                      <td>{requestTypes[item.type] || item.type}</td>
                      <td>{formatDate(item.submittedAt)}</td>
                      <td>
                        <span className="dash-pending">Chờ duyệt</span>
                      </td>
                      <td>
                        <Link
                          className="dash-review"
                          to={`/duyet-de-nghi/${item.id}`}
                        >
                          Xem xét
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {!data?.requests?.content?.length && (
                <div className="dash-empty">
                  {data?.requests
                    ? "Không có đề nghị chờ duyệt."
                    : "Chưa có dữ liệu đề nghị."}
                </div>
              )}
            </div>
          ) : (
            <div className="dash-accounting">
              {[
                { label: "Phải thu", value: kpi?.totalAmountDue },
                { label: "Đã thu", value: kpi?.totalAmountPaid },
                { label: "Còn thiếu", value: kpi?.totalOutstandingAmount },
              ].map((item) => (
                <div key={item.label}>
                  <span>{item.label}</span>
                  <strong>{number(item.value)} VNĐ</strong>
                </div>
              ))}
            </div>
          )}
        </Section>
        <Section
          title="Thông báo chung cư"
          subtitle="Các đợt thông báo đã phát hành"
          action={<Bell size={18} />}
        >
          <div className="dash-notices">
            {(data?.notices?.content || []).map((item) => (
              <Link
                to={`/thong-bao-da-gui/${item.batchId}`}
                className="dash-notice"
                key={item.batchId}
              >
                <span className="dash-notice-icon">
                  <Bell size={18} />
                </span>
                <div>
                  <strong>{item.title}</strong>
                  <span>
                    {formatDate(item.createdAt)} · Đã gửi{" "}
                    {number(item.sentCount)}/{number(item.totalTargets)}
                  </span>
                </div>
                <ChevronRight size={15} />
              </Link>
            ))}
            {!data?.notices?.content?.length && (
              <div className="dash-empty">
                {data?.notices
                  ? "Chưa có thông báo."
                  : "Chưa có dữ liệu thông báo."}
              </div>
            )}
          </div>
          <Link className="dash-panel-bottom" to="/thong-bao-da-gui">
            Trung tâm thông báo
            <ChevronRight size={15} />
          </Link>
        </Section>
      </div>
      <div className="dash-footnote">
        <span className="dash-status-dot" />
        BlueMoon · Không gian quản lý chung cư
        <span>Số liệu cập nhật từ hệ thống</span>
      </div>
    </div>
  );
}
export default function HomePage() {
  const { hasRole } = useAuth();
  return hasRole("BQT") || hasRole("ACCOUNTANT") ? (
    <ManagementDashboard />
  ) : (
    <PersonalHomePage />
  );
}
