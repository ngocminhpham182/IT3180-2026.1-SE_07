import React, { useState } from "react";
import { Download } from "lucide-react";
import { Alert } from "./UI";

const FORMAT_LABEL = { XLSX: "Excel", PDF: "PDF", DOCX: "Word" };

/**
 * Nhóm nút xuất file dùng chung cho US-35/36/37.
 * `onExport(format)` trả về Promise của `download(...)`.
 */
export default function ExportButtons({
  formats = ["XLSX", "PDF"],
  onExport,
  disabled = false,
  title,
  prefix = "Xuất",
  small = false,
}) {
  const [busy, setBusy] = useState("");
  const [error, setError] = useState(null);
  const [done, setDone] = useState("");
  async function run(format) {
    setBusy(format);
    setError(null);
    setDone("");
    try {
      const result = await onExport(format);
      setDone(
        `Đã tải file ${result?.filename || ""}${
          result?.exportId ? ` (mã xuất ${result.exportId})` : ""
        }.`,
      );
    } catch (e) {
      setError(e);
    } finally {
      setBusy("");
    }
  }
  return (
    <>
      <div className="action-row">
        {formats.map((format) => (
          <button
            key={format}
            type="button"
            className={`btn btn-secondary ${small ? "btn-small" : ""}`}
            disabled={disabled || Boolean(busy)}
            title={disabled ? title : undefined}
            onClick={() => run(format)}
          >
            <Download size={15} />{" "}
            {busy === format
              ? "Đang xuất..."
              : `${prefix} ${FORMAT_LABEL[format] || format}`}
          </button>
        ))}
      </div>
      <Alert onClose={error ? () => setError(null) : undefined}>
        {error?.message}
      </Alert>
      <Alert tone="success" onClose={done ? () => setDone("") : undefined}>
        {done}
      </Alert>
    </>
  );
}
