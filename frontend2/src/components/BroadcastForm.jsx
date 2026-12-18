import React, { useEffect, useState } from "react";
import { X } from "lucide-react";
import { householdApi, notificationApi } from "../api/services";
import { Alert, Field, Modal, SaveButton, SelectInput, TextInput } from "./UI";
import {
  CONTENT_MAX,
  TITLE_MAX,
  broadcastBody,
  broadcastTypes,
  notificationTypeLabel,
  priorityFor,
  priorityLabel,
  targetTypeLabel,
  validateBroadcast,
} from "../utils/notifications";

/** Tìm và chọn một hoặc nhiều hộ đang hoạt động làm đối tượng nhận. */
function HouseholdTargets({ single, value, onChange, error }) {
  const [keyword, setKeyword] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [failure, setFailure] = useState(null);
  useEffect(() => {
    const ctrl = new AbortController();
    setLoading(true);
    setFailure(null);
    const timer = setTimeout(
      () =>
        householdApi
          .list(
            { keyword: keyword.trim(), status: "ACTIVE", page: 1, size: 20 },
            { signal: ctrl.signal },
          )
          .then((v) => {
            if (!ctrl.signal.aborted) setResults(v.content || []);
          })
          .catch((e) => {
            if (!ctrl.signal.aborted) setFailure(e);
          })
          .finally(() => {
            if (!ctrl.signal.aborted) setLoading(false);
          }),
      300,
    );
    return () => {
      clearTimeout(timer);
      ctrl.abort();
    };
  }, [keyword]);
  const selected = new Set(value.map((h) => String(h.id)));
  const add = (h) =>
    onChange(
      single
        ? [h]
        : [
            ...value,
            {
              id: h.id,
              householdCode: h.householdCode,
              apartmentNo: h.apartmentNo,
            },
          ],
    );
  return (
    <div className="field field-wide">
      <label htmlFor="broadcastHouseholdSearch">
        {single ? "Hộ nhận thông báo" : "Các hộ nhận thông báo"}
        <span className="required"> *</span>
      </label>
      <input
        id="broadcastHouseholdSearch"
        value={keyword}
        placeholder="Tìm theo mã hộ hoặc căn hộ"
        aria-invalid={Boolean(error)}
        className={error ? "invalid" : ""}
        onChange={(e) => setKeyword(e.target.value)}
      />
      {failure && <span className="field-error">{failure.message}</span>}
      <div className="suggestions" aria-label="Kết quả tìm hộ">
        {loading ? (
          <span>Đang tải hộ...</span>
        ) : results.filter((h) => !selected.has(String(h.id))).length ? (
          results
            .filter((h) => !selected.has(String(h.id)))
            .map((h) => (
              <button
                type="button"
                key={h.id}
                onClick={() => add(h)}
                aria-label={`Chọn hộ ${h.householdCode}`}
              >
                <strong>{h.householdCode}</strong>
                <small> · căn {h.apartmentNo}</small>
              </button>
            ))
        ) : (
          <span>Không có hộ phù hợp.</span>
        )}
      </div>
      {value.length > 0 && (
        <div className="chips" aria-label="Hộ đã chọn">
          {value.map((h) => (
            <span className="chip" key={h.id}>
              {h.householdCode} · {h.apartmentNo}
              <button
                type="button"
                aria-label={`Bỏ hộ ${h.householdCode}`}
                onClick={() =>
                  onChange(value.filter((x) => String(x.id) !== String(h.id)))
                }
              >
                <X size={13} />
              </button>
            </span>
          ))}
        </div>
      )}
      {error && (
        <span className="field-error" role="alert">
          {error}
        </span>
      )}
    </div>
  );
}

/** US-26: Ban quản trị soạn và gửi thông báo chung của tòa nhà. */
export default function BroadcastForm({ onClose, onSent }) {
  const [f, setF] = useState({
    type: "MAINTENANCE",
    priority: "NORMAL",
    title: "",
    content: "",
    targetType: "ALL_HOUSEHOLDS",
    households: [],
    floors: "",
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k, v) => {
    setF((prev) => ({ ...prev, [k]: v }));
    setErrors((prev) => ({
      ...prev,
      [k]: undefined,
      ...(k === "households" || k === "targetType"
        ? { householdIds: undefined, floors: undefined }
        : {}),
    }));
  };
  async function submit(e) {
    e.preventDefault();
    if (busy) return;
    const invalid = validateBroadcast(f);
    setErrors(invalid);
    if (Object.keys(invalid).length) return;
    setBusy(true);
    setError(null);
    try {
      onSent(await notificationApi.broadcast(broadcastBody(f)));
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  const byHousehold = ["SINGLE_HOUSEHOLD", "HOUSEHOLD_GROUP"].includes(
    f.targetType,
  );
  const uncertain = ["TIMEOUT", "NETWORK_ERROR"].includes(error?.code);
  return (
    <Modal
      title="Soạn thông báo chung"
      onClose={onClose}
      busy={busy}
      maxWidth={720}
      footer={
        <SaveButton busy={busy} form="broadcast-form">
          Gửi thông báo
        </SaveButton>
      }
    >
      <form id="broadcast-form" noValidate onSubmit={submit}>
        <Alert>
          {error?.message}
          {uncertain &&
            " Hãy kiểm tra lịch sử đợt gửi trước khi gửi lại để tránh gửi trùng."}
        </Alert>
        <fieldset className="form-fields" disabled={busy}>
          <div className="form-grid">
            <Field
              name="broadcastType"
              label="Loại thông báo"
              required
              error={errors.type}
            >
              <SelectInput
                name="broadcastType"
                value={f.type}
                onChange={(e) => set("type", e.target.value)}
              >
                {broadcastTypes.map((t) => (
                  <option key={t} value={t}>
                    {notificationTypeLabel[t]}
                  </option>
                ))}
              </SelectInput>
            </Field>
            <Field
              name="broadcastPriority"
              label="Mức độ"
              error={errors.priority}
              note={
                f.type === "GENERAL"
                  ? "Cư dân mặc định chỉ thấy thông báo quan trọng."
                  : "Bảo trì, điện/nước và an ninh luôn là thông báo quan trọng."
              }
            >
              <SelectInput
                name="broadcastPriority"
                value={priorityFor(f.type, f.priority)}
                disabled={f.type !== "GENERAL"}
                onChange={(e) => set("priority", e.target.value)}
              >
                {Object.entries(priorityLabel).map(([v, l]) => (
                  <option key={v} value={v}>
                    {l}
                  </option>
                ))}
              </SelectInput>
            </Field>
            <Field
              name="broadcastTitle"
              label="Tiêu đề"
              required
              error={errors.title}
              wide
            >
              <TextInput
                name="broadcastTitle"
                value={f.title}
                maxLength={TITLE_MAX}
                onChange={(e) => set("title", e.target.value)}
              />
            </Field>
            <Field
              name="broadcastContent"
              label="Nội dung"
              required
              error={errors.content}
              note={`${f.content.length}/${CONTENT_MAX} ký tự`}
              wide
            >
              <textarea
                id="broadcastContent"
                name="broadcastContent"
                rows={6}
                maxLength={CONTENT_MAX}
                aria-invalid={Boolean(errors.content)}
                className={errors.content ? "invalid" : ""}
                value={f.content}
                onChange={(e) => set("content", e.target.value)}
              />
            </Field>
            <Field
              name="broadcastTarget"
              label="Đối tượng nhận"
              required
              error={errors.targetType}
              wide
            >
              <SelectInput
                name="broadcastTarget"
                value={f.targetType}
                onChange={(e) => {
                  set("targetType", e.target.value);
                  setF((prev) => ({
                    ...prev,
                    targetType: e.target.value,
                    households:
                      e.target.value === "SINGLE_HOUSEHOLD"
                        ? prev.households.slice(0, 1)
                        : prev.households,
                  }));
                }}
              >
                {Object.entries(targetTypeLabel).map(([v, l]) => (
                  <option key={v} value={v}>
                    {l}
                  </option>
                ))}
              </SelectInput>
            </Field>
            {byHousehold && (
              <HouseholdTargets
                single={f.targetType === "SINGLE_HOUSEHOLD"}
                value={f.households}
                error={errors.householdIds}
                onChange={(v) => set("households", v)}
              />
            )}
            {f.targetType === "BY_FLOOR" && (
              <Field
                name="broadcastFloors"
                label="Tầng nhận thông báo"
                required
                error={errors.floors}
                note="Nhập số tầng, cách nhau bằng dấu phẩy. Ví dụ: 2, 3, 5."
                wide
              >
                <TextInput
                  name="broadcastFloors"
                  value={f.floors}
                  inputMode="numeric"
                  onChange={(e) => set("floors", e.target.value)}
                />
              </Field>
            )}
          </div>
        </fieldset>
        <p className="info-inline">
          Chỉ các hộ đang hoạt động nhận thông báo. Hộ chưa có tài khoản cư dân
          hoặc thông tin liên hệ sẽ được liệt kê sau khi gửi.
        </p>
      </form>
    </Modal>
  );
}
