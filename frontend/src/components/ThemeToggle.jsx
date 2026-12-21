import React, { useEffect, useState } from "react";
import { Moon, Sun } from "lucide-react";
import "./ThemeToggle.css";

const KEY = "bluemoon_theme";
const preferredTheme = () => {
  try {
    const saved = localStorage.getItem(KEY);
    if (saved === "dark" || saved === "light") return saved;
  } catch {}
  return window.matchMedia?.("(prefers-color-scheme: dark)").matches
    ? "dark"
    : "light";
};
function applyTheme(theme) {
  document.documentElement.dataset.theme = theme;
  document
    .querySelector('meta[name="theme-color"]')
    ?.setAttribute("content", theme === "dark" ? "#141d24" : "#f4f7fa");
}
export default function ThemeToggle() {
  const [theme, setTheme] = useState(
    () => document.documentElement.dataset.theme || preferredTheme(),
  );
  useEffect(() => {
    const sync = () => {
      const next = preferredTheme();
      applyTheme(next);
      setTheme(next);
    };
    const storage = (event) => {
      if (event.key === KEY || event.key === null) sync();
    };
    const media = window.matchMedia?.("(prefers-color-scheme: dark)");
    window.addEventListener("storage", storage);
    media?.addEventListener("change", sync);
    return () => {
      window.removeEventListener("storage", storage);
      media?.removeEventListener("change", sync);
    };
  }, []);
  const dark = theme === "dark";
  return (
    <button
      type="button"
      role="switch"
      aria-checked={dark}
      aria-label="Chế độ tối"
      title={dark ? "Chuyển sang chế độ sáng" : "Chuyển sang chế độ tối"}
      className="theme-toggle"
      onClick={() => {
        const next = dark ? "light" : "dark";
        applyTheme(next);
        setTheme(next);
        try {
          localStorage.setItem(KEY, next);
        } catch {}
      }}
    >
      <span className="theme-toggle-label">
        {dark ? "Dark mode" : "Light mode"}
      </span>
      <span className="theme-toggle-track" aria-hidden="true">
        <Sun size={13} />
        <Moon size={13} />
        <span className="theme-toggle-thumb" />
      </span>
    </button>
  );
}
