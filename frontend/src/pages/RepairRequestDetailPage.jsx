import React, { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { meRepairApi, repairApi } from "../api/services";
import { RepairAttachment, RepairStatus } from "../components/ServiceBits";
import {
  Alert,
  DataLine,
  EmptyState,
  Field,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Panel,
  SaveButton,
  SelectInput,
} from "../components/UI";
import { formatDateTime } from "../utils/format";
import {
  repairCategoryLabel,
  repairStatusLabel,
  repairTransitions,
} from "../utils/services";
import useResource from "../utils/useResource";

/** US-32 AC2/AC3: đổi trạng thái xử lý; từ chối bắt buộc có lý do. */
function StatusModal({ repair, onClose, onSaved }) {
  const choices = repairTransitions(repair.status);
  const [status, setStatus] = useState(choices[0] || "");
  const [note, setNote] = useState("");
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault();
    const v = {};
    if (!status) v.status = "Vui lòng chọn trạng thái";
    if (status === "REJECTED" && !note.trim())
      v.note = "Vui lòng nhập lý do từ chối";
    else if (note.trim().length > 1000) v.note = "Ghi chú tối đa 1000 ký tự";
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(
        await repairApi.updateStatus(repair.id, {
          status,
          note: note.trim() || null,
        }),
      );
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Modal
      title="Cập nhật tiến độ xử lý"
      onClose={onClose}
      busy={busy}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="repair-status-form">
            Cập nhật
          </SaveButton>
        </>
      }
    >
      <form id="repair-status-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <div className="form-grid">
          <Field
            label="Trạng thái mới"
            name="status"
            required
            error={errors.status}
          >
            <SelectInput
              name="status"
              value={status}
              onChange={(e) => setStatus(e.target.value)}
            >
              {choices.map((s) => (
                <option key={s} value={s}>
                  {repairStatusLabel[s]}
                </option>
              ))}
            </SelectInput>
          </Field>
          <Field
            label={status === "REJECTED" ? "Lý do từ chối" : "Ghi chú"}
            name="note"
            wide
            required={status === "REJECTED"}
            error={errors.note}
          >
            <textarea
              id="note"
              name="note"
              rows={3}
              maxLength={1000}
              aria-invalid={Boolean(errors.note)}
              className={errors.note ? "invalid" : ""}
              value={note}
              onChange={(e) => setNote(e.target.value)}
            />
          </Field>
        </div>
      </form>
    </Modal>
  );
}

/**
 * US-31, US-32: chi tiết yêu cầu sửa chữa kèm lịch sử trạng thái.
 * `management`: Ban quản trị / Kế toán được đổi trạng thái.
 */
export default function RepairRequestDetailPage({ management = false }) {
  const { id } = useParams();
  const {
    data: r,
    setData,
    loading,
    error,
    reload,
  } = useResource(
    (signal) =>
      management
        ? repairApi.get(id, { signal })
        : meRepairApi.get(id, { signal }),
    [id, management],
  );
  const [notice, setNotice] = useState("");
  const [modal, setModal] = useState(false);
  const backTo = management ? "/quan-ly-sua-chua" : "/sua-chua";
  const back = (
    <div className="back-link">
      <Link to={backTo}>
        ← {management ? "Danh sách yêu cầu sửa chữa" : "Yêu cầu của tôi"}
      </Link>
    </div>
  );
  if (error)
    return (
      <>
        {back}
        <PageError
          error={
            error.code === "NOT_FOUND"
              ? { message: "Yêu cầu sửa chữa không tồn tại." }
              : error.code === "FORBIDDEN"
                ? { message: "Bạn không có quyền xem yêu cầu sửa chữa này." }
                : error
          }
          retry={
            ["NOT_FOUND", "FORBIDDEN"].includes(error.code) ? undefined : reload
          }
        />
      </>
    );
  if (loading || !r) return <LoadState />;
  const history = r.history || [];
  return (
    <>
      {back}
      <PageHeader
        eyebrow={r.code}
        title={r.title || "Yêu cầu sửa chữa"}
        description={`${repairCategoryLabel[r.category] || r.category} · ${r.location}`}
        actions={
          <div className="action-row">
            <RepairStatus status={r.status} />
            {management && repairTransitions(r.status).length > 0 && (
              <button
                className="btn btn-secondary"
                onClick={() => setModal(true)}
              >
                Đổi trạng thái
              </button>
            )}
          </div>
        }
      />
      <Alert tone="success" onClose={notice ? () => setNotice("") : undefined}>
        {notice}
      </Alert>
      <Panel title="Nội dung yêu cầu">
        <p className="campaign-desc feedback-content">{r.description}</p>
        <dl className="data-list">
          <DataLine label="Người gửi">{r.sender?.fullName || "—"}</DataLine>
          {r.sender?.household && (
            <DataLine label="Hộ / căn hộ">
              {r.sender.household.householdCode} ·{" "}
              {r.sender.household.apartmentNo}
            </DataLine>
          )}
          <DataLine label="Vị trí">{r.location}</DataLine>
          <DataLine label="Thời điểm xảy ra">
            {formatDateTime(r.occurredAt)}
          </DataLine>
          <DataLine label="Thời gian gửi">
            {formatDateTime(r.createdAt)}
          </DataLine>
          {r.resolvedAt && (
            <DataLine label="Thời gian kết thúc xử lý">
              {formatDateTime(r.resolvedAt)}
            </DataLine>
          )}
        </dl>
      </Panel>
      {(r.attachments || []).length > 0 && (
        <Panel title="Ảnh đính kèm">
          <div className="attachment-grid">
            {r.attachments.map((a) => (
              <RepairAttachment
                key={a.id}
                attachment={a}
                management={management}
              />
            ))}
          </div>
        </Panel>
      )}
      <Panel title="Lịch sử xử lý">
        {history.length === 0 ? (
          <EmptyState
            title="Chưa có lịch sử"
            description="Yêu cầu chưa được cập nhật trạng thái."
          />
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Thời điểm</th>
                  <th>Trạng thái</th>
                  <th>Người thực hiện</th>
                  <th>Ghi chú</th>
                </tr>
              </thead>
              <tbody>
                {history.map((h) => (
                  <tr key={h.id}>
                    <td>{formatDateTime(h.changedAt)}</td>
                    <td>
                      {h.fromStatus
                        ? `${repairStatusLabel[h.fromStatus] || h.fromStatus} → `
                        : ""}
                      {repairStatusLabel[h.toStatus] || h.toStatus}
                    </td>
                    <td>{h.changedByName}</td>
                    <td>{h.note || "—"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Panel>
      {modal && (
        <StatusModal
          repair={r}
          onClose={() => setModal(false)}
          onSaved={(saved) => {
            if (saved) setData(saved);
            else reload();
            setNotice("Đã cập nhật trạng thái xử lý.");
            setModal(false);
          }}
        />
      )}
    </>
  );
}
