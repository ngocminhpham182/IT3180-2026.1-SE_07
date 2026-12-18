import React from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { authorityApi } from "../api/services";
import {
  DataLine,
  EmptyState,
  LoadState,
  PageError,
  PageHeader,
  Panel,
  PillStatus,
} from "../components/UI";
import {
  formatDate,
  formatDateTime,
  genderLabel,
  residenceLabel,
} from "../utils/format";
import { movementLabels } from "../utils/supplement";
import useResource from "../utils/useResource";

/** US-07: Hồ sơ nhân khẩu và lịch sử biến động cư trú (chỉ đọc). */
export default function AuthorityResidentPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const {
    data: r,
    loading,
    error,
    reload,
  } = useResource((signal) => authorityApi.resident(id, { signal }), [id]);
  const back = (
    <div className="back-link">
      <button
        className="link-btn"
        onClick={() =>
          // Mở trực tiếp bằng đường dẫn thì không có lịch sử để quay lại.
          location.key === "default"
            ? navigate("/tra-cuu-cu-tru")
            : navigate(-1)
        }
      >
        ← Quay lại
      </button>
    </div>
  );
  if (error)
    return (
      <>
        {back}
        <PageError
          error={
            error.code === "NOT_FOUND"
              ? { message: "Nhân khẩu không tồn tại." }
              : error
          }
          retry={error.code === "NOT_FOUND" ? undefined : reload}
        />
      </>
    );
  if (loading || !r) return <LoadState />;
  const movements = [...(r.movements || [])].sort((a, b) =>
    String(b.effectiveDate || b.startDate || "").localeCompare(
      String(a.effectiveDate || a.startDate || ""),
    ),
  );
  return (
    <>
      {back}
      <PageHeader
        eyebrow="HỒ SƠ NHÂN KHẨU"
        title={r.fullName}
        description={
          r.household
            ? `Hộ ${r.household.householdCode} · Căn ${r.household.apartmentNo}`
            : "Chưa thuộc hộ nào"
        }
        actions={
          <PillStatus
            status={r.residencyStatus}
            label={residenceLabel[r.residencyStatus]}
          />
        }
      />
      <div className="two-col">
        <Panel title="Thông tin cá nhân">
          <dl className="data-list">
            <DataLine label="Họ và tên">{r.fullName}</DataLine>
            <DataLine label="Ngày sinh">{formatDate(r.dateOfBirth)}</DataLine>
            <DataLine label="Giới tính">{genderLabel[r.gender]}</DataLine>
            <DataLine label="CCCD/CMND">{r.identityNumber}</DataLine>
            <DataLine label="Điện thoại">{r.phone}</DataLine>
          </dl>
        </Panel>
        <Panel title="Thông tin cư trú">
          <dl className="data-list">
            <DataLine label="Hộ gia đình">
              {r.household ? (
                <Link
                  className="table-link"
                  to={`/tra-cuu-cu-tru/ho/${r.household.id}`}
                >
                  {r.household.householdCode} · Căn {r.household.apartmentNo}
                </Link>
              ) : null}
            </DataLine>
            <DataLine label="Quan hệ với chủ hộ">
              {r.isHead ? "Chủ hộ" : r.relationshipToHead}
            </DataLine>
            <DataLine label="Tình trạng cư trú">
              {residenceLabel[r.residencyStatus] || r.residencyStatus}
            </DataLine>
            <DataLine label="Hiệu lực đến">
              {r.statusUntil ? formatDate(r.statusUntil) : null}
            </DataLine>
          </dl>
        </Panel>
      </div>
      <Panel title={`Lịch sử biến động cư trú (${movements.length})`}>
        {!movements.length ? (
          <EmptyState
            title="Chưa có biến động"
            description="Nhân khẩu chưa có lịch sử biến động cư trú được ghi nhận."
          />
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Loại biến động</th>
                  <th>Ngày hiệu lực</th>
                  <th>Thời hạn</th>
                  <th>Ghi chú</th>
                  <th>Thời điểm ghi nhận</th>
                </tr>
              </thead>
              <tbody>
                {movements.map((m) => (
                  <tr key={m.id}>
                    <td>
                      <strong>
                        {movementLabels[m.movementType] || m.movementType}
                      </strong>
                    </td>
                    <td>{formatDate(m.effectiveDate || m.startDate)}</td>
                    <td>
                      {m.startDate || m.endDate
                        ? `${formatDate(m.startDate)} – ${m.endDate ? formatDate(m.endDate) : "chưa xác định"}`
                        : "—"}
                    </td>
                    <td>{m.note || "—"}</td>
                    <td>{formatDateTime(m.recordedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Panel>
    </>
  );
}
