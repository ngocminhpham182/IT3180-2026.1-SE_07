import React from "react";
import { Link } from "react-router-dom";
import { ArrowUpRight, CalendarDays, RefreshCw } from "lucide-react";

export const number = (value) =>
  value == null ? "—" : Number(value).toLocaleString("vi-VN");

/** Số tiền rút gọn: 1,5 triệu / 2,3 tỷ. */
export const currency = (value) => {
  if (value == null) return "—";
  const amount = Number(value);
  const divisor =
    Math.abs(amount) >= 1e9 ? 1e9 : Math.abs(amount) >= 1e6 ? 1e6 : 1;
  const unit = divisor === 1e9 ? " tỷ" : divisor === 1e6 ? " triệu" : "";
  return (
    (amount / divisor).toLocaleString("vi-VN", { maximumFractionDigits: 2 }) +
    unit
  );
};

/** Số tiền đầy đủ kèm "đ". */
export const money = (value) =>
  value == null ? "—" : `${Number(value).toLocaleString("vi-VN")}đ`;

export function vietnamNow(date = new Date()) {
  const part = (opts) =>
    Number(
      new Intl.DateTimeFormat("en", {
        ...opts,
        timeZone: "Asia/Ho_Chi_Minh",
      }).format(date),
    );
  return {
    date,
    year: part({ year: "numeric" }),
    month: part({ month: "numeric" }),
  };
}

/** Chạy nhiều request song song; request lỗi không làm hỏng cả trang. */
export async function settle(jobs) {
  const keys = Object.keys(jobs);
  const results = await Promise.allSettled(keys.map((key) => jobs[key]));
  const output = { failed: [] };
  keys.forEach((key, i) => {
    if (results[i].status === "fulfilled") output[key] = results[i].value;
    else output.failed.push(key);
  });
  return output;
}

export function DashHeading({
  eyebrow,
  title,
  description,
  date,
  loading,
  onReload,
  children,
}) {
  return (
    <header className="dash-heading">
      <div>
        <div className="dash-eyebrow">{eyebrow}</div>
        <h1>{title}</h1>
        <p>{description}</p>
      </div>
      <div className="dash-heading-actions">
        <span className="dash-date">
          <CalendarDays size={15} />
          {new Intl.DateTimeFormat("vi-VN", {
            dateStyle: "long",
            timeZone: "Asia/Ho_Chi_Minh",
          }).format(date)}
        </span>
        <button
          className="dash-refresh"
          onClick={onReload}
          disabled={loading}
          aria-label="Tải lại dashboard"
        >
          <RefreshCw size={16} />
        </button>
        {children}
      </div>
    </header>
  );
}

export function LoadNotes({ loading, failed, onReload }) {
  return (
    <>
      {loading && (
        <p className="dash-feedback" role="status">
          Đang tải số liệu dashboard…
        </p>
      )}
      {!!failed?.length && (
        <div className="dash-feedback" role="alert">
          Một số số liệu chưa tải được. Vui lòng kiểm tra kết nối và thử tải
          lại. <button onClick={onReload}>Thử lại</button>
        </div>
      )}
    </>
  );
}

/** Hàng thẻ tổng quan; `columns` quyết định số thẻ trên một hàng ở màn hình rộng. */
export function StatTiles({ tiles, loading, columns = 4 }) {
  return (
    <div className={`dash-stats dash-stats-${columns}`}>
      {tiles.map(({ icon: Icon, tone, ...tile }) => (
        <Link
          key={tile.label}
          className={`dash-stat${tone ? ` dash-stat-${tone}` : ""}`}
          to={tile.to}
        >
          <div className="dash-stat-label">
            {tile.label}
            <span className="dash-stat-icon">
              <Icon size={20} />
            </span>
          </div>
          <div className="dash-stat-value">
            {loading ? "…" : tile.value}
            {tile.unit && <span>{tile.unit}</span>}
          </div>
          <div className="dash-stat-note">
            {tile.note}
            <ArrowUpRight size={14} />
          </div>
        </Link>
      ))}
    </div>
  );
}

export function Section({ title, subtitle, action, children, className = "" }) {
  return (
    <section className={`dash-panel ${className}`}>
      <div className="dash-panel-head">
        <div>
          <h2>{title}</h2>
          {subtitle && <p>{subtitle}</p>}
        </div>
        {action}
      </div>
      {children}
    </section>
  );
}

export function Legend({ series }) {
  return (
    <div className="dash-legend">
      {series.map((s) => (
        <span key={s.key}>
          <i style={{ background: s.color }} />
          {s.label}
        </span>
      ))}
    </div>
  );
}

/**
 * Biểu đồ cột nhóm. `items`: [{ label, [series.key]: số }]; `format` định dạng nhãn trục,
 * `scale` chia giá trị trước khi vẽ trục (vd. 1e6 để hiển thị theo triệu).
 */
export function GroupedBarChart({
  items,
  series,
  ariaLabel,
  empty = "Chưa có số liệu.",
  scale = 1,
}) {
  const values = items.flatMap((i) => series.map((s) => Number(i[s.key]) || 0));
  if (!items.length || !values.some((v) => v > 0))
    return <div className="dash-empty">{empty}</div>;
  const max = Math.max(1, ...values) / scale;
  const magnitude = Math.max(1, 10 ** Math.floor(Math.log10(max)));
  const ceiling = Math.max(1, Math.ceil(max / magnitude) * magnitude);
  const width = 680,
    height = 214,
    left = 56,
    bottom = 178,
    plot = 144,
    step = (width - left - 15) / items.length;
  const bar = Math.min(22, (step * 0.72) / series.length);
  const groupWidth = bar * series.length + 4 * (series.length - 1);
  return (
    <svg
      className="dash-chart"
      viewBox={`0 0 ${width} ${height}`}
      role="img"
      aria-label={ariaLabel}
    >
      {[0, 1, 2, 3, 4].map((i) => (
        <g key={i}>
          <line
            x1={left}
            y1={bottom - (i * plot) / 4}
            x2={width - 15}
            y2={bottom - (i * plot) / 4}
            stroke="var(--bm-border)"
            strokeDasharray="3 4"
          />
          <text x={left - 10} y={bottom - (i * plot) / 4 + 4} textAnchor="end">
            {number(Math.round(((ceiling * i) / 4) * 100) / 100)}
          </text>
        </g>
      ))}
      {items.map((item, i) => {
        const x0 = left + i * step + (step - groupWidth) / 2;
        return (
          <g key={item.label}>
            <title>
              {item.label}:{" "}
              {series
                .map((s) => `${s.label} ${number(item[s.key] || 0)}`)
                .join(" · ")}
            </title>
            {series.map((s, j) => {
              const h = ((Number(item[s.key]) || 0) / scale / ceiling) * plot;
              return (
                <rect
                  key={s.key}
                  x={x0 + j * (bar + 4)}
                  y={bottom - h}
                  width={bar}
                  height={h}
                  rx="3"
                  fill={s.color}
                />
              );
            })}
            <text x={x0 + groupWidth / 2} y={bottom + 22} textAnchor="middle">
              {item.label}
            </text>
          </g>
        );
      })}
    </svg>
  );
}

/** Biểu đồ tròn (dạng vành khuyên) kèm chú thích giá trị và tỷ lệ. */
export function DonutChart({
  segments,
  centerLabel,
  centerValue,
  ariaLabel,
  format = number,
  empty = "Chưa có số liệu.",
}) {
  const total = segments.reduce((sum, s) => sum + (Number(s.value) || 0), 0);
  if (!total) return <div className="dash-empty">{empty}</div>;
  const circumference = 2 * Math.PI * 48;
  let offset = 0;
  return (
    <div className="dash-payment">
      <div className="dash-donut">
        <svg viewBox="0 0 120 120" role="img" aria-label={ariaLabel}>
          <circle
            cx="60"
            cy="60"
            r="48"
            fill="none"
            stroke="var(--bm-soft)"
            strokeWidth="17"
          />
          {segments.map((s) => {
            const length = ((Number(s.value) || 0) / total) * circumference;
            const start = offset;
            offset += length;
            return (
              <circle
                key={s.label}
                cx="60"
                cy="60"
                r="48"
                fill="none"
                stroke={s.color}
                strokeWidth="17"
                strokeDasharray={`${length} ${circumference - length}`}
                strokeDashoffset={-start}
                transform="rotate(-90 60 60)"
              >
                <title>
                  {s.label}: {format(s.value)}
                </title>
              </circle>
            );
          })}
        </svg>
        <div>
          <strong>{centerValue ?? number(total)}</strong>
          <span>{centerLabel}</span>
        </div>
      </div>
      <div className="dash-payment-legend">
        {segments.map((s) => (
          <div key={s.label}>
            <span>
              <i style={{ background: s.color }} />
              {s.label}
            </span>
            <strong>
              {format(s.value)}{" "}
              <small>
                ({Math.round(((Number(s.value) || 0) / total) * 1000) / 10}%)
              </small>
            </strong>
          </div>
        ))}
      </div>
    </div>
  );
}

/** Bảng màu dùng chung cho các biểu đồ (theo biến màu của theme sáng/tối). */
export const CHART = {
  primary: "var(--bm-navy)",
  secondary: "var(--bm-blue)",
  tertiary: "var(--bm-ice)",
  warning: "var(--bm-warning)",
  danger: "var(--bm-danger)",
  success: "var(--bm-success)",
  muted: "var(--bm-muted)",
};
