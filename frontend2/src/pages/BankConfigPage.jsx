import React, { useEffect, useState } from "react";
import { paymentConfigApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import { canEditBankConfig } from "../auth/permissions";
import {
  Alert,
  DataLine,
  EmptyState,
  Field,
  HelpText,
  LoadState,
  PageError,
  PageHeader,
  Panel,
  SaveButton,
  TextInput,
} from "../components/UI";
import { formatDateTime } from "../utils/format";
import {
  QR_FILE_TYPES,
  QR_MAX_BYTES,
  bankConfigBody,
  isSafeImageUrl,
  validateBankConfig,
} from "../utils/notifications";

const empty = {
  bankCode: "",
  bankName: "",
  accountNumber: "",
  accountHolder: "",
  qrImageUrl: "",
};
const toForm = (c) =>
  c
    ? {
        bankCode: c.bankCode || "",
        bankName: c.bankName || "",
        accountNumber: c.accountNumber || "",
        accountHolder: c.accountHolder || "",
        qrImageUrl: c.qrImageUrl || "",
      }
    : empty;
const readAsDataUrl = (file) =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(reader.error);
    reader.readAsDataURL(file);
  });

function QrPreview({ url }) {
  if (!url) return null;
  return isSafeImageUrl(url) ? (
    <div className="qr-box">
      <img src={url} alt="Xem trước mã QR" />
    </div>
  ) : (
    <Alert>Đường dẫn ảnh mã QR chưa hợp lệ.</Alert>
  );
}

/** US-21: Ban quản trị cấu hình tài khoản nhận tiền và mã QR tĩnh; Kế toán chỉ xem. */
export default function BankConfigPage() {
  const { user } = useAuth();
  const editable = canEditBankConfig(user?.roles);
  const [config, setConfig] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(null);
  const [retry, setRetry] = useState(0);
  const [f, setF] = useState(empty);
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  useEffect(() => {
    const ctrl = new AbortController();
    setLoading(true);
    setLoadError(null);
    paymentConfigApi
      .getBankTransfer({ signal: ctrl.signal })
      .then((c) => {
        if (ctrl.signal.aborted) return;
        setConfig(c);
        setF(toForm(c));
      })
      .catch((e) => {
        if (ctrl.signal.aborted) return;
        // 404: chưa cấu hình lần nào -> hiển thị biểu mẫu trống.
        if (e.code === "NOT_FOUND") {
          setConfig(null);
          setF(empty);
        } else setLoadError(e);
      })
      .finally(() => {
        if (!ctrl.signal.aborted) setLoading(false);
      });
    return () => ctrl.abort();
  }, [retry]);
  const set = (k, v) => {
    setF((prev) => ({ ...prev, [k]: v }));
    setErrors((prev) => ({ ...prev, [k]: undefined }));
    setNotice("");
  };
  async function pickFile(e) {
    const file = e.target.files?.[0];
    e.target.value = "";
    if (!file) return;
    if (!QR_FILE_TYPES.includes(file.type))
      return setErrors((prev) => ({
        ...prev,
        qrImageUrl: "Chỉ nhận tệp ảnh PNG, JPEG, WEBP hoặc GIF.",
      }));
    if (file.size > QR_MAX_BYTES)
      return setErrors((prev) => ({
        ...prev,
        qrImageUrl: "Ảnh mã QR tối đa 500 KB.",
      }));
    try {
      set("qrImageUrl", await readAsDataUrl(file));
    } catch {
      setErrors((prev) => ({
        ...prev,
        qrImageUrl: "Không đọc được tệp ảnh. Vui lòng thử lại.",
      }));
    }
  }
  async function submit(e) {
    e.preventDefault();
    if (busy) return;
    const invalid = validateBankConfig(f);
    setErrors(invalid);
    if (Object.keys(invalid).length) return;
    setBusy(true);
    setError(null);
    setNotice("");
    try {
      const saved = await paymentConfigApi.updateBankTransfer(
        bankConfigBody(f),
      );
      setConfig(saved);
      setF(toForm(saved));
      setNotice("Đã lưu tài khoản ngân hàng và mã QR.");
    } catch (err) {
      setError(err);
      setErrors(err.fields || {});
    } finally {
      setBusy(false);
    }
  }
  const embedded = f.qrImageUrl.startsWith("data:");
  return (
    <>
      <PageHeader
        title="Tài khoản ngân hàng"
        description="Tài khoản nhận chuyển khoản và mã QR tĩnh của Ban quản trị hiển thị cho cư dân còn nợ phí."
      />
      {loadError ? (
        <PageError error={loadError} retry={() => setRetry((x) => x + 1)} />
      ) : loading ? (
        <LoadState />
      ) : !editable ? (
        config ? (
          <div className="two-col">
            <Panel title="Tài khoản nhận tiền">
              <dl className="data-list">
                <DataLine label="Ngân hàng">
                  {config.bankName} ({config.bankCode})
                </DataLine>
                <DataLine label="Số tài khoản">{config.accountNumber}</DataLine>
                <DataLine label="Chủ tài khoản">
                  {config.accountHolder}
                </DataLine>
                <DataLine label="Cú pháp chuyển khoản">
                  {config.syntaxTemplate}
                </DataLine>
                <DataLine label="Cập nhật">
                  {formatDateTime(config.updatedAt)}
                  {config.updatedByName ? ` · ${config.updatedByName}` : ""}
                </DataLine>
              </dl>
              <HelpText>Chỉ Ban quản trị được thay đổi thông tin này.</HelpText>
            </Panel>
            <Panel title="Mã QR">
              <QrPreview url={config.qrImageUrl} />
            </Panel>
          </div>
        ) : (
          <EmptyState
            title="Chưa cấu hình tài khoản ngân hàng"
            description="Ban quản trị chưa thiết lập tài khoản nhận chuyển khoản."
          />
        )
      ) : (
        <div className="two-col">
          <Panel title={config ? "Cập nhật tài khoản" : "Thiết lập tài khoản"}>
            <form noValidate onSubmit={submit}>
              <Alert tone="success" onClose={() => setNotice("")}>
                {notice}
              </Alert>
              <Alert>{error?.message}</Alert>
              {!config && (
                <Alert tone="info">
                  Chưa có tài khoản nhận chuyển khoản. Cư dân sẽ chưa xem được
                  mã QR cho đến khi bạn lưu thông tin này.
                </Alert>
              )}
              <fieldset className="form-fields" disabled={busy}>
                <div className="form-grid">
                  <Field
                    name="bankCode"
                    label="Mã ngân hàng"
                    required
                    error={errors.bankCode}
                    note="Ví dụ: VCB, BIDV, TCB"
                  >
                    <TextInput
                      name="bankCode"
                      value={f.bankCode}
                      maxLength={30}
                      onChange={(e) =>
                        set("bankCode", e.target.value.toUpperCase())
                      }
                    />
                  </Field>
                  <Field
                    name="accountNumber"
                    label="Số tài khoản"
                    required
                    error={errors.accountNumber}
                  >
                    <TextInput
                      name="accountNumber"
                      value={f.accountNumber}
                      maxLength={50}
                      onChange={(e) => set("accountNumber", e.target.value)}
                    />
                  </Field>
                  <Field
                    name="bankName"
                    label="Tên ngân hàng"
                    required
                    error={errors.bankName}
                    wide
                  >
                    <TextInput
                      name="bankName"
                      value={f.bankName}
                      maxLength={150}
                      onChange={(e) => set("bankName", e.target.value)}
                    />
                  </Field>
                  <Field
                    name="accountHolder"
                    label="Chủ tài khoản"
                    required
                    error={errors.accountHolder}
                    wide
                  >
                    <TextInput
                      name="accountHolder"
                      value={f.accountHolder}
                      maxLength={150}
                      onChange={(e) =>
                        set("accountHolder", e.target.value.toUpperCase())
                      }
                    />
                  </Field>
                  <Field
                    name="qrImageUrl"
                    label="Đường dẫn ảnh mã QR"
                    required
                    error={errors.qrImageUrl}
                    note={
                      embedded
                        ? "Đang dùng ảnh tải lên từ máy. Chọn tệp khác hoặc xóa để nhập đường dẫn."
                        : "Nhập đường dẫn https hoặc tải ảnh từ máy (tối đa 500 KB)."
                    }
                    wide
                  >
                    <TextInput
                      name="qrImageUrl"
                      value={embedded ? "" : f.qrImageUrl}
                      disabled={embedded}
                      placeholder={
                        embedded ? "Ảnh đã tải lên" : "https://.../qr.png"
                      }
                      onChange={(e) => set("qrImageUrl", e.target.value)}
                    />
                  </Field>
                  <div className="field field-wide">
                    <label htmlFor="qrFile">Tải ảnh mã QR từ máy</label>
                    <input
                      id="qrFile"
                      type="file"
                      accept={QR_FILE_TYPES.join(",")}
                      onChange={pickFile}
                    />
                    {embedded && (
                      <button
                        type="button"
                        className="link-btn"
                        onClick={() => set("qrImageUrl", "")}
                      >
                        Xóa ảnh đã tải lên
                      </button>
                    )}
                  </div>
                </div>
              </fieldset>
              <div className="panel-bottom">
                <SaveButton busy={busy}>Lưu tài khoản</SaveButton>
              </div>
            </form>
          </Panel>
          <Panel title="Xem trước mã QR">
            {f.qrImageUrl ? (
              <QrPreview url={f.qrImageUrl.trim()} />
            ) : (
              <EmptyState
                title="Chưa có ảnh mã QR"
                description="Ảnh mã QR sẽ hiển thị tại đây sau khi nhập."
              />
            )}
            {config && (
              <HelpText>
                Cú pháp chuyển khoản: {config.syntaxTemplate} · Cập nhật{" "}
                {formatDateTime(config.updatedAt)}
                {config.updatedByName ? ` bởi ${config.updatedByName}` : ""}
              </HelpText>
            )}
          </Panel>
        </div>
      )}
    </>
  );
}
