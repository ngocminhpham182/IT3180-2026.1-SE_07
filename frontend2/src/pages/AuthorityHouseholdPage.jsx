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
  StatusBadge,
} from "../components/UI";
import {
  formatArea,
  formatDate,
  genderLabel,
  householdLabel,
  residenceLabel,
} from "../utils/format";
import useResource from "../utils/useResource";

/** US-07: Hồ sơ xác thực một hộ gia đình (chỉ đọc). */
export default function AuthorityHouseholdPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const {
    data: h,
    loading,
    error,
    reload,
  } = useResource((signal) => authorityApi.household(id, { signal }), [id]);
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
        ← Quay lại kết quả tra cứu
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
              ? { message: "Hộ gia đình không tồn tại." }
              : error
          }
          retry={error.code === "NOT_FOUND" ? undefined : reload}
        />
      </>
    );
  if (loading || !h) return <LoadState />;
  const residents = h.residents || [];
  const present = residents.filter((r) =>
    ["RESIDING", "TEMPORARY_RESIDENCE"].includes(r.residencyStatus),
  ).length;
  return (
    <>
      {back}
      <PageHeader
        eyebrow="HỒ SƠ XÁC THỰC HỘ GIA ĐÌNH"
        title={`Hộ ${h.householdCode} · Căn ${h.apartmentNo}`}
        description="Thông tin cư trú hiện tại của hộ và các thành viên."
        actions={
          <StatusBadge tone={h.status === "ACTIVE" ? "green" : "slate"}>
            {householdLabel[h.status] || h.status}
          </StatusBadge>
        }
      />
      <div className="two-col">
        <Panel title="Thông tin hộ">
          <dl className="data-list">
            <DataLine label="Mã hộ khẩu">{h.householdCode}</DataLine>
            <DataLine label="Căn hộ">{h.apartmentNo}</DataLine>
            <DataLine label="Tầng">{h.floor}</DataLine>
            <DataLine label="Diện tích">{formatArea(h.area)}</DataLine>
            <DataLine label="Số nhân khẩu">
              {present} đang có mặt / {residents.length} nhân khẩu
            </DataLine>
          </dl>
        </Panel>
        <Panel title="Chủ hộ">
          {h.head ? (
            <dl className="data-list">
              <DataLine label="Họ và tên">
                <Link
                  className="table-link"
                  to={`/tra-cuu-cu-tru/nhan-khau/${h.head.id}`}
                >
                  {h.head.fullName}
                </Link>
              </DataLine>
              <DataLine label="Ngày sinh">
                {formatDate(h.head.dateOfBirth)}
              </DataLine>
              <DataLine label="Giới tính">
                {genderLabel[h.head.gender]}
              </DataLine>
              <DataLine label="CCCD/CMND">{h.head.identityNumber}</DataLine>
              <DataLine label="Điện thoại">{h.head.phone}</DataLine>
              <DataLine label="Tình trạng">
                {residenceLabel[h.head.residencyStatus]}
              </DataLine>
            </dl>
          ) : (
            <EmptyState title="Hộ chưa có chủ hộ" description="" />
          )}
        </Panel>
      </div>
      <Panel title={`Nhân khẩu trong hộ (${residents.length})`}>
        {!residents.length ? (
          <EmptyState title="Hộ chưa có nhân khẩu" />
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Họ và tên</th>
                  <th>Quan hệ với chủ hộ</th>
                  <th>Ngày sinh / giới tính</th>
                  <th>CCCD/CMND</th>
                  <th>Tình trạng cư trú</th>
                </tr>
              </thead>
              <tbody>
                {residents.map((r) => (
                  <tr key={r.id}>
                    <td>
                      <Link
                        className="table-link"
                        to={`/tra-cuu-cu-tru/nhan-khau/${r.id}`}
                      >
                        {r.fullName}
                      </Link>{" "}
                      {r.isHead && (
                        <StatusBadge tone="blue">Chủ hộ</StatusBadge>
                      )}
                    </td>
                    <td>{r.relationshipToHead || "—"}</td>
                    <td>
                      {formatDate(r.dateOfBirth)}
                      <small className="cell-note">
                        {genderLabel[r.gender] || "—"}
                      </small>
                    </td>
                    <td>{r.identityNumber || "—"}</td>
                    <td>
                      <PillStatus
                        status={r.residencyStatus}
                        label={residenceLabel[r.residencyStatus]}
                      />
                      {r.statusUntil && (
                        <small className="cell-note">
                          Đến {formatDate(r.statusUntil)}
                        </small>
                      )}
                    </td>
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
