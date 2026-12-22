import React, { useState } from "react";
import { Link } from "react-router-dom";
import {
  Bell,
  CalendarClock,
  ChevronRight,
  CircleDollarSign,
  ClipboardCheck,
  ClipboardList,
  HandHeart,
  Hourglass,
  KeyRound,
  ListTodo,
  Percent,
  UsersRound,
  Wrench,
} from "lucide-react";
import { useAuth } from "../../auth/AuthContext";
import {
  apartmentApi,
  authorityReportApi,
  dashboardApi,
  donationApi,
  feedbackApi,
  notificationApi,
  requestApi,
} from "../../api/services";
import useResource from "../../utils/useResource";
import { formatDate } from "../../utils/format";
import { requestStatuses, requestTypes } from "../../utils/residentRequests";
import { feedbackStatusLabel, feedbackTypeLabel } from "../../utils/reports";
import { formatPercent } from "../../utils/finance";
import {
  CHART,
  DashHeading,
  DonutChart,
  GroupedBarChart,
  Legend,
  LoadNotes,
  Section,
  StatTiles,
  currency,
  number,
  settle,
  vietnamNow,
} from "./DashboardKit";

const FEE_SERIES = [
  { key: "due", label: "Cần thu", color: CHART.tertiary },
  { key: "paid", label: "Đã thu", color: CHART.secondary },
  { key: "outstanding", label: "Chưa thu", color: CHART.warning },
];
const MILLION = 1e6;

/** Thống kê thu phí theo tháng → các cột cần thu / đã thu / chưa thu. */
export const feeSeries = (items = []) =>
  items.map((i) => {
    const due = Number(i.totalAmountDue) || 0;
    const paid = Number(i.totalAmountPaid) || 0;
    return { label: i.label, due, paid, outstanding: Math.max(due - paid, 0) };
  });

export const residencySegments = (byStatus = {}) => [
  { label: "Đang cư trú", value: byStatus.RESIDING, color: CHART.primary },
  {
    label: "Tạm trú",
    value: byStatus.TEMPORARY_RESIDENCE,
    color: CHART.secondary,
  },
  {
    label: "Tạm vắng",
    value: byStatus.TEMPORARILY_ABSENT,
    color: CHART.tertiary,
  },
];

const REQUEST_TABS = [
  ["latest", "Mới nhất"],
  ["open", "Chưa xử lý"],
  ["done", "Đã hoàn thành"],
];
const TAB_FILTERS = {
  latest: { request: "ALL", feedback: undefined },
  open: { request: "PENDING", feedback: ["NEW", "IN_PROGRESS"] },
  done: { request: "APPROVED", feedback: ["RESOLVED"] },
};

function toRows(requests = [], feedbacks = []) {
  return [
    ...requests.map((r) => ({
      key: `r-${r.id}`,
      to: `/duyet-de-nghi/${r.id}`,
      who: r.resident?.fullName || r.proposed?.person?.fullName || "—",
      apartment: r.household?.apartmentNo,
      kind: requestTypes[r.type] || r.type,
      status: requestStatuses[r.status] || r.status,
      open: r.status === "PENDING",
      date: r.submittedAt,
    })),
    ...feedbacks.map((f) => ({
      key: `f-${f.id}`,
      to: `/quan-ly-gop-y/${f.id}`,
      who: f.sender?.fullName || "—",
      apartment: f.sender?.household?.apartmentNo,
      kind: feedbackTypeLabel[f.feedbackType] || f.feedbackType,
      status: feedbackStatusLabel[f.status] || f.status,
      open: f.status === "NEW" || f.status === "IN_PROGRESS",
      date: f.createdAt,
    })),
  ]
    .sort((a, b) => String(b.date).localeCompare(String(a.date)))
    .slice(0, 6);
}

// refreshKey đổi khi người dùng bấm "Tải lại dashboard", để bảng này tải lại cùng các số liệu khác.
function RequestsPanel({ refreshKey }) {
  const [tab, setTab] = useState("latest");
  const { data, loading, error, reload } = useResource(
    async (signal) => {
      const filter = TAB_FILTERS[tab];
      const feedbackStatuses = filter.feedback || [undefined];
      const [requests, ...feedbacks] = await Promise.all([
        requestApi.list(
          { status: filter.request, page: 1, size: 6 },
          { signal },
        ),
        ...feedbackStatuses.map((status) =>
          feedbackApi.list({ status, page: 1, size: 6 }, { signal }),
        ),
      ]);
      return toRows(
        requests.content,
        feedbacks.flatMap((f) => f.content || []),
      );
    },
    [tab, refreshKey],
  );
  return (
    <Section
      title="Quản lý yêu cầu cư dân"
      subtitle="Đề nghị cư trú và góp ý, phản ánh của cư dân. Nhấn vào yêu cầu để xem chi tiết và cập nhật xử lý."
      className="dash-span-2"
      action={
        <div className="dash-tabs" role="tablist" aria-label="Lọc yêu cầu">
          {REQUEST_TABS.map(([value, label]) => (
            <button
              key={value}
              role="tab"
              aria-selected={tab === value}
              className={tab === value ? "dash-tab-active" : ""}
              onClick={() => setTab(value)}
            >
              {label}
            </button>
          ))}
        </div>
      }
    >
      <div className="dash-table-wrap">
        <table>
          <thead>
            <tr>
              <th>Người gửi</th>
              <th>Căn hộ</th>
              <th>Loại yêu cầu</th>
              <th>Ngày gửi</th>
              <th>Trạng thái</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {(data || []).map((row) => (
              <tr key={row.key}>
                <td>
                  <strong>{row.who}</strong>
                </td>
                <td>{row.apartment || "—"}</td>
                <td>{row.kind}</td>
                <td>{formatDate(row.date)}</td>
                <td>
                  <span
                    className={`dash-tag ${row.open ? "dash-tag-amber" : "dash-tag-green"}`}
                  >
                    {row.status}
                  </span>
                </td>
                <td>
                  <Link className="dash-review" to={row.to}>
                    {row.open ? "Xử lý" : "Xem"}
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {loading && <div className="dash-empty">Đang tải yêu cầu…</div>}
        {!loading && error && (
          <div className="dash-empty">
            Chưa tải được yêu cầu.{" "}
            <button className="dash-link-btn" onClick={reload}>
              Thử lại
            </button>
          </div>
        )}
        {!loading && !error && !data?.length && (
          <div className="dash-empty">Không có yêu cầu nào.</div>
        )}
      </div>
      <div className="dash-panel-actions">
        <Link to="/duyet-de-nghi">Tất cả đề nghị</Link>
        <Link to="/quan-ly-gop-y">Tất cả góp ý & đánh giá</Link>
      </div>
    </Section>
  );
}

export default function ManagerDashboard() {
  const { user } = useAuth();
  const now = vietnamNow();
  const { year, month } = now;
  const [refreshKey, setRefreshKey] = useState(0);
  const {
    data,
    loading,
    reload: reloadData,
  } = useResource(
    (signal) =>
      settle({
        apartments: apartmentApi.list({ page: 1, size: 1 }, { signal }),
        residency: authorityReportApi.dashboard({}, { signal }),
        pendingRequests: requestApi.list(
          { status: "PENDING", size: 1 },
          { signal },
        ),
        newFeedbacks: feedbackApi.list({ status: "NEW", size: 1 }, { signal }),
        progressFeedbacks: feedbackApi.list(
          { status: "IN_PROGRESS", size: 1 },
          { signal },
        ),
        overview: dashboardApi.feeOverview({ year, month }, { signal }),
        statistics: dashboardApi.feeStatistics(
          { granularity: "MONTH", year },
          { signal },
        ),
        notices: notificationApi.listBatches({ page: 1, size: 4 }, { signal }),
        maintenance: notificationApi.listBatches(
          { type: "MAINTENANCE", page: 1, size: 3 },
          { signal },
        ),
        campaigns: donationApi.list(
          { status: "OPEN", page: 1, size: 3 },
          {
            signal,
          },
        ),
      }),
    [user?.id, year, month],
  );
  const reload = () => {
    setRefreshKey((k) => k + 1);
    reloadData();
  };
  const kpi = data?.overview?.kpi;
  const residency = data?.residency;
  const pending = data?.pendingRequests?.totalElements;
  const newFeedback = data?.newFeedbacks?.totalElements;
  const waiting =
    pending != null && newFeedback != null ? pending + newFeedback : null;
  const inProgress = data?.progressFeedbacks?.totalElements;
  const totalUnpaid = data?.overview?.debtAging?.totalOutstanding;

  const tiles = [
    {
      label: "Tổng số căn hộ",
      value: number(data?.apartments?.totalElements),
      unit: "căn hộ",
      note: "Căn hộ trong chung cư",
      icon: KeyRound,
      to: "/can-ho",
    },
    {
      label: "Tổng số cư dân",
      value: number(residency?.totalResidents),
      unit: "cư dân",
      note: "Đang cư trú, tạm trú, tạm vắng",
      icon: UsersRound,
      to: "/nhan-khau",
    },
    {
      label: "Yêu cầu chờ xử lý",
      value: number(waiting),
      unit: "yêu cầu",
      note: `${number(pending)} đề nghị · ${number(newFeedback)} góp ý mới`,
      icon: Hourglass,
      to: "/duyet-de-nghi",
      tone: waiting ? "alert" : undefined,
    },
    {
      label: "Yêu cầu đang xử lý",
      value: number(inProgress),
      unit: "yêu cầu",
      note: "Góp ý, phản ánh đang giải quyết",
      icon: ClipboardList,
      to: "/quan-ly-gop-y",
    },
    {
      label: "Tổng phí chưa thu",
      value: currency(totalUnpaid),
      unit: "VNĐ",
      note: "Cư dân chưa thanh toán (mọi kỳ)",
      icon: CircleDollarSign,
      to: "/cong-no",
    },
    {
      label: "Tỷ lệ thu phí",
      value: kpi ? formatPercent(kpi.completionRate) : "—",
      note: `Đã thu trong tháng ${month}/${year}`,
      icon: Percent,
      to: "/tong-quan-thu-phi",
    },
  ];

  const todos = [
    {
      label: "Đề nghị cư trú chờ duyệt",
      count: pending,
      to: "/duyet-de-nghi",
    },
    {
      label: "Góp ý, phản ánh mới chưa tiếp nhận",
      count: newFeedback,
      to: "/quan-ly-gop-y",
    },
    {
      label: "Hộ còn nợ quá hạn tháng này",
      count: kpi?.overdueHouseholdsCount,
      to: "/cong-no",
    },
  ].filter((t) => t.count);

  return (
    <div className="dashboard" aria-busy={loading}>
      <DashHeading
        eyebrow="TỔNG QUAN VẬN HÀNH"
        title={`Xin chào, ${user?.fullName || user?.username}!`}
        description="Theo dõi toàn bộ hoạt động của chung cư: cư dân, yêu cầu, thu phí và thông báo."
        date={now.date}
        loading={loading}
        onReload={reload}
      >
        <Link className="dash-primary" to="/thong-bao-da-gui">
          <Bell size={16} />
          Gửi thông báo
        </Link>
      </DashHeading>
      <LoadNotes loading={loading} failed={data?.failed} onReload={reload} />
      <StatTiles tiles={tiles} loading={loading} columns={6} />

      <div className="dash-grid">
        <RequestsPanel refreshKey={refreshKey} />

        <Section
          title={`Thống kê thu phí theo tháng (${year})`}
          subtitle="Đơn vị: triệu VNĐ"
          action={<Legend series={FEE_SERIES} />}
        >
          <GroupedBarChart
            items={feeSeries(data?.statistics?.items?.slice(-6))}
            series={FEE_SERIES}
            scale={MILLION}
            ariaLabel="Biểu đồ cột số tiền cần thu, đã thu và chưa thu theo tháng, đơn vị triệu đồng"
            empty="Chưa có số liệu thu phí trong năm."
          />
          <Link className="dash-panel-bottom" to="/tong-quan-thu-phi">
            Tổng quan thu phí
            <ChevronRight size={15} />
          </Link>
        </Section>

        <Section
          title="Thống kê cư dân"
          subtitle="Theo tình trạng cư trú hiện tại"
        >
          <DonutChart
            segments={residencySegments(residency?.byResidencyStatus)}
            centerLabel="cư dân"
            ariaLabel="Biểu đồ tròn cơ cấu cư dân theo tình trạng cư trú"
            empty="Chưa có dữ liệu cư dân."
          />
          <Link className="dash-panel-bottom" to="/bao-cao-cu-tru">
            Báo cáo dân cư
            <ChevronRight size={15} />
          </Link>
        </Section>

        <Section
          title="Thông báo mới nhất"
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

        <Section
          title="Lịch hoạt động & công việc"
          subtitle="Bảo trì, sự kiện sắp diễn ra và việc cần BQT xử lý"
          action={<CalendarClock size={18} />}
        >
          <div className="dash-subhead">Những công việc cần xử lý</div>
          <div className="dash-notices">
            {todos.map((t) => (
              <Link to={t.to} className="dash-notice" key={t.label}>
                <span className="dash-notice-icon dash-icon-warning">
                  <ListTodo size={18} />
                </span>
                <div>
                  <strong>{t.label}</strong>
                </div>
                <span className="dash-tag dash-tag-amber">
                  {number(t.count)}
                </span>
              </Link>
            ))}
            {!todos.length && (
              <div className="dash-empty dash-empty-sm">
                <ClipboardCheck size={16} /> Không có việc tồn đọng.
              </div>
            )}
          </div>
          <div className="dash-subhead">Lịch bảo trì</div>
          <div className="dash-notices">
            {(data?.maintenance?.content || []).map((item) => (
              <Link
                to={`/thong-bao-da-gui/${item.batchId}`}
                className="dash-notice"
                key={item.batchId}
              >
                <span className="dash-notice-icon">
                  <Wrench size={18} />
                </span>
                <div>
                  <strong>{item.title}</strong>
                  <span>Thông báo ngày {formatDate(item.createdAt)}</span>
                </div>
                <ChevronRight size={15} />
              </Link>
            ))}
            {!data?.maintenance?.content?.length && (
              <div className="dash-empty dash-empty-sm">
                Chưa có thông báo bảo trì.
              </div>
            )}
          </div>
          <div className="dash-subhead">Sự kiện sắp diễn ra</div>
          <div className="dash-notices">
            {(data?.campaigns?.content || []).map((c) => (
              <Link to={`/van-dong/${c.id}`} className="dash-notice" key={c.id}>
                <span className="dash-notice-icon">
                  <HandHeart size={18} />
                </span>
                <div>
                  <strong>{c.title}</strong>
                  <span>
                    Đợt vận động · {formatDate(c.startDate)} –{" "}
                    {formatDate(c.endDate)}
                  </span>
                </div>
                <ChevronRight size={15} />
              </Link>
            ))}
            {!data?.campaigns?.content?.length && (
              <div className="dash-empty dash-empty-sm">
                Không có sự kiện đang mở.
              </div>
            )}
          </div>
        </Section>
      </div>
    </div>
  );
}
