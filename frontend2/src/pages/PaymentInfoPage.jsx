import React, { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { mePaymentApi } from "../api/services";
import {
  Alert,
  HelpText,
  LoadState,
  PageError,
  PageHeader,
  Panel,
} from "../components/UI";
import { isSafeImageUrl } from "../utils/notifications";
import { money } from "../utils/supplement";
import useResource from "../utils/useResource";

const linkMessage = {
  message:
    "Tài khoản chưa liên kết nhân khẩu thuộc hộ gia đình. Vui lòng liên hệ Ban quản trị để được hỗ trợ.",
};
const friendly = (e) =>
  e?.code === "RESIDENT_LINK_REQUIRED" ? linkMessage : e;

function CopyLine({ label, value, onCopied }) {
  const copy = async () => {
    try {
      await navigator.clipboard.writeText(value);
      onCopied(`Đã sao chép ${label.toLowerCase()}.`);
    } catch {
      onCopied(`Không sao chép được. Hãy chọn và sao chép thủ công.`);
    }
  };
  return (
    <div className="data-line">
      <dt>{label}</dt>
      <dd className="copy-line">
        <strong>{value}</strong>
        <button
          type="button"
          className="btn btn-secondary btn-small"
          onClick={copy}
          aria-label={`Sao chép ${label.toLowerCase()}`}
        >
          Sao chép
        </button>
      </dd>
    </div>
  );
}

/** US-21: tài khoản ngân hàng, mã QR tĩnh và cú pháp chuyển khoản của hộ. */
export default function PaymentInfoPage() {
  const [params] = useSearchParams();
  const periodId = /^\d+$/.test(params.get("ky") || "")
    ? params.get("ky")
    : undefined;
  const [copied, setCopied] = useState("");
  const { data, loading, error, reload } = useResource(
    (signal) =>
      // AC3: không gửi householdId; máy chủ tự xác định hộ từ tài khoản.
      mePaymentApi.getPaymentInfo({ billingPeriodId: periodId }, { signal }),
    [periodId],
  );
  return (
    <>
      <PageHeader
        title="Chuyển khoản & mã QR"
        description={
          data
            ? `Hộ ${data.householdCode} · Căn ${data.apartmentNo}${
                data.billingPeriodName ? ` · ${data.billingPeriodName}` : ""
              }`
            : "Thông tin tài khoản nhận tiền của Ban quản trị và cú pháp chuyển khoản của hộ bạn."
        }
        actions={
          <Link className="btn btn-secondary" to="/thong-bao">
            Thông báo
          </Link>
        }
      />
      {error ? (
        <PageError error={friendly(error)} retry={reload} />
      ) : loading || !data ? (
        <LoadState />
      ) : data.allPaid ? (
        <Panel title="Không còn khoản cần thanh toán">
          <Alert tone="success">
            Căn hộ đã hoàn thành đóng phí kỳ này, không còn khoản nợ cần thanh
            toán.
          </Alert>
          <HelpText>
            Mã QR và cú pháp chuyển khoản chỉ hiển thị khi hộ còn khoản bắt buộc
            chưa nộp.
          </HelpText>
        </Panel>
      ) : (
        <>
          <div className="billing-stats">
            <div className="stat-amber">
              <span>Số tiền cần thanh toán</span>
              <strong>{money(data.outstandingAmount)}</strong>
            </div>
            <div>
              <span>Kỳ thu</span>
              <strong>{data.billingPeriodCode}</strong>
            </div>
            <div>
              <span>Căn hộ</span>
              <strong>{data.apartmentNo}</strong>
            </div>
          </div>
          <Alert tone="success" onClose={() => setCopied("")}>
            {copied}
          </Alert>
          <div className="two-col">
            <Panel title="Tài khoản nhận tiền">
              <dl className="data-list">
                <div className="data-line">
                  <dt>Ngân hàng</dt>
                  <dd>
                    {data.bankInfo.bankName} ({data.bankInfo.bankCode})
                  </dd>
                </div>
                <CopyLine
                  label="Số tài khoản"
                  value={data.bankInfo.accountNumber}
                  onCopied={setCopied}
                />
                <div className="data-line">
                  <dt>Chủ tài khoản</dt>
                  <dd>{data.bankInfo.accountHolder}</dd>
                </div>
                <CopyLine
                  label="Nội dung chuyển khoản"
                  value={data.transferSyntax}
                  onCopied={setCopied}
                />
              </dl>
              <p className="info-inline">
                {data.note ||
                  "Vui lòng giữ nguyên cú pháp chuyển khoản để Ban quản trị đối soát chính xác."}
              </p>
            </Panel>
            <Panel title="Mã QR của Ban quản trị">
              {isSafeImageUrl(data.bankInfo.qrImageUrl) ? (
                <div className="qr-box">
                  <img
                    src={data.bankInfo.qrImageUrl}
                    alt="Mã QR chuyển khoản của Ban quản trị"
                  />
                </div>
              ) : (
                <Alert>Ảnh mã QR chưa hợp lệ. Vui lòng báo Ban quản trị.</Alert>
              )}
              <HelpText>
                Mã QR tĩnh không kèm số tiền và nội dung. Sau khi quét, hãy nhập
                đúng số tiền và nội dung chuyển khoản ở bên cạnh.
              </HelpText>
            </Panel>
          </div>
        </>
      )}
    </>
  );
}
