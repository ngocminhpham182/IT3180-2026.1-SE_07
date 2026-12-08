import React, { useEffect, useLayoutEffect, useRef, useState } from "react";
import { createPortal } from "react-dom";
import { CalendarDays, ChevronLeft, ChevronRight } from "lucide-react";

const WEEKDAYS = ["T2", "T3", "T4", "T5", "T6", "T7", "CN"];
const MONTHS = [
  "Tháng 1",
  "Tháng 2",
  "Tháng 3",
  "Tháng 4",
  "Tháng 5",
  "Tháng 6",
  "Tháng 7",
  "Tháng 8",
  "Tháng 9",
  "Tháng 10",
  "Tháng 11",
  "Tháng 12",
];
const SHORT_MONTHS = [
  "Thg 1",
  "Thg 2",
  "Thg 3",
  "Thg 4",
  "Thg 5",
  "Thg 6",
  "Thg 7",
  "Thg 8",
  "Thg 9",
  "Thg 10",
  "Thg 11",
  "Thg 12",
];

const pad = (n) => String(n).padStart(2, "0");

function todayIso() {
  const now = new Date();
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}

function isValidYmd(y, m, d) {
  if (y < 1900 || y > 2100 || m < 1 || m > 12 || d < 1 || d > 31) return false;
  const dt = new Date(Date.UTC(y, m - 1, d));
  return (
    dt.getUTCFullYear() === y &&
    dt.getUTCMonth() === m - 1 &&
    dt.getUTCDate() === d
  );
}

function parseIsoDate(v) {
  if (typeof v !== "string") return null;
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(v.trim());
  if (!m) return null;
  const y = +m[1];
  const mo = +m[2];
  const d = +m[3];
  return isValidYmd(y, mo, d) ? { year: y, month: mo, day: d } : null;
}

function parseIsoMonth(v) {
  if (typeof v !== "string") return null;
  const m = /^(\d{4})-(\d{2})$/.exec(v.trim());
  if (!m) return null;
  const y = +m[1];
  const mo = +m[2];
  return y >= 1900 && y <= 2100 && mo >= 1 && mo <= 12
    ? { year: y, month: mo }
    : null;
}

function parseDateInput(raw) {
  const s = raw.trim();
  if (!s) return "";
  const iso = parseIsoDate(s);
  if (iso) return `${iso.year}-${pad(iso.month)}-${pad(iso.day)}`;
  const vn = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(s);
  if (vn) {
    const d = +vn[1];
    const mo = +vn[2];
    const y = +vn[3];
    if (isValidYmd(y, mo, d)) return `${y}-${pad(mo)}-${pad(d)}`;
  }
  return null;
}

function parseMonthInput(raw) {
  const s = raw.trim();
  if (!s) return "";
  const iso = parseIsoMonth(s);
  if (iso) return `${iso.year}-${pad(iso.month)}`;
  const vn = /^(\d{1,2})\/(\d{4})$/.exec(s);
  if (vn) {
    const mo = +vn[1];
    const y = +vn[2];
    if (y >= 1900 && y <= 2100 && mo >= 1 && mo <= 12)
      return `${y}-${pad(mo)}`;
  }
  return null;
}

function formatDisplay(value, mode) {
  if (!value) return "";
  if (mode === "month") {
    const parsed = parseIsoMonth(value);
    return parsed ? `${pad(parsed.month)}/${parsed.year}` : value;
  }
  const parsed = parseIsoDate(value);
  return parsed
    ? `${pad(parsed.day)}/${pad(parsed.month)}/${parsed.year}`
    : value;
}

function buildCalendarDays(year, month) {
  const firstDow = (new Date(year, month - 1, 1).getDay() + 6) % 7; // Mon=0..Sun=6
  const daysInMonth = new Date(year, month, 0).getDate();
  const prevMonthDays = new Date(year, month - 1, 0).getDate();
  const prevYear = month === 1 ? year - 1 : year;
  const prevMonth = month === 1 ? 12 : month - 1;
  const nextYear = month === 12 ? year + 1 : year;
  const nextMonth = month === 12 ? 1 : month + 1;
  const cells = [];

  for (let i = firstDow - 1; i >= 0; i--) {
    const d = prevMonthDays - i;
    cells.push({
      iso: `${prevYear}-${pad(prevMonth)}-${pad(d)}`,
      day: d,
      outside: true,
    });
  }
  for (let d = 1; d <= daysInMonth; d++) {
    cells.push({
      iso: `${year}-${pad(month)}-${pad(d)}`,
      day: d,
      outside: false,
    });
  }
  let nextDay = 1;
  while (cells.length < 42) {
    cells.push({
      iso: `${nextYear}-${pad(nextMonth)}-${pad(nextDay)}`,
      day: nextDay,
      outside: true,
    });
    nextDay++;
  }
  return cells;
}

export default function DatePicker({
  name,
  id,
  type = "date",
  value,
  onChange,
  min,
  max,
  disabled = false,
  required = false,
  error,
  placeholder,
  className = "",
  ...rest
}) {
  const mode = type === "month" ? "month" : "date";
  const controlled = value !== undefined;
  const [internalVal, setInternalVal] = useState(controlled ? value || "" : "");
  const currentVal = controlled ? value || "" : internalVal;

  const [draft, setDraft] = useState(() => formatDisplay(currentVal, mode));
  const [open, setOpen] = useState(false);
  const [coords, setCoords] = useState({ top: 0, left: 0 });

  const today = todayIso();
  const todayParts = parseIsoDate(today);

  const initialView = () => {
    const p =
      mode === "month"
        ? parseIsoMonth(currentVal)
        : parseIsoDate(currentVal);
    if (p) return { year: p.year, month: p.month };
    const maxP = mode === "month" ? parseIsoMonth(max) : parseIsoDate(max);
    if (maxP && today > max) return { year: maxP.year, month: maxP.month };
    return { year: todayParts.year, month: todayParts.month };
  };

  const [view, setView] = useState(initialView);
  const wrapRef = useRef(null);
  const popupRef = useRef(null);

  useEffect(() => {
    setDraft(formatDisplay(currentVal, mode));
  }, [currentVal, mode]);

  const emit = (nextIso) => {
    if (!controlled) setInternalVal(nextIso);
    setDraft(formatDisplay(nextIso, mode));
    onChange?.({
      target: { name: name || id || "", value: nextIso },
      currentTarget: { name: name || id || "", value: nextIso },
    });
  };

  const openPopup = () => {
    if (disabled) return;
    setView(initialView());
    setOpen(true);
  };

  useLayoutEffect(() => {
    if (!open || !wrapRef.current) return;
    const updatePosition = () => {
      if (!wrapRef.current) return;
      const rect = wrapRef.current.getBoundingClientRect();
      const popWidth = 296;
      const popHeight = mode === "month" ? 260 : 332;
      const spaceBelow = window.innerHeight - rect.bottom;
      const showAbove = spaceBelow < popHeight && rect.top > spaceBelow;
      const top = showAbove
        ? Math.max(8, rect.top - popHeight - 6)
        : Math.min(window.innerHeight - popHeight - 8, rect.bottom + 6);
      const left = Math.max(
        8,
        Math.min(rect.left, window.innerWidth - popWidth - 8),
      );
      setCoords({ top, left });
    };
    updatePosition();
    window.addEventListener("resize", updatePosition);
    window.addEventListener("scroll", updatePosition, true);
    return () => {
      window.removeEventListener("resize", updatePosition);
      window.removeEventListener("scroll", updatePosition, true);
    };
  }, [open, mode]);

  useEffect(() => {
    if (!open) return;
    const onMouseDown = (e) => {
      if (
        wrapRef.current?.contains(e.target) ||
        popupRef.current?.contains(e.target)
      ) {
        return;
      }
      setOpen(false);
    };
    const onKeyDown = (e) => {
      if (e.key === "Escape") {
        e.preventDefault();
        e.stopPropagation();
        setOpen(false);
      }
    };
    document.addEventListener("mousedown", onMouseDown);
    window.addEventListener("keydown", onKeyDown, true);
    return () => {
      document.removeEventListener("mousedown", onMouseDown);
      window.removeEventListener("keydown", onKeyDown, true);
    };
  }, [open]);

  const handleInputChange = (e) => {
    const raw = e.target.value;
    setDraft(raw);
    const parsed =
      mode === "month" ? parseMonthInput(raw) : parseDateInput(raw);
    if (parsed !== null) {
      if (!controlled) setInternalVal(parsed);
      onChange?.({
        target: { name: name || id || "", value: parsed },
        currentTarget: { name: name || id || "", value: parsed },
      });
      if (parsed) {
        const vp =
          mode === "month" ? parseIsoMonth(parsed) : parseIsoDate(parsed);
        if (vp) setView({ year: vp.year, month: vp.month });
      }
    }
  };

  const handleBlur = () => {
    const parsed =
      mode === "month" ? parseMonthInput(draft) : parseDateInput(draft);
    if (parsed === null) {
      setDraft(formatDisplay(currentVal, mode));
    } else {
      setDraft(formatDisplay(parsed, mode));
    }
  };

  const minYear = Math.max(
    1900,
    min && /^\d{4}/.test(min) ? Number(min.slice(0, 4)) : 1900,
  );
  const maxYear = Math.min(
    2100,
    max && /^\d{4}/.test(max)
      ? Number(max.slice(0, 4))
      : todayParts.year + 20,
  );
  const years = [];
  for (let y = maxYear; y >= minYear; y--) years.push(y);
  if (!years.includes(view.year)) {
    years.push(view.year);
    years.sort((a, b) => b - a);
  }

  const isDateDisabled = (iso) => {
    if (min && iso < min) return true;
    if (max && iso > max) return true;
    return false;
  };

  const shiftMonth = (delta) => {
    setView((v) => {
      let m = v.month + delta;
      let y = v.year;
      if (m < 1) {
        m = 12;
        y -= 1;
      } else if (m > 12) {
        m = 1;
        y += 1;
      }
      return { year: Math.max(1900, Math.min(2100, y)), month: m };
    });
  };

  const todayMonthIso = `${todayParts.year}-${pad(todayParts.month)}`;
  const todayDisabled =
    mode === "month"
      ? (min && todayMonthIso < min.slice(0, 7)) ||
        (max && todayMonthIso > max.slice(0, 7))
      : isDateDisabled(today);

  const inputClasses = [error ? "invalid" : "", "datepicker-input", className]
    .filter(Boolean)
    .join(" ");

  return (
    <div className="datepicker-wrap" ref={wrapRef}>
      <input
        {...rest}
        id={id || name}
        name={name}
        type="text"
        inputMode="numeric"
        autoComplete="off"
        disabled={disabled}
        required={required}
        aria-invalid={Boolean(error)}
        placeholder={placeholder || (mode === "month" ? "mm/yyyy" : "dd/mm/yyyy")}
        className={inputClasses}
        value={draft}
        onChange={handleInputChange}
        onBlur={handleBlur}
        onClick={openPopup}
      />
      <button
        type="button"
        className="datepicker-trigger"
        disabled={disabled}
        tabIndex={-1}
        aria-label={mode === "month" ? "Mở lịch chọn tháng" : "Mở lịch chọn ngày"}
        onClick={() => (open ? setOpen(false) : openPopup())}
      >
        <CalendarDays size={16} />
      </button>
      {open &&
        createPortal(
          <div
            ref={popupRef}
            className="datepicker-popover"
            role="dialog"
            aria-label={mode === "month" ? "Chọn tháng" : "Chọn ngày"}
            style={{ top: coords.top, left: coords.left }}
          >
            <div className="datepicker-head">
              <button
                type="button"
                className="datepicker-nav"
                aria-label={mode === "month" ? "Năm trước" : "Tháng trước"}
                onClick={() =>
                  mode === "month"
                    ? setView((v) => ({ ...v, year: Math.max(1900, v.year - 1) }))
                    : shiftMonth(-1)
                }
              >
                <ChevronLeft size={16} />
              </button>
              <div className="datepicker-selects">
                {mode === "date" && (
                  <select
                    aria-label="Chọn tháng"
                    value={view.month}
                    onChange={(e) =>
                      setView((v) => ({ ...v, month: Number(e.target.value) }))
                    }
                  >
                    {MONTHS.map((label, idx) => (
                      <option key={idx + 1} value={idx + 1}>
                        {label}
                      </option>
                    ))}
                  </select>
                )}
                <select
                  aria-label="Chọn năm"
                  value={view.year}
                  onChange={(e) =>
                    setView((v) => ({ ...v, year: Number(e.target.value) }))
                  }
                >
                  {years.map((y) => (
                    <option key={y} value={y}>
                      {y}
                    </option>
                  ))}
                </select>
              </div>
              <button
                type="button"
                className="datepicker-nav"
                aria-label={mode === "month" ? "Năm sau" : "Tháng sau"}
                onClick={() =>
                  mode === "month"
                    ? setView((v) => ({ ...v, year: Math.min(2100, v.year + 1) }))
                    : shiftMonth(1)
                }
              >
                <ChevronRight size={16} />
              </button>
            </div>

            {mode === "date" ? (
              <>
                <div className="datepicker-weekdays">
                  {WEEKDAYS.map((w) => (
                    <span key={w}>{w}</span>
                  ))}
                </div>
                <div className="datepicker-grid">
                  {buildCalendarDays(view.year, view.month).map((cell) => {
                    const selected = currentVal === cell.iso;
                    const isToday = cell.iso === today;
                    const dis = isDateDisabled(cell.iso);
                    return (
                      <button
                        key={cell.iso}
                        type="button"
                        disabled={dis}
                        className={[
                          "datepicker-day",
                          cell.outside ? "outside" : "",
                          selected ? "selected" : "",
                          isToday ? "today" : "",
                        ]
                          .filter(Boolean)
                          .join(" ")}
                        onClick={() => {
                          emit(cell.iso);
                          setOpen(false);
                        }}
                      >
                        {cell.day}
                      </button>
                    );
                  })}
                </div>
              </>
            ) : (
              <div className="datepicker-month-grid">
                {SHORT_MONTHS.map((label, idx) => {
                  const mIso = `${view.year}-${pad(idx + 1)}`;
                  const selected = currentVal === mIso;
                  const isCurrent = mIso === todayMonthIso;
                  return (
                    <button
                      key={mIso}
                      type="button"
                      className={[
                        "datepicker-month",
                        selected ? "selected" : "",
                        isCurrent ? "today" : "",
                      ]
                        .filter(Boolean)
                        .join(" ")}
                      onClick={() => {
                        emit(mIso);
                        setOpen(false);
                      }}
                    >
                      {label}
                    </button>
                  );
                })}
              </div>
            )}

            <div className="datepicker-foot">
              <button
                type="button"
                className="datepicker-action"
                disabled={todayDisabled}
                onClick={() => {
                  emit(mode === "month" ? todayMonthIso : today);
                  setOpen(false);
                }}
              >
                {mode === "month" ? "Tháng này" : "Hôm nay"}
              </button>
              <button
                type="button"
                className="datepicker-action muted"
                onClick={() => {
                  emit("");
                  setOpen(false);
                }}
              >
                Xóa
              </button>
            </div>
          </div>,
          document.body,
        )}
    </div>
  );
}

const DAYS_OF_MONTH = Array.from({ length: 28 }, (_, i) => i + 1);

function formatDayOfMonth(v) {
  if (v === "" || v === null || v === undefined) return "";
  const n = Number(v);
  return Number.isInteger(n) && n >= 1 && n <= 28 ? `Ngày ${n}` : String(v);
}

function parseDayOfMonth(raw) {
  const s = String(raw ?? "").trim();
  if (!s) return "";
  const m = /^(?:ngày\s*)?(\d{1,2})$/i.exec(s);
  if (!m) return null;
  const n = Number(m[1]);
  return n >= 1 && n <= 28 ? String(n) : null;
}

export function DayOfMonthPicker({
  name,
  id,
  value,
  onChange,
  disabled = false,
  required = false,
  error,
  placeholder = "Chọn ngày (1–28)",
  className = "",
  ...rest
}) {
  const controlled = value !== undefined;
  const [internalVal, setInternalVal] = useState(
    controlled ? String(value ?? "") : "",
  );
  const currentVal = controlled ? String(value ?? "") : internalVal;

  const [draft, setDraft] = useState(() => formatDayOfMonth(currentVal));
  const [open, setOpen] = useState(false);
  const [coords, setCoords] = useState({ top: 0, left: 0 });
  const wrapRef = useRef(null);
  const popupRef = useRef(null);

  useEffect(() => {
    setDraft(formatDayOfMonth(currentVal));
  }, [currentVal]);

  const emit = (nextVal) => {
    if (!controlled) setInternalVal(nextVal);
    setDraft(formatDayOfMonth(nextVal));
    onChange?.({
      target: { name: name || id || "", value: nextVal },
      currentTarget: { name: name || id || "", value: nextVal },
    });
  };

  useLayoutEffect(() => {
    if (!open || !wrapRef.current) return;
    const updatePosition = () => {
      if (!wrapRef.current) return;
      const rect = wrapRef.current.getBoundingClientRect();
      const popWidth = 280;
      const popHeight = 250;
      const spaceBelow = window.innerHeight - rect.bottom;
      const showAbove = spaceBelow < popHeight && rect.top > spaceBelow;
      const top = showAbove
        ? Math.max(8, rect.top - popHeight - 6)
        : Math.min(window.innerHeight - popHeight - 8, rect.bottom + 6);
      const left = Math.max(
        8,
        Math.min(rect.left, window.innerWidth - popWidth - 8),
      );
      setCoords({ top, left });
    };
    updatePosition();
    window.addEventListener("resize", updatePosition);
    window.addEventListener("scroll", updatePosition, true);
    return () => {
      window.removeEventListener("resize", updatePosition);
      window.removeEventListener("scroll", updatePosition, true);
    };
  }, [open]);

  useEffect(() => {
    if (!open) return;
    const onMouseDown = (e) => {
      if (
        wrapRef.current?.contains(e.target) ||
        popupRef.current?.contains(e.target)
      ) {
        return;
      }
      setOpen(false);
    };
    const onKeyDown = (e) => {
      if (e.key === "Escape") {
        e.preventDefault();
        e.stopPropagation();
        setOpen(false);
      }
    };
    document.addEventListener("mousedown", onMouseDown);
    window.addEventListener("keydown", onKeyDown, true);
    return () => {
      document.removeEventListener("mousedown", onMouseDown);
      window.removeEventListener("keydown", onKeyDown, true);
    };
  }, [open]);

  const inputClasses = [error ? "invalid" : "", "datepicker-input", className]
    .filter(Boolean)
    .join(" ");

  return (
    <div className="datepicker-wrap" ref={wrapRef}>
      <input
        {...rest}
        id={id || name}
        name={name}
        type="text"
        inputMode="numeric"
        autoComplete="off"
        disabled={disabled}
        required={required}
        aria-invalid={Boolean(error)}
        placeholder={placeholder}
        className={inputClasses}
        value={draft}
        onChange={(e) => {
          const raw = e.target.value;
          setDraft(raw);
          const parsed = parseDayOfMonth(raw);
          if (parsed !== null) {
            if (!controlled) setInternalVal(parsed);
            onChange?.({
              target: { name: name || id || "", value: parsed },
              currentTarget: { name: name || id || "", value: parsed },
            });
          }
        }}
        onBlur={() => {
          const parsed = parseDayOfMonth(draft);
          setDraft(
            formatDayOfMonth(parsed === null ? currentVal : parsed),
          );
        }}
        onClick={() => {
          if (!disabled) setOpen(true);
        }}
      />
      <button
        type="button"
        className="datepicker-trigger"
        disabled={disabled}
        tabIndex={-1}
        aria-label="Mở bảng chọn ngày trong tháng"
        onClick={() => {
          if (!disabled) setOpen((v) => !v);
        }}
      >
        <CalendarDays size={16} />
      </button>
      {open &&
        createPortal(
          <div
            ref={popupRef}
            className="datepicker-popover datepicker-popover-compact"
            role="dialog"
            aria-label="Chọn ngày trong tháng"
            style={{ top: coords.top, left: coords.left }}
          >
            <div className="datepicker-head">
              <span className="datepicker-title">
                Chọn ngày trong tháng (1–28)
              </span>
            </div>
            <div className="datepicker-grid">
              {DAYS_OF_MONTH.map((day) => {
                const selected = Number(currentVal) === day;
                return (
                  <button
                    key={day}
                    type="button"
                    className={`datepicker-day ${selected ? "selected" : ""}`}
                    onClick={() => {
                      emit(String(day));
                      setOpen(false);
                    }}
                  >
                    {day}
                  </button>
                );
              })}
            </div>
            <div className="datepicker-foot datepicker-foot-end">
              <button
                type="button"
                className="datepicker-action muted"
                onClick={() => {
                  emit("");
                  setOpen(false);
                }}
              >
                Xóa
              </button>
            </div>
          </div>,
          document.body,
        )}
    </div>
  );
}
