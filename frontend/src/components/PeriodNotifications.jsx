import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { notificationApi } from "../api/services";
import { Alert, HelpText, Modal, Panel } from "./UI";
import { BatchResult } from "./NotificationBits";
import { formatDateTime } from "../utils/format";
import { CUSTOM_MESSAGE_MAX } from "../utils/notifications";

const uncertainCodes = [
  "TIMEOUT",
  "NETWORK_ERROR",
  "SERVER_ERROR",
  "INVALID_RESPONSE",
];

/**
 * US-24: phát thông báo số tiền cần đóng của kỳ (mỗi kỳ một lần).
 * US-25: gửi nhắc nợ các hộ còn tồn đọng khoản bắt buộc và gửi lại hộ lỗi.
 */
export default function PeriodNotifications({ periodId }) {
  // undefined: đang kiểm tra, null: chưa phát, object: đợt đã phát.
  const [feeBatch, setFeeBatch] = useState(undefined);
  const [dialog, setDialog] = useState(null);
  const [message, setMessage] = useState("");
  const [overdueOnly, setOverdueOnly] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [info, setInfo] = useState("");
  const [result, setResult] = useState(null);
  const [revision, setRevision] = useState(0);
  useEffect(() => {
    const ctrl = new AbortController();
    notificationApi
      .listBatches(
        { type: "FEE_NOTICE", billingPeriodId: periodId, size: 1 },
        { signal: ctrl.signal },
      )
      .then((v) => {
        if (!ctrl.signal.aborted) setFeeBatch(v.content?.[0] || null);
      })
      .catch(() => {
        // Không chặn thao tác: máy chủ vẫn chống gửi trùng bằng ALREADY_NOTIFIED.
        if (!ctrl.signal.aborted) setFeeBatch(null);
      });
    return () => ctrl.abort();
  }, [periodId, revision]);
  const open = (kind) => {
    setDialog(kind);
    setMessage("");
    setOverdueOnly(true);
    setError(null);
    setInfo("");
  };
  async function send() {
    if (busy) return;
    const kind = dialog;
    setBusy(true);
    setError(null);
    setInfo("");
    try {
      const custom = message.trim();
      const sent =
        kind === "fee"
          ? await notificationApi.sendFeeNotices(
              periodId,
              custom ? { customMessage: custom } : {},
            )
          : await notificationApi.sendDebtReminders(periodId, {
              overdueOnly,
              ...(custom ? { customMessage: custom } : {}),
            });
      setResult({ kind, value: sent });
      if (kind === "fee") setFeeBatch(sent);
      setDialog(null);
    } catch (e) {
      setDialog(null);
      if (e.code === "ALREADY_NOTIFIED") {
        // AC4: máy chủ đã có đợt gửi của kỳ này.
        setFeeBatch({
          batchId: e.details?.batchId,
          createdAt: e.details?.sentAt,
        });
        setInfo("Kỳ thu này đã được phát thông báo thu phí trước đó.");
      } else if (e.code === "NO_OVERDUE_HOUSEHOLDS") {
        setInfo(
          e.message || "Không có hộ nào quá hạn hoặc còn nợ phí cần nhắc.",
        );
      } else {
        setError(e);
        if (uncertainCodes.includes(e.code) || e.status >= 500)
          setRevision((x) => x + 1);
      }
    } finally {
      setBusy(false);
    }
  }
  async function retry() {
    if (busy || !result) return;
    setBusy(true);
    setError(null);
    setInfo("");
    try {
      const value = await notificationApi.retryBatch(result.value.batchId);
      setResult({ ...result, value });
      setInfo("Đã gửi lại cho các hộ gửi lỗi.");
    } catch (e) {
      setError(e);
    } finally {
      setBusy(false);
    }
  }
  const uncertain =
    error && (uncertainCodes.includes(error.code) || error.status >= 500);
  return (
    <Panel
      title="Thông báo tới cư dân"
      extra={
        <div className="action-row">
          <button
            className="btn btn-primary"
            disabled={busy || feeBatch === undefined || Boolean(feeBatch)}
            onClick={() => open("fee")}
          >
            Phát thông báo thu phí
          </button>
          <button
            className="btn btn-secondary"
            disabled={busy}
            onClick={() => open("debt")}
          >
            Gửi nhắc nợ
          </button>
        </div>
      }
    >
      <p className="info-inline">
        {feeBatch === undefined ? (
          "Đang kiểm tra lịch sử thông báo của kỳ..."
        ) : feeBatch ? (
          <>
            Đã phát thông báo thu phí
            {feeBatch.createdAt
              ? ` lúc ${formatDateTime(feeBatch.createdAt)}`
              : ""}
            . Mỗi kỳ chỉ phát một lần.{" "}
            {feeBatch.batchId != null && (
              <Link
                className="table-link"
                to={`/thong-bao-da-gui/${feeBatch.batchId}`}
              >
                Xem đợt gửi
              </Link>
            )}
          </>
        ) : (
          "Chưa phát thông báo thu phí cho kỳ này. Thông báo gồm tổng số tiền cần đóng và hạn nộp của từng hộ."
        )}
      </p>
      <Alert tone="info">{info}</Alert>
      <Alert>
        {error?.message}
        {uncertain &&
          " Chưa xác định được kết quả; hãy xem lịch sử đợt gửi trước khi gửi lại."}
      </Alert>
      {result && (
        <div aria-label="Kết quả gửi thông báo">
          <h3 className="section-title">
            {result.kind === "fee"
              ? "Kết quả phát thông báo thu phí"
              : "Kết quả gửi nhắc nợ"}
          </h3>
          <BatchResult value={result.value} />
          {result.value.failedCount > 0 && (
            <button
              className="btn btn-secondary"
              disabled={busy}
              onClick={retry}
            >
              {busy ? "Đang gửi lại..." : "Gửi lại các hộ lỗi"}
            </button>
          )}
        </div>
      )}
      <HelpText>
        <Link className="table-link" to={`/thong-bao-da-gui?ky=${periodId}`}>
          Lịch sử thông báo của kỳ này
        </Link>
      </HelpText>
      {dialog && (
        <Modal
          title={
            dialog === "fee"
              ? "Phát thông báo thu phí của kỳ?"
              : "Gửi thông báo nhắc nợ?"
          }
          busy={busy}
          onClose={() => setDialog(null)}
          maxWidth={560}
          footer={
            <>
              <button
                className="btn btn-ghost"
                disabled={busy}
                onClick={() => setDialog(null)}
              >
                Hủy
              </button>
              <button
                className="btn btn-primary"
                disabled={busy}
                onClick={send}
              >
                {busy
                  ? "Đang gửi..."
                  : dialog === "fee"
                    ? "Xác nhận phát thông báo"
                    : "Xác nhận gửi nhắc nợ"}
              </button>
            </>
          }
        >
          <p className="confirm-text">
            {dialog === "fee"
              ? "Hệ thống gửi tới từng hộ đang hoạt động tổng số tiền bắt buộc cần đóng và hạn nộp. Sau khi phát không thể phát lại cho kỳ này."
              : "Chỉ các hộ chưa nộp đủ khoản bắt buộc mới nhận nhắc nợ; hộ đã nộp đủ và khoản tự nguyện không được tính."}
          </p>
          {dialog === "debt" && (
            <fieldset className="request-fieldset" disabled={busy}>
              <legend className="field-title">Phạm vi nhắc nợ</legend>
              <label className="checkline">
                <input
                  type="radio"
                  name="debtScope"
                  checked={overdueOnly}
                  onChange={() => setOverdueOnly(true)}
                />
                Chỉ các hộ đã quá hạn nộp
              </label>
              <br />
              <label className="checkline">
                <input
                  type="radio"
                  name="debtScope"
                  checked={!overdueOnly}
                  onChange={() => setOverdueOnly(false)}
                />
                Tất cả hộ còn dư nợ trong kỳ
              </label>
            </fieldset>
          )}
          <div className="field">
            <label htmlFor="notificationMessage">Lời nhắn kèm theo</label>
            <textarea
              id="notificationMessage"
              rows={3}
              maxLength={CUSTOM_MESSAGE_MAX}
              disabled={busy}
              value={message}
              placeholder="Không bắt buộc"
              onChange={(e) => setMessage(e.target.value)}
            />
          </div>
        </Modal>
      )}
    </Panel>
  );
}
