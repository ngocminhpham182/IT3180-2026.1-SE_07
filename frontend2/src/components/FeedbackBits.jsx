import React, { useState } from "react";
import { Star } from "lucide-react";
import { meFeedbackApi } from "../api/services";
import {
  Alert,
  Field,
  HelpText,
  Modal,
  SaveButton,
  SelectInput,
  StatusBadge,
  TextInput,
} from "./UI";
import {
  feedbackBody,
  feedbackStatusLabel,
  feedbackStatusTone,
  feedbackTypeLabel,
  serviceCategoryLabel,
  validateFeedback,
} from "../utils/reports";

export function FeedbackStatus({ status }) {
  return (
    <StatusBadge tone={feedbackStatusTone[status] || "muted"}>
      {feedbackStatusLabel[status] || status || "—"}
    </StatusBadge>
  );
}

export function Stars({ value }) {
  if (value == null) return <span>—</span>;
  return (
    <span className="stars" aria-label={`${value} trên 5 sao`}>
      {[1, 2, 3, 4, 5].map((n) => (
        <Star
          key={n}
          size={15}
          className={n <= value ? "star-on" : "star-off"}
        />
      ))}
    </span>
  );
}

/** US-33 AC1/AC3: form gửi góp ý, phản ánh hoặc đánh giá dịch vụ. */
export function FeedbackForm({ onClose, onSaved }) {
  const [form, setForm] = useState({
    feedbackType: "SUGGESTION",
    category: "",
    rating: "",
    title: "",
    content: "",
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));
  async function submit(e) {
    e.preventDefault();
    const v = validateFeedback(form);
    setErrors(v);
    setError(null);
    if (Object.keys(v).length) return;
    setBusy(true);
    try {
      onSaved(await meFeedbackApi.create(feedbackBody(form)));
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  const ratingRequired = form.feedbackType === "SERVICE_RATING";
  return (
    <Modal
      title="Gửi góp ý, đánh giá dịch vụ"
      onClose={onClose}
      busy={busy}
      footer={
        <>
          <button className="btn btn-ghost" onClick={onClose} disabled={busy}>
            Hủy
          </button>
          <SaveButton busy={busy} form="feedback-form">
            Gửi góp ý
          </SaveButton>
        </>
      }
    >
      <form id="feedback-form" onSubmit={submit} noValidate>
        <Alert>{error?.message}</Alert>
        <div className="form-grid">
          <Field
            label="Loại"
            name="feedbackType"
            required
            error={errors.feedbackType}
          >
            <SelectInput
              name="feedbackType"
              value={form.feedbackType}
              onChange={(e) => set("feedbackType", e.target.value)}
            >
              {Object.entries(feedbackTypeLabel).map(([v, l]) => (
                <option key={v} value={v}>
                  {l}
                </option>
              ))}
            </SelectInput>
          </Field>
          <Field
            label="Hạng mục dịch vụ"
            name="category"
            required
            error={errors.category}
          >
            <SelectInput
              name="category"
              value={form.category}
              onChange={(e) => set("category", e.target.value)}
            >
              <option value="">— Chọn hạng mục —</option>
              {Object.entries(serviceCategoryLabel).map(([v, l]) => (
                <option key={v} value={v}>
                  {l}
                </option>
              ))}
            </SelectInput>
          </Field>
          <Field
            label="Đánh giá (số sao)"
            name="rating"
            required={ratingRequired}
            error={errors.rating}
          >
            <SelectInput
              name="rating"
              value={form.rating}
              onChange={(e) => set("rating", e.target.value)}
            >
              <option value="">
                {ratingRequired ? "— Chọn số sao —" : "Không đánh giá"}
              </option>
              {[5, 4, 3, 2, 1].map((n) => (
                <option key={n} value={n}>
                  {n} sao
                </option>
              ))}
            </SelectInput>
          </Field>
          <Field label="Tiêu đề" name="title" error={errors.title}>
            <TextInput
              name="title"
              maxLength={200}
              value={form.title}
              onChange={(e) => set("title", e.target.value)}
            />
          </Field>
          <Field
            label="Nội dung"
            name="content"
            required
            wide
            error={errors.content}
          >
            <textarea
              id="content"
              name="content"
              rows={6}
              maxLength={5000}
              aria-invalid={Boolean(errors.content)}
              className={errors.content ? "invalid" : ""}
              value={form.content}
              onChange={(e) => set("content", e.target.value)}
            />
          </Field>
        </div>
        <HelpText>
          Sau khi gửi, nội dung góp ý không thể sửa hoặc xóa. Người gửi và thời
          gian gửi do hệ thống ghi nhận.
        </HelpText>
      </form>
    </Modal>
  );
}
