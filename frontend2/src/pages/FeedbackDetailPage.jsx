import React, { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { feedbackApi, meFeedbackApi } from "../api/services";
import { FeedbackStatus, Stars } from "../components/FeedbackBits";
import {
  Alert,
  DataLine,
  EmptyState,
  Field,
  HelpText,
  LoadState,
  Modal,
  PageError,
  PageHeader,
  Panel,
  SaveButton,
  SelectInput,
  StatusBadge,
} from "../components/UI";
import { formatDateTime, roleLabel } from "../utils/format";
import {
  feedbackStatusLabel,
  feedbackTransitions,
  feedbackTypeLabel,
  serviceCategoryLabel,
} from "../utils/reports";
import useResource from "../utils/useResource";

function RespondForm({ feedback, onSaved }) {
  const [content, setContent] = useState("");
  const [isInternal, setInternal] = useState(false);
  const [newStatus, setNewStatus] = useState("");
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault();
    const text = content.trim();
    const v = {};
    if (!text) v.content = "Nội dung phản hồi không được để trống";
    else if (text.length > 5000) v.content = "Nội dung tối đa 5000 ký tự";
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      const saved = await feedbackApi.respond(feedback.id, {
        content: text,
        isInternal,
        newStatus: newStatus || null,
      });
      setContent("");
      setInternal(false);
      setNewStatus("");
      onSaved(
        saved,
        isInternal ? "Đã lưu ghi chú nội bộ." : "Đã gửi phản hồi.",
      );
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  return (
    <Panel title="Phản hồi người gửi">
      <form id="respond-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <div className="form-grid">
          <Field
            label="Nội dung phản hồi"
            name="responseContent"
            required
            wide
            error={errors.content}
          >
            <textarea
              id="responseContent"
              rows={4}
              maxLength={5000}
              className={errors.content ? "invalid" : ""}
              value={content}
              onChange={(e) => setContent(e.target.value)}
            />
          </Field>
          <Field label="Chuyển trạng thái" name="newStatus">
            <SelectInput
              name="newStatus"
              value={newStatus}
              onChange={(e) => setNewStatus(e.target.value)}
            >
              <option value="">Giữ nguyên trạng thái</option>
              {feedbackTransitions(feedback.status)
                .filter((s) => s !== "REJECTED")
                .map((s) => (
                  <option key={s} value={s}>
                    {feedbackStatusLabel[s]}
                  </option>
                ))}
            </SelectInput>
          </Field>
        </div>
        <label className="checkline">
          <input
            type="checkbox"
            checked={isInternal}
            onChange={(e) => setInternal(e.target.checked)}
          />
          Ghi chú nội bộ (người gửi không nhìn thấy)
        </label>
        <div className="action-row">
          <SaveButton busy={busy} form="respond-form">
            {isInternal ? "Lưu ghi chú" : "Gửi phản hồi"}
          </SaveButton>
        </div>
      </form>
    </Panel>
  );
}

function StatusModal({ feedback, onClose, onSaved }) {
  const choices = feedbackTransitions(feedback.status);
  const [status, setStatus] = useState(choices[0] || "");
  const [reason, setReason] = useState("");
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault();
    const v = {};
    if (!status) v.status = "Vui lòng chọn trạng thái";
    if (status === "REJECTED" && !reason.trim())
      v.reason = "Vui lòng nhập lý do từ chối";
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(
        await feedbackApi.updateStatus(feedback.id, {
          status,
          reason: reason.trim() || null,
        }),
        "Đã cập nhật trạng thái xử lý.",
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
      title="Đổi trạng thái xử lý"
      onClose={onClose}
      busy={busy}
      maxWidth={520}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="status-form">
            Cập nhật
          </SaveButton>
        </>
      }
    >
      <form id="status-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <Field
          label="Trạng thái mới"
          name="feedbackStatus"
          required
          error={errors.status}
        >
          <SelectInput
            name="feedbackStatus"
            value={status}
            onChange={(e) => setStatus(e.target.value)}
          >
            {choices.map((s) => (
              <option key={s} value={s}>
                {feedbackStatusLabel[s]}
              </option>
            ))}
          </SelectInput>
        </Field>
        <Field
          label="Lý do"
          name="statusReason"
          required={status === "REJECTED"}
          error={errors.reason}
          note="Lý do từ chối được gửi tới người góp ý."
        >
          <textarea
            id="statusReason"
            rows={3}
            maxLength={500}
            className={errors.reason ? "invalid" : ""}
            value={reason}
            onChange={(e) => setReason(e.target.value)}
          />
        </Field>
      </form>
    </Modal>
  );
}

/**
 * US-33: chi tiết góp ý. Nội dung, người gửi và thời gian gửi chỉ đọc (AC5) –
 * trang không có nút sửa/xóa; BQT chỉ thêm phản hồi và đổi trạng thái xử lý.
 */
export default function FeedbackDetailPage({ management = false }) {
  const { id } = useParams();
  const {
    data: f,
    setData,
    loading,
    error,
    reload,
  } = useResource(
    (signal) =>
      management
        ? feedbackApi.get(id, { signal })
        : meFeedbackApi.get(id, { signal }),
    [id, management],
  );
  const [notice, setNotice] = useState("");
  const [modal, setModal] = useState(false);
  const backTo = management ? "/quan-ly-gop-y" : "/gop-y";
  const back = (
    <div className="back-link">
      <Link to={backTo}>
        ← {management ? "Danh sách góp ý" : "Góp ý của tôi"}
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
              ? { message: "Góp ý không tồn tại." }
              : error.code === "FORBIDDEN"
                ? { message: "Bạn không có quyền xem góp ý này." }
                : error
          }
          retry={
            ["NOT_FOUND", "FORBIDDEN"].includes(error.code) ? undefined : reload
          }
        />
      </>
    );
  if (loading || !f) return <LoadState />;
  const saved = (value, message) => {
    if (value) setData(value);
    else reload();
    setNotice(message);
    setModal(false);
  };
  const responses = f.responses || [];
  return (
    <>
      {back}
      <PageHeader
        eyebrow={f.code}
        title={f.title || "Góp ý"}
        description={`${feedbackTypeLabel[f.feedbackType] || f.feedbackType} · ${serviceCategoryLabel[f.category] || f.category}`}
        actions={
          <div className="action-row">
            <FeedbackStatus status={f.status} />
            {management && feedbackTransitions(f.status).length > 0 && (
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
      <Panel title="Nội dung góp ý">
        <p className="campaign-desc feedback-content">{f.content}</p>
        <dl className="data-list">
          <DataLine label="Người gửi">
            {f.sender?.fullName || "—"}
            {f.sender?.role &&
              ` (${roleLabel[f.sender.role] || f.sender.role})`}
          </DataLine>
          {f.sender?.household && (
            <DataLine label="Hộ / căn hộ">
              {f.sender.household.householdCode} ·{" "}
              {f.sender.household.apartmentNo}
            </DataLine>
          )}
          <DataLine label="Thời gian gửi">
            {formatDateTime(f.createdAt)}
          </DataLine>
          <DataLine label="Đánh giá">
            <Stars value={f.rating} />
          </DataLine>
        </dl>
        {f.attachmentUrls?.length > 0 && (
          <p className="info-inline">
            Tệp đính kèm:{" "}
            {f.attachmentUrls.map((url, i) => (
              <a key={url} href={url} target="_blank" rel="noreferrer">
                Tệp {i + 1}{" "}
              </a>
            ))}
          </p>
        )}
        <HelpText>
          Nội dung, người gửi và thời gian gửi được giữ nguyên như lúc gửi và
          không thể chỉnh sửa.
        </HelpText>
      </Panel>
      <Panel title={`Phản hồi (${responses.length})`}>
        {!responses.length ? (
          <EmptyState
            title="Chưa có phản hồi"
            description="Ban quản trị sẽ phản hồi góp ý tại đây."
          />
        ) : (
          <ul className="notice-list">
            {responses.map((r) => (
              <li key={r.id} className="notice-item">
                <div className="notice-main">
                  <div className="notice-meta">
                    <strong>{r.responderName || "Ban quản trị"}</strong>
                    <span>{formatDateTime(r.createdAt)}</span>
                    {r.isInternal && (
                      <StatusBadge tone="amber">Nội bộ</StatusBadge>
                    )}
                  </div>
                  <p className="feedback-content">{r.content}</p>
                </div>
              </li>
            ))}
          </ul>
        )}
      </Panel>
      {management && <RespondForm feedback={f} onSaved={saved} />}
      {modal && (
        <StatusModal
          feedback={f}
          onClose={() => setModal(false)}
          onSaved={saved}
        />
      )}
    </>
  );
}
