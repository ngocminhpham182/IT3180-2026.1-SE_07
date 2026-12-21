import React, { useState } from "react";
import { useSearchParams } from "react-router-dom";
import { authorityReportApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import ExportButtons from "../components/ExportButtons";
import { StatGrid } from "../components/Finance";
import {
  Alert,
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
  StatusBadge,
  TextInput,
} from "../components/UI";
import { formatDate, genderLabel, residenceLabel } from "../utils/format";
import { vietnamToday } from "../utils/supplement";
import {
  movementTypeLabel,
  quickRange,
  residencyFilterOptions,
  validatePersonalAccess,
} from "../utils/reports";
import useResource from "../utils/useResource";

const TABS = [
  ["residence", "Cư trú"],
  ["movements", "Biến động nhân khẩu"],
  ["fireSafety", "PCCC"],
];
const FETCH = {
  residence: authorityReportApi.residence,
  movements: authorityReportApi.movements,
  fireSafety: authorityReportApi.fireSafety,
};
const EXPORT = {
  residence: authorityReportApi.exportResidence,
  movements: authorityReportApi.exportMovements,
  fireSafety: authorityReportApi.exportFireSafety,
};

const n = (v) => v ?? 0;
function columnsFor(tab, data) {
  const personal = data?.detailLevel === "PERSONAL";
  if (tab === "residence") {
    if (personal)
      return [
        ["Căn hộ", (r) => `${r.apartmentNo} · Tầng ${r.floor ?? "—"}`],
        ["Mã hộ", (r) => r.householdCode],
        ["Họ tên", (r) => (r.isHead ? `${r.fullName} (chủ hộ)` : r.fullName)],
        ["Ngày sinh", (r) => formatDate(r.dateOfBirth)],
        ["Giới tính", (r) => genderLabel[r.gender] || "—"],
        ["Số định danh", (r) => r.identityNumber || "—"],
        ["Quan hệ", (r) => r.relationshipToHead || "—"],
        [
          "Tình trạng cư trú",
          (r) => residenceLabel[r.residencyStatus] || r.residencyStatus,
        ],
        ["Đến hết", (r) => formatDate(r.statusUntil)],
      ];
    if (data?.groupBy === "FLOOR")
      return [
        ["Tầng", (r) => r.floor ?? "—"],
        ["Số hộ", (r) => n(r.householdCount), true],
        ["Số người cư trú", (r) => n(r.totalResidents), true],
        ["Đang cư trú", (r) => n(r.residingCount), true],
        ["Tạm trú", (r) => n(r.temporaryResidentCount), true],
        ["Tạm vắng", (r) => n(r.temporarilyAbsentCount), true],
      ];
    return [
      ["Mã hộ", (r) => r.householdCode],
      ["Căn hộ", (r) => r.apartmentNo],
      ["Tầng", (r) => r.floor ?? "—"],
      ["Số người cư trú", (r) => n(r.totalResidents), true],
      ["Đang cư trú", (r) => n(r.residingCount), true],
      ["Tạm trú", (r) => n(r.temporaryResidentCount), true],
      ["Tạm vắng", (r) => n(r.temporarilyAbsentCount), true],
    ];
  }
  if (tab === "movements") {
    if (personal)
      return [
        ["Ngày hiệu lực", (r) => formatDate(r.effectiveDate)],
        ["Loại", (r) => movementTypeLabel[r.movementType] || r.movementType],
        ["Họ tên", (r) => r.resident?.fullName || "—"],
        ["Ngày sinh", (r) => formatDate(r.resident?.dateOfBirth)],
        ["Số định danh", (r) => r.resident?.identityNumber || "—"],
        [
          "Hộ / căn hộ",
          (r) =>
            r.household
              ? `${r.household.householdCode} · ${r.household.apartmentNo}`
              : "—",
        ],
        [
          "Thời gian",
          (r) =>
            r.startDate
              ? `${formatDate(r.startDate)} – ${formatDate(r.endDate)}`
              : "—",
        ],
        ["Ghi chú", (r) => r.note || "—"],
      ];
    return [
      ["Tháng", (r) => r.month],
      ["Tầng", (r) => r.floor ?? "—"],
      ["Chuyển đến", (r) => n(r.moveInCount), true],
      ["Chuyển đi", (r) => n(r.moveOutCount), true],
      ["Tạm trú", (r) => n(r.temporaryResidenceCount), true],
      ["Tạm vắng", (r) => n(r.temporaryAbsenceCount), true],
      ["Khác", (r) => n(r.otherCount), true],
    ];
  }
  return [
    ["Tầng", (r) => r.floor ?? "—"],
    ["Căn hộ", (r) => r.apartmentNo],
    ["Mã hộ", (r) => r.householdCode],
    ...(personal
      ? [
          ["Chủ hộ", (r) => r.headFullName || "—"],
          ["SĐT liên hệ", (r) => r.contactPhone || "—"],
        ]
      : []),
    ["Đăng ký", (r) => n(r.registeredCount), true],
    ["Có mặt", (r) => n(r.presentCount), true],
    ["Tạm vắng", (r) => n(r.temporarilyAbsentCount), true],
    ["Người cao tuổi", (r) => n(r.elderlyCount), true],
    ["Trẻ em", (r) => n(r.childrenCount), true],
  ];
}

function summaryItems(tab, s = {}) {
  if (tab === "residence") {
    const by = s.byResidencyStatus || {};
    return [
      { label: "Số hộ", value: n(s.totalHouseholds) },
      { label: "Tổng số người cư trú", value: n(s.totalResidents) },
      { label: "Đang cư trú", value: n(by.RESIDING), tone: "green" },
      {
        label: "Tạm trú / Tạm vắng",
        value: `${n(by.TEMPORARY_RESIDENCE)} / ${n(by.TEMPORARILY_ABSENT)}`,
        tone: "amber",
      },
    ];
  }
  if (tab === "movements") {
    const by = s.byMovementType || {};
    return [
      { label: "Tổng lượt biến động", value: n(s.totalMovements) },
      { label: "Chuyển đến", value: n(by.MOVE_IN), tone: "green" },
      { label: "Chuyển đi", value: n(by.MOVE_OUT), tone: "red" },
      {
        label: "Tạm trú / Tạm vắng",
        value: `${n(by.TEMPORARY_RESIDENCE)} / ${n(by.TEMPORARY_ABSENCE)}`,
        tone: "amber",
      },
    ];
  }
  return [
    {
      label: "Căn hộ có người ở",
      value: n(s.occupiedApartments),
      note: `${n(s.totalFloors)} tầng`,
    },
    {
      label: "Số người có mặt",
      value: n(s.totalPresent),
      tone: "green",
      note: `${n(s.totalRegistered)} người đăng ký`,
    },
    { label: "Người cao tuổi", value: n(s.elderlyCount), tone: "amber" },
    { label: "Trẻ em", value: n(s.childrenCount), tone: "amber" },
  ];
}

function PersonalDialog({ needReference, initial, onClose, onConfirm }) {
  const [form, setForm] = useState(initial);
  const [errors, setErrors] = useState({});
  function submit(e) {
    e.preventDefault();
    const v = validatePersonalAccess(form, needReference);
    setErrors(v);
    if (Object.keys(v).length) return;
    onConfirm({
      purpose: form.purpose.trim(),
      requestReference: form.requestReference.trim(),
    });
  }
  return (
    <Modal
      title="Xem báo cáo chi tiết thông tin cá nhân"
      onClose={onClose}
      maxWidth={560}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose}>
            Hủy
          </button>
          <SaveButton form="personal-form">Xác nhận xem chi tiết</SaveButton>
        </>
      }
    >
      <form id="personal-form" onSubmit={submit} noValidate>
        <p className="confirm-text">
          Báo cáo chi tiết chứa dữ liệu cá nhân của cư dân. Mỗi lần xem hoặc
          xuất đều được ghi nhật ký truy cập kèm mục đích sử dụng.
        </p>
        <Field
          label="Mục đích sử dụng dữ liệu"
          name="purpose"
          required
          error={errors.purpose}
        >
          <TextInput
            name="purpose"
            maxLength={255}
            value={form.purpose}
            onChange={(e) => setForm({ ...form, purpose: e.target.value })}
          />
        </Field>
        <Field
          label="Số văn bản yêu cầu của cơ quan có thẩm quyền"
          name="requestReference"
          required={needReference}
          error={errors.requestReference}
        >
          <TextInput
            name="requestReference"
            maxLength={100}
            value={form.requestReference}
            onChange={(e) =>
              setForm({ ...form, requestReference: e.target.value })
            }
          />
        </Field>
      </form>
    </Modal>
  );
}

function ReportTab({ tab, needReference }) {
  const today = vietnamToday();
  const [filters, setFilters] = useState({
    asOfDate: today,
    floor: "",
    householdId: "",
    groupBy: "HOUSEHOLD",
    residencyStatus: "ALL",
    ...quickRange("THIS_MONTH", today),
    movementType: "",
    elderlyAgeFrom: "60",
    childAgeUnder: "6",
  });
  // Mức chi tiết: SUMMARY mặc định; PERSONAL chỉ bật sau khi khai báo mục đích (AC4).
  const [access, setAccess] = useState(null);
  const [dialog, setDialog] = useState(false);
  const [page, setPage] = useState(1);
  const set = (k, v) => {
    setFilters((f) => ({ ...f, [k]: v }));
    setPage(1);
  };
  const rangeError =
    tab === "movements" &&
    (!filters.fromDate || !filters.toDate
      ? "Vui lòng chọn khoảng thời gian"
      : filters.fromDate > filters.toDate
        ? "Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc"
        : "");
  const asOfError =
    tab !== "movements" && filters.asOfDate > today
      ? "Ngày báo cáo không được ở tương lai"
      : "";
  const base = {
    floor: filters.floor,
    householdId: filters.householdId,
    detailLevel: access ? "PERSONAL" : "SUMMARY",
    purpose: access?.purpose,
    requestReference: access?.requestReference,
    ...(tab === "movements"
      ? {
          fromDate: filters.fromDate,
          toDate: filters.toDate,
          movementType: filters.movementType,
        }
      : { asOfDate: filters.asOfDate }),
    ...(tab === "residence"
      ? {
          groupBy: filters.groupBy,
          residencyStatus:
            filters.residencyStatus === "ALL"
              ? undefined
              : filters.residencyStatus,
        }
      : {}),
    ...(tab === "fireSafety"
      ? {
          elderlyAgeFrom: filters.elderlyAgeFrom,
          childAgeUnder: filters.childAgeUnder,
        }
      : {}),
  };
  const valid = !rangeError && !asOfError;
  const { data, loading, error, reload } = useResource(
    (signal) => FETCH[tab]({ ...base, page, size: 20 }, { signal }),
    [tab, JSON.stringify(base), page],
    { enabled: valid, delay: 300 },
  );
  const columns = columnsFor(tab, data);
  const rows = data?.rows?.content || [];
  const notFound = error?.code === "NOT_FOUND";
  const ready = valid && Boolean(data) && !loading && !error;
  return (
    <>
      <section className="panel">
        <div className="filter-bar">
          {tab === "movements" ? (
            <>
              <label className="checkline">
                Từ ngày
                <input
                  type="date"
                  aria-label="Từ ngày"
                  value={filters.fromDate}
                  onChange={(e) => set("fromDate", e.target.value)}
                />
              </label>
              <label className="checkline">
                Đến ngày
                <input
                  type="date"
                  aria-label="Đến ngày"
                  value={filters.toDate}
                  onChange={(e) => set("toDate", e.target.value)}
                />
              </label>
              <select
                aria-label="Loại biến động"
                value={filters.movementType}
                onChange={(e) => set("movementType", e.target.value)}
              >
                <option value="">Tất cả loại biến động</option>
                {Object.entries(movementTypeLabel).map(([v, l]) => (
                  <option key={v} value={v}>
                    {l}
                  </option>
                ))}
              </select>
            </>
          ) : (
            <label className="checkline">
              Tính đến ngày
              <input
                type="date"
                aria-label="Tính đến ngày"
                max={today}
                value={filters.asOfDate}
                onChange={(e) => set("asOfDate", e.target.value)}
              />
            </label>
          )}
          {tab === "residence" && (
            <>
              <select
                aria-label="Nhóm theo"
                value={filters.groupBy}
                disabled={Boolean(access)}
                onChange={(e) => set("groupBy", e.target.value)}
              >
                <option value="HOUSEHOLD">Theo hộ</option>
                <option value="FLOOR">Theo tầng</option>
              </select>
              <select
                aria-label="Tình trạng cư trú"
                value={filters.residencyStatus}
                onChange={(e) => set("residencyStatus", e.target.value)}
              >
                {residencyFilterOptions.map(([v, l]) => (
                  <option key={v} value={v}>
                    {l}
                  </option>
                ))}
              </select>
            </>
          )}
          <input
            type="number"
            aria-label="Tầng"
            placeholder="Tầng"
            value={filters.floor}
            onChange={(e) => set("floor", e.target.value)}
          />
          <input
            type="number"
            min="1"
            aria-label="ID hộ"
            placeholder="ID hộ"
            value={filters.householdId}
            onChange={(e) => set("householdId", e.target.value)}
          />
          {tab === "fireSafety" && (
            <>
              <label className="checkline">
                Cao tuổi từ
                <input
                  type="number"
                  min="0"
                  aria-label="Tuổi người cao tuổi từ"
                  value={filters.elderlyAgeFrom}
                  onChange={(e) => set("elderlyAgeFrom", e.target.value)}
                />
              </label>
              <label className="checkline">
                Trẻ em dưới
                <input
                  type="number"
                  min="0"
                  aria-label="Tuổi trẻ em dưới"
                  value={filters.childAgeUnder}
                  onChange={(e) => set("childAgeUnder", e.target.value)}
                />
              </label>
            </>
          )}
        </div>
        <div className="filter-bar">
          <div className="tabs" role="tablist" aria-label="Mức chi tiết">
            <button
              role="tab"
              aria-selected={!access}
              className={!access ? "tab-active" : ""}
              onClick={() => {
                setAccess(null);
                setPage(1);
              }}
            >
              Tổng hợp
            </button>
            <button
              role="tab"
              aria-selected={Boolean(access)}
              className={access ? "tab-active" : ""}
              onClick={() => setDialog(true)}
            >
              Chi tiết cá nhân
            </button>
          </div>
          {access ? (
            <StatusBadge tone="red">
              Dữ liệu cá nhân
              {data?.accessLogId != null &&
                ` · Mã nhật ký #${data.accessLogId}`}
            </StatusBadge>
          ) : (
            <span className="cell-note">
              Báo cáo tổng hợp không chứa thông tin cá nhân.
            </span>
          )}
          <div className="push-right">
            <ExportButtons
              small
              disabled={!ready}
              title="Chưa có báo cáo để xuất"
              onExport={(format) => EXPORT[tab]({ ...base, format })}
            />
          </div>
        </div>
        {(rangeError || asOfError) && <Alert>{rangeError || asOfError}</Alert>}
      </section>
      {!valid ? null : notFound ? (
        <EmptyState
          title="Không có dữ liệu"
          description={
            error.message || "Không có dữ liệu cư trú cho hộ/tầng đã chọn."
          }
        />
      ) : error ? (
        <PageError error={error} retry={reload} />
      ) : loading || !data ? (
        <LoadState />
      ) : (
        <Panel title={data.reportTitle || "Báo cáo"}>
          <StatGrid columns={4} items={summaryItems(tab, data.summary)} />
          {tab === "fireSafety" && data.summary?.byFloor?.length > 0 && (
            <div className="table-scroll">
              <table>
                <thead>
                  <tr>
                    <th>Tầng</th>
                    <th className="num">Căn hộ có người</th>
                    <th className="num">Có mặt</th>
                    <th className="num">Người cao tuổi</th>
                    <th className="num">Trẻ em</th>
                  </tr>
                </thead>
                <tbody>
                  {data.summary.byFloor.map((f) => (
                    <tr key={String(f.floor)}>
                      <td>{f.floor ?? "—"}</td>
                      <td className="num">{n(f.occupiedApartments)}</td>
                      <td className="num">{n(f.presentCount)}</td>
                      <td className="num">{n(f.elderlyCount)}</td>
                      <td className="num">{n(f.childrenCount)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          {!rows.length ? (
            <EmptyState
              title="Không có dữ liệu cư trú"
              description="Không có bản ghi nào phù hợp với điều kiện đã chọn."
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
                      <tr key={i}>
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
          {access && (
            <HelpText>
              Tài liệu chứa dữ liệu cá nhân – chỉ sử dụng đúng mục đích đã khai
              báo: “{access.purpose}”.
            </HelpText>
          )}
        </Panel>
      )}
      {dialog && (
        <PersonalDialog
          needReference={needReference}
          initial={access || { purpose: "", requestReference: "" }}
          onClose={() => setDialog(false)}
          onConfirm={(value) => {
            setAccess(value);
            setPage(1);
            setDialog(false);
          }}
        />
      )}
    </>
  );
}

/** US-37: báo cáo dân cư phục vụ quản lý cư trú, PCCC (Cơ quan chức năng, BQT). */
export default function ResidenceReportPage() {
  const { hasRole } = useAuth();
  // Tab nằm trên URL (?tab=movements) để mục "Biến động dân cư" ở sidebar mở thẳng tab này.
  const [params, setParams] = useSearchParams();
  const tab = TABS.some(([value]) => value === params.get("tab"))
    ? params.get("tab")
    : "residence";
  const setTab = (value) =>
    setParams(value === "residence" ? {} : { tab: value }, { replace: true });
  // BQT phải khai báo số văn bản yêu cầu; cơ quan chức năng thì tùy chọn.
  const needReference = !hasRole("AUTHORITY");
  return (
    <>
      <PageHeader
        title="Báo cáo dân cư"
        description="Số người cư trú và tình trạng cư trú theo hộ, tầng phục vụ quản lý cư trú và phòng cháy chữa cháy. Chỉ đọc."
      />
      <div className="tabs" role="tablist" aria-label="Loại báo cáo">
        {TABS.map(([value, label]) => (
          <button
            key={value}
            role="tab"
            aria-selected={tab === value}
            className={tab === value ? "tab-active" : ""}
            onClick={() => setTab(value)}
          >
            {label}
          </button>
        ))}
      </div>
      <ReportTab key={tab} tab={tab} needReference={needReference} />
    </>
  );
}
