import React, { useState } from "react";
import {
  Eye,
  EyeOff,
  ArrowRight,
  Building2,
  UserRound,
  LockKeyhole,
  MoonStar,
} from "lucide-react";
import { useNavigate } from "react-router-dom";
import { useAuth, homeForRoles } from "../auth/AuthContext";
import { Alert, Field, TextInput } from "../components/UI";
import { ApiError } from "../api/http";
import "./LoginPage.css";
import ThemeToggle from "../components/ThemeToggle";

function BrandMark() {
  return (
    <span className="login-brand-mark" aria-hidden="true">
      <MoonStar className="login-moon" />
      <Building2 className="login-building" />
    </span>
  );
}

function savedUsername() {
  try {
    return localStorage.getItem("bluemoon_remembered_username") || "";
  } catch {
    return "";
  }
}

export default function LoginPage() {
  const { login, notice, setNotice } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState(() => ({
    username: savedUsername(),
    password: "",
  }));
  const [remember, setRemember] = useState(() => Boolean(savedUsername()));
  const [showSupport, setShowSupport] = useState(false);
  const [showPass, setShowPass] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);

  const submit = async (e) => {
    e.preventDefault();
    if (busy) return;
    setError(null);
    if (!form.username.trim() || !form.password) {
      setError({
        message: "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.",
        fields: {
          username: !form.username.trim() ? "Nhập tên đăng nhập." : undefined,
          password: !form.password ? "Nhập mật khẩu." : undefined,
        },
      });
      return;
    }
    setBusy(true);
    try {
      const user = await login({
        username: form.username.trim(),
        password: form.password,
      });
      try {
        if (remember)
          localStorage.setItem(
            "bluemoon_remembered_username",
            form.username.trim(),
          );
        else localStorage.removeItem("bluemoon_remembered_username");
      } catch {
        /* Login remains available when browser storage is restricted. */
      }
      navigate(homeForRoles(user.roles), { replace: true });
    } catch (err) {
      const data = err instanceof ApiError ? err : { message: err.message };
      setError(data);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="login-shell">
      <div className="login-theme-toggle">
        <ThemeToggle />
      </div>
      <section className="login-intro">
        <div className="login-logo">
          <BrandMark />
          <div>
            <strong>BlueMoon</strong>
            <span>HỆ THỐNG QUẢN LÝ CHUNG CƯ</span>
          </div>
        </div>
        <svg
          className="login-waves"
          viewBox="0 0 700 320"
          fill="none"
          preserveAspectRatio="none"
          aria-hidden="true"
        >
          {Array.from({ length: 18 }, (_, i) => (
            <path
              key={i}
              d={`M -40 ${30 + i * 9} C 220 ${380 - i * 5}, 350 ${190 + i * 4}, 740 ${100 + i * 8}`}
            />
          ))}
        </svg>
        <img
          className="login-residences"
          src="/images/login-residences.png"
          alt=""
        />
      </section>
      <section className="login-card-wrap">
        <div className="login-card">
          <div className="login-card-icon">
            <BrandMark />
          </div>
          <h2>Đăng nhập</h2>
          <p className="subtle">
            Vui lòng sử dụng tài khoản do Ban quản trị cấp.
          </p>
          {notice && (
            <Alert tone="info" onClose={() => setNotice("")}>
              {notice}
            </Alert>
          )}
          {error && <Alert>{error.message}</Alert>}
          <form onSubmit={submit} noValidate>
            <Field
              label="Tên đăng nhập"
              name="username"
              error={error?.fields?.username}
              required
            >
              <div className="login-input-wrap">
                <UserRound
                  className="login-input-icon"
                  size={19}
                  aria-hidden="true"
                />
                <TextInput
                  name="username"
                  autoComplete="username"
                  placeholder="Nhập tên đăng nhập (VD: bqt01)"
                  required
                  error={error?.fields?.username}
                  aria-describedby={
                    error?.fields?.username ? "username-error" : undefined
                  }
                  value={form.username}
                  maxLength={100}
                  disabled={busy}
                  onChange={(e) => {
                    setError(null);
                    setForm((f) => ({ ...f, username: e.target.value }));
                  }}
                />
              </div>
            </Field>
            <Field
              label="Mật khẩu"
              name="password"
              error={error?.fields?.password}
              required
            >
              <div className="password-wrap login-input-wrap">
                <span className="login-password-hint">
                  {showPass ? "Ẩn mật khẩu" : "Hiển thị mật khẩu"}
                </span>
                <LockKeyhole
                  className="login-input-icon"
                  size={19}
                  aria-hidden="true"
                />
                <TextInput
                  required
                  error={error?.fields?.password}
                  aria-describedby={
                    error?.fields?.password ? "password-error" : undefined
                  }
                  name="password"
                  autoComplete="current-password"
                  maxLength={128}
                  disabled={busy}
                  placeholder="Nhập mật khẩu của bạn"
                  type={showPass ? "text" : "password"}
                  value={form.password}
                  onChange={(e) =>
                    setForm((f) => ({ ...f, password: e.target.value }))
                  }
                />
                <button
                  type="button"
                  aria-label={showPass ? "Ẩn mật khẩu" : "Hiện mật khẩu"}
                  aria-pressed={showPass}
                  onClick={() => setShowPass((s) => !s)}
                >
                  {showPass ? <EyeOff size={19} /> : <Eye size={19} />}
                </button>
              </div>
            </Field>
            <div className="login-options">
              <label className="login-remember">
                <input
                  type="checkbox"
                  checked={remember}
                  disabled={busy}
                  onChange={(e) => {
                    setRemember(e.target.checked);
                    if (!e.target.checked) {
                      try {
                        localStorage.removeItem("bluemoon_remembered_username");
                      } catch {}
                    }
                  }}
                />
                Ghi nhớ tên đăng nhập
              </label>
              <button
                type="button"
                className="login-help"
                onClick={() => setShowSupport((value) => !value)}
                aria-expanded={showSupport}
                aria-controls="login-help-message"
              >
                Quên mật khẩu?
              </button>
            </div>
            {showSupport && (
              <div
                id="login-help-message"
                className="login-help-message"
                role="status"
              >
                Vui lòng liên hệ Ban quản trị chung cư để được cấp lại mật khẩu.
              </div>
            )}
            <button
              disabled={busy}
              type="submit"
              className="btn btn-primary btn-block"
              aria-label="Đăng nhập"
            >
              {busy ? "Đang đăng nhập..." : "Đăng nhập vào hệ thống"}{" "}
              <ArrowRight size={18} />
            </button>
          </form>
          <div className="login-support">
            Chưa có tài khoản? <span>Liên hệ Ban quản trị chung cư</span> để
            được hỗ trợ.
          </div>
        </div>
        <div className="login-copyright">
          © BlueMoon · Hệ thống quản lý chung cư thông minh
        </div>
      </section>
    </div>
  );
}
