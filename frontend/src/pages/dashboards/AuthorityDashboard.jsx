import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  Building2,
  ChevronRight,
  Home,
  PlaneTakeoff,
  Search,
  UserCheck,
  UsersRound,
} from "lucide-react";
import { useAuth } from "../../auth/AuthContext";
import { authorityReportApi } from "../../api/services";
import useResource from "../../utils/useResource";
import { formatDate, formatDateTime } from "../../utils/format";
import { movementTypeLabel } from "../../utils/reports";
import {
  CHART,
  DashHeading,
  DonutChart,
  GroupedBarChart,
  Legend,
  LoadNotes,
  Section,
  StatTiles,
  number,
  vietnamNow,
} from "./DashboardKit";
import { residencySegments } from "./ManagerDashboard";

const TREND_SERIES = [
  { key: "newResidents", label: "Đăng ký mới", color: CHART.primary },
  { key: "movedOut", label: "Chuyển đi", color: CHART.warning },
  {
    key: "statusChanges",
    label: "Thay đổi trạng thái cư trú",
    color: CHART.tertiary,
  },
];
const LOOKUP_TYPES = [
  ["FULL_NAME", "Họ tên"],
  ["IDENTITY_NUMBER", "Số CCCD"],
  ["APARTMENT_NO", "Mã căn hộ"],
  ["HOUSEHOLD_CODE", "Mã hộ gia đình"],
];

function QuickLookup() {
  const navigate = useNavigate();
  const [type, setType] = useState("FULL_NAME");
  const [keyword, setKeyword] = useState("");
  const submit = (e) => {
    e.preventDefault();
    const q = keyword.trim();
    if (!q) return;
    navigate(
      `/tra-cuu-cu-tru?${new URLSearchParams({ q, loai: type }).toString()}`,
    );
  };
  return (
    <Section
      title="Tra cứu nhanh"
      subtitle="Kết quả giới hạn theo phạm vi quản lý và quyền truy cập được cấp"
      action={<Search size={18} />}
    >
      <form className="dash-lookup" onSubmit={submit} role="search">
        <div
          className="dash-lookup-types"
          role="radiogroup"
          aria-label="Tra cứu theo"
        >
          {LOOKUP_TYPES.map(([value, label]) => (
            <label
              key={value}
              className={
                type === value ? "dash-chip dash-chip-active" : "dash-chip"
              }
            >
              <input
                type="radio"
                name="lookup-type"
                value={value}
                checked={type === value}
                onChange={() => setType(value)}
              />
              {label}
            </label>
          ))}
        </div>
        <div className="dash-lookup-row">
          <input
            aria-label="Từ khóa tra cứu"
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            placeholder={`Nhập ${LOOKUP_TYPES.find(([v]) => v === type)[1].toLowerCase()}…`}
          />
          <button
            type="submit"
            className="dash-primary"
            disabled={!keyword.trim()}
          >
            <Search size={15} />
            Tra cứu
          </button>
        </div>
      </form>
    </Section>
  );
}

export default function AuthorityDashboard() {
  const { user } = useAuth();
  const now = vietnamNow();
  const [granularity, setGranularity] = useState("MONTH");
  const { data, loading, error, reload } = useResource(
    (signal) => authorityReportApi.dashboard({ granularity }, { signal }),
    [user?.id, granularity],
  );
  const status = data?.byResidencyStatus || {};
  const tiles = [
    {
      label: "Tổng số cư dân",
      value: number(data?.totalResidents),
      unit: "cư dân",
      note: "Đang được quản lý",
      icon: UsersRound,
      to: "/bao-cao-cu-tru",
    },
    {
      label: "Số hộ gia đình",
      value: number(data?.totalHouseholds),
      unit: "hộ",
      note: "Hộ đang hoạt động",
      icon: Building2,
      to: "/bao-cao-cu-tru",
    },
    {
      label: "Đang cư trú",
      value: number(status.RESIDING),
      unit: "người",
      note: "Trạng thái đang cư trú",
      icon: Home,
      to: "/bao-cao-cu-tru",
    },
    {
      label: "Tạm trú",
      value: number(status.TEMPORARY_RESIDENCE),
      unit: "người",
      note: "Trạng thái tạm trú",
      icon: UserCheck,
      to: "/bao-cao-cu-tru",
    },
    {
      label: "Tạm vắng",
      value: number(status.TEMPORARILY_ABSENT),
      unit: "người",
      note: "Trạng thái tạm vắng",
      icon: PlaneTakeoff,
      to: "/bao-cao-cu-tru",
    },
  ];
  const recent = data?.recentMovements || [];

  return (
    <div className="dashboard" aria-busy={loading}>
      <DashHeading
        eyebrow="QUẢN LÝ CƯ TRÚ"
        title={`Xin chào, ${user?.fullName || user?.username}!`}
        description={
          data?.generatedAt
            ? `Số liệu tính tại thời điểm truy cập: ${formatDateTime(data.generatedAt)}.`
            : "Số liệu tính tại thời điểm truy cập."
        }
        date={now.date}
        loading={loading}
        onReload={reload}
      >
        <Link className="dash-primary" to="/bao-cao-cu-tru">
          Báo cáo dân cư
        </Link>
      </DashHeading>
      <LoadNotes
        loading={loading}
        failed={error ? ["dashboard"] : []}
        onReload={reload}
      />
      <StatTiles tiles={tiles} loading={loading} columns={5} />

      <div className="dash-grid">
        <Section
          title="Biến động dân cư theo thời gian"
          subtitle={
            granularity === "MONTH" ? "6 tháng gần nhất" : "4 quý gần nhất"
          }
          action={
            <div
              className="dash-tabs"
              role="tablist"
              aria-label="Khoảng thời gian"
            >
              {[
                ["MONTH", "Theo tháng"],
                ["QUARTER", "Theo quý"],
              ].map(([value, label]) => (
                <button
                  key={value}
                  role="tab"
                  aria-selected={granularity === value}
                  className={granularity === value ? "dash-tab-active" : ""}
                  onClick={() => setGranularity(value)}
                >
                  {label}
                </button>
              ))}
            </div>
          }
        >
          <div className="dash-legend-row">
            <Legend series={TREND_SERIES} />
          </div>
          <GroupedBarChart
            items={data?.trend || []}
            series={TREND_SERIES}
            ariaLabel="Biểu đồ cột số cư dân đăng ký mới, chuyển đi và thay đổi trạng thái cư trú"
            empty="Không có biến động dân cư trong khoảng thời gian này."
          />
        </Section>

        <Section
          title="Cơ cấu tình trạng cư trú"
          subtitle="Tỷ lệ đang cư trú, tạm trú, tạm vắng"
        >
          <DonutChart
            segments={residencySegments(status)}
            centerLabel="cư dân"
            ariaLabel="Biểu đồ tròn cơ cấu tình trạng cư trú"
            empty="Chưa có dữ liệu cư trú."
          />
        </Section>

        <Section
          title="Biến động dân cư gần đây"
          subtitle="Nhấn vào từng dòng để xem chi tiết hồ sơ"
          action={
            <Link className="dash-text-link" to="/bao-cao-cu-tru?tab=movements">
              Xem tất cả
              <ChevronRight size={14} />
            </Link>
          }
        >
          <div className="dash-table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Cư dân</th>
                  <th>Căn hộ</th>
                  <th>Nội dung thay đổi</th>
                  <th>Thời gian</th>
                </tr>
              </thead>
              <tbody>
                {recent.map((m) => (
                  <tr key={m.movementId} className="dash-row-link">
                    <td>
                      <Link to={`/tra-cuu-cu-tru/nhan-khau/${m.residentId}`}>
                        <strong>{m.fullName}</strong>
                      </Link>
                    </td>
                    <td>{m.apartmentNo || m.householdCode || "—"}</td>
                    <td>
                      {movementTypeLabel[m.movementType] || m.movementType}
                    </td>
                    <td>{formatDate(m.effectiveDate)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            {!recent.length && (
              <div className="dash-empty">
                {data ? "Chưa có biến động dân cư." : "Chưa có dữ liệu."}
              </div>
            )}
          </div>
        </Section>

        <QuickLookup />
      </div>
    </div>
  );
}
