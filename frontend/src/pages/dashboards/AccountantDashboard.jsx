import React from "react";
import { Link } from "react-router-dom";
import {
  AlarmClock,
  ArrowRightLeft,
  ChevronRight,
  CircleDollarSign,
  FileBarChart,
  HandCoins,
  ListChecks,
  Receipt,
  Search,
  Wallet,
} from "lucide-react";
import { useAuth } from "../../auth/AuthContext";
import { dashboardApi, paymentApi } from "../../api/services";
import useResource from "../../utils/useResource";
import { formatDate } from "../../utils/format";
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
  money,
  number,
  settle,
  vietnamNow,
} from "./DashboardKit";
import { feeSeries } from "./ManagerDashboard";

const FEE_SERIES = [
  { key: "due", label: "Phải thu", color: CHART.tertiary },
  { key: "paid", label: "Đã thu", color: CHART.secondary },
  { key: "outstanding", label: "Chưa thu", color: CHART.warning },
];
const CATEGORY_COLORS = [
  CHART.primary,
  CHART.secondary,
  CHART.tertiary,
  CHART.warning,
  CHART.success,
  CHART.muted,
];

/** Tổng nợ đã quá hạn = mọi nhóm tuổi nợ trừ nhóm "chưa đến hạn". */
export const overdueTotal = (aging) =>
  aging?.buckets
    ? aging.buckets
        .filter((b) => b.bucket !== "NOT_DUE")
        .reduce((sum, b) => sum + (Number(b.amount) || 0), 0)
    : null;

/** Cơ cấu khoản thu theo loại phí; quá 5 loại thì gộp phần còn lại thành "Phí khác". */
export function feeStructure(byFeeCategory = []) {
  const rows = byFeeCategory
    .map((c) => ({ label: c.feeCategoryName, value: Number(c.totalDue) || 0 }))
    .filter((c) => c.value > 0)
    .sort((a, b) => b.value - a.value);
  const head = rows.slice(0, 5);
  const rest = rows.slice(5).reduce((sum, c) => sum + c.value, 0);
  if (rest > 0) head.push({ label: "Phí khác", value: rest });
  return head.map((c, i) => ({ ...c, color: CATEGORY_COLORS[i] }));
}

const QUICK_ACTIONS = [
  { to: "/thu-tien", label: "Ghi nhận thanh toán", icon: HandCoins },
  { to: "/khoan-thu", label: "Tra cứu khoản phí", icon: Search },
  { to: "/cong-no", label: "Xem danh sách công nợ", icon: ListChecks },
  { to: "/bao-cao-thu-phi", label: "Xuất báo cáo thu phí", icon: FileBarChart },
];

export default function AccountantDashboard() {
  const { user } = useAuth();
  const now = vietnamNow();
  const { year, month } = now;
  const { data, loading, reload } = useResource(
    (signal) =>
      settle({
        overview: dashboardApi.feeOverview({ year, month }, { signal }),
        statistics: dashboardApi.feeStatistics(
          { granularity: "MONTH", year },
          { signal },
        ),
        receipts: paymentApi.receipts({ page: 1, size: 6 }, { signal }),
        debtors: dashboardApi.topDebtors({ limit: 6 }, { signal }),
      }),
    [user?.id, year, month],
  );
  const kpi = data?.overview?.kpi;
  const overdue = overdueTotal(data?.overview?.debtAging);
  const tiles = [
    {
      label: "Tổng phí phải thu",
      value: currency(kpi?.totalAmountDue),
      unit: "VNĐ",
      note: `Trong tháng ${month}/${year}`,
      icon: Receipt,
      to: "/tong-quan-thu-phi",
    },
    {
      label: "Đã thu",
      value: currency(kpi?.totalAmountPaid),
      unit: "VNĐ",
      note: kpi ? `Đạt ${number(kpi.completionRate)}%` : "Tổng số tiền đã thu",
      icon: CircleDollarSign,
      to: "/phieu-thu",
    },
    {
      label: "Chưa thu",
      value: currency(kpi?.totalOutstandingAmount),
      unit: "VNĐ",
      note: "Còn phải thu trong tháng",
      icon: Wallet,
      to: "/cong-no",
    },
    {
      label: "Công nợ quá hạn",
      value: currency(overdue),
      unit: "VNĐ",
      note: "Đã quá hạn thanh toán (mọi kỳ)",
      icon: AlarmClock,
      to: "/cong-no",
      tone: overdue ? "alert" : undefined,
    },
    {
      label: "Giao dịch trong tháng",
      value: number(data?.overview?.collectionsThisMonth?.receiptCount),
      unit: "giao dịch",
      note: "Phiếu thu đã ghi nhận",
      icon: ArrowRightLeft,
      to: "/phieu-thu",
    },
  ];
  const debtors = data?.debtors || [];

  return (
    <div className="dashboard" aria-busy={loading}>
      <DashHeading
        eyebrow="DASHBOARD TÀI CHÍNH"
        title={`Xin chào, ${user?.fullName || user?.username}!`}
        description="Theo dõi thu phí, ghi nhận thanh toán và công nợ của chung cư."
        date={now.date}
        loading={loading}
        onReload={reload}
      >
        <Link className="dash-primary" to="/thu-tien">
          <HandCoins size={16} />
          Lập phiếu thu
        </Link>
      </DashHeading>
      <LoadNotes loading={loading} failed={data?.failed} onReload={reload} />
      <StatTiles tiles={tiles} loading={loading} columns={5} />

      <nav className="dash-quick" aria-label="Thao tác nhanh">
        {QUICK_ACTIONS.map(({ to, label, icon: Icon }) => (
          <Link key={to} to={to}>
            <Icon size={17} />
            {label}
          </Link>
        ))}
      </nav>

      <div className="dash-grid">
        <Section
          title="Danh sách công nợ cần chú ý"
          subtitle="Các căn hộ còn nợ phí bắt buộc, nợ nhiều nhất trước"
          className="dash-span-2"
          action={
            <Link className="dash-text-link" to="/cong-no">
              Xem tất cả
              <ChevronRight size={14} />
            </Link>
          }
        >
          <div className="dash-table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Căn hộ</th>
                  <th>Chủ hộ</th>
                  <th>Số tiền còn nợ</th>
                  <th>Kỳ quá hạn</th>
                  <th>Thời gian quá hạn</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {debtors.map((d) => (
                  <tr key={d.householdId}>
                    <td>
                      <strong>{d.apartmentNo || d.householdCode}</strong>
                    </td>
                    <td>{d.headFullName || "—"}</td>
                    <td>
                      <strong>{money(d.totalOutstanding)}</strong>
                    </td>
                    <td>{number(d.overduePeriodsCount)}</td>
                    <td>
                      {Number(d.maxOverdueDays) > 0 ? (
                        <span className="dash-tag dash-tag-red">
                          {number(d.maxOverdueDays)} ngày
                        </span>
                      ) : (
                        <span className="dash-tag dash-tag-muted">
                          Chưa đến hạn
                        </span>
                      )}
                    </td>
                    <td>
                      <Link
                        className="dash-review"
                        to={`/ho-gia-dinh/${d.householdId}`}
                      >
                        Hồ sơ thanh toán
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {!debtors.length && (
              <div className="dash-empty">
                {data?.debtors
                  ? "Không có căn hộ nào còn nợ."
                  : "Chưa có dữ liệu công nợ."}
              </div>
            )}
          </div>
        </Section>

        <Section
          title="Danh sách giao dịch gần đây"
          subtitle="Phiếu thu mới ghi nhận"
          className="dash-span-2"
          action={
            <Link className="dash-text-link" to="/phieu-thu">
              Xem tất cả
              <ChevronRight size={14} />
            </Link>
          }
        >
          <div className="dash-table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã giao dịch</th>
                  <th>Căn hộ</th>
                  <th>Số tiền</th>
                  <th>Ngày thanh toán</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {(data?.receipts?.content || []).map((r) => (
                  <tr key={r.receiptId || r.id}>
                    <td>
                      <Link to={`/phieu-thu/${r.receiptId || r.id}`}>
                        <strong>{r.receiptCode}</strong>
                      </Link>
                    </td>
                    <td>{r.household?.apartmentNo || "—"}</td>
                    <td>{money(r.totalAmount)}</td>
                    <td>{formatDate(r.paymentDate)}</td>
                    <td>
                      {/* Phiếu thu chỉ được lập khi đã nhận tiền nên luôn là giao dịch thành công. */}
                      <span className="dash-tag dash-tag-green">
                        Thành công
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            {!data?.receipts?.content?.length && (
              <div className="dash-empty">
                {data?.receipts
                  ? "Chưa có giao dịch."
                  : "Chưa có dữ liệu giao dịch."}
              </div>
            )}
          </div>
        </Section>

        <Section
          title={`Tình hình thu phí (${year})`}
          subtitle="Đơn vị: triệu VNĐ"
          action={<Legend series={FEE_SERIES} />}
        >
          <GroupedBarChart
            items={feeSeries(data?.statistics?.items?.slice(-6))}
            series={FEE_SERIES}
            scale={1e6}
            ariaLabel="Biểu đồ cột số tiền phải thu, đã thu và chưa thu theo tháng, đơn vị triệu đồng"
            empty="Chưa có số liệu thu phí trong năm."
          />
        </Section>

        <Section
          title="Cơ cấu các khoản thu"
          subtitle={`Tỷ trọng theo loại phí · Tháng ${month}/${year}`}
        >
          <DonutChart
            segments={feeStructure(data?.overview?.byFeeCategory)}
            centerValue={currency(kpi?.totalAmountDue)}
            centerLabel="VNĐ phải thu"
            format={money}
            ariaLabel="Biểu đồ tròn tỷ trọng các khoản thu theo loại phí"
            empty="Chưa có khoản thu trong tháng."
          />
        </Section>
      </div>
    </div>
  );
}
