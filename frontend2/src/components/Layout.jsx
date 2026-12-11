import React, { useEffect, useState } from "react";
import {
  Link,
  NavLink,
  Outlet,
  useLocation,
  useNavigate,
} from "react-router-dom";
import {
  Bell,
  Building2,
  DoorOpen,
  House,
  KeyRound,
  Landmark,
  LayoutDashboard,
  Megaphone,
  Menu,
  QrCode,
  ShieldCheck,
  UserRound,
  UsersRound,
  X,
  Search,
  Receipt,
  CalendarDays,
  ChartPie,
  FileSearch,
  HandCoins,
  HandHeart,
  ReceiptText,
  Wallet,
  ChartColumn,
  FileBarChart,
  MessageSquareText,
  MessagesSquare,
  Plug,
  ClipboardList,
  MoonStar,
  Settings2,
} from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import { firstRoleName } from "../utils/format";
import { meNotificationApi, requestApi } from "../api/services";
import "./Workspace.css";
import ThemeToggle from "./ThemeToggle";
export default function Layout() {
  const { user, signOut, hasRole } = useAuth();
  const [mobileOpen, setMobileOpen] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  const [pendingCount, setPendingCount] = useState(null);
  const isManager = hasRole("BQT");
  useEffect(() => {
    if (!isManager) {
      setPendingCount(null);
      return;
    }
    let controller;
    const refresh = () => {
      controller?.abort();
      const current = new AbortController();
      controller = current;
      requestApi
        .list({ status: "PENDING", size: 1 }, { signal: current.signal })
        .then((result) => {
          if (!current.signal.aborted) setPendingCount(result.totalElements);
        })
        .catch(() => {
          if (!current.signal.aborted) setPendingCount(null);
        });
    };
    refresh();
    window.addEventListener("bluemoon:requests-changed", refresh);
    return () => {
      controller?.abort();
      window.removeEventListener("bluemoon:requests-changed", refresh);
    };
  }, [isManager, user?.id, location.pathname]);
  // US-27: số thông báo chưa đọc của hộ cư dân.
  const [unreadCount, setUnreadCount] = useState(null);
  const isResidentUser = hasRole("RESIDENT");
  useEffect(() => {
    if (!isResidentUser) {
      setUnreadCount(null);
      return;
    }
    let controller;
    const refresh = () => {
      controller?.abort();
      const current = new AbortController();
      controller = current;
      meNotificationApi
        .list(
          { unreadOnly: true, importantOnly: false, size: 1 },
          { signal: current.signal },
        )
        .then((result) => {
          if (!current.signal.aborted)
            setUnreadCount(result.totalElements || null);
        })
        .catch(() => {
          if (!current.signal.aborted) setUnreadCount(null);
        });
    };
    refresh();
    window.addEventListener("bluemoon:notifications-changed", refresh);
    return () => {
      controller?.abort();
      window.removeEventListener("bluemoon:notifications-changed", refresh);
    };
  }, [isResidentUser, user?.id, location.pathname]);
  const managed = hasRole("BQT") || hasRole("ACCOUNTANT");
  const items = [
    { to: "/", label: "Trang chủ", icon: LayoutDashboard },
    ...(hasRole("RESIDENT")
      ? [
          { to: "/ho-cua-toi", label: "Hộ của tôi", icon: House },
          { to: "/de-nghi", label: "Đề nghị của tôi", icon: Receipt },
          {
            to: "/thong-bao",
            label: "Thông báo",
            icon: Bell,
            count: unreadCount,
            countLabel: "thông báo chưa đọc",
          },
          { to: "/cong-no-cua-toi", label: "Công nợ & nộp phí", icon: Wallet },
          { to: "/chuyen-khoan", label: "Chuyển khoản & mã QR", icon: QrCode },
          { to: "/van-dong", label: "Đợt vận động", icon: HandHeart },
          { to: "/gop-y", label: "Góp ý & đánh giá", icon: MessageSquareText },
        ]
      : []),
    ...(hasRole("AUTHORITY")
      ? [
          { to: "/tra-cuu-cu-tru", label: "Tra cứu cư trú", icon: FileSearch },
          {
            to: "/bao-cao-cu-tru",
            label: "Báo cáo dân cư",
            icon: ClipboardList,
          },
        ]
      : []),
    ...(isManager
      ? [
          {
            to: "/duyet-de-nghi",
            label: "Duyệt đề nghị",
            icon: ShieldCheck,
            count: pendingCount,
            countLabel: "đề nghị chờ duyệt",
          },
        ]
      : []),
    ...(managed
      ? [
          { to: "/ho-gia-dinh", label: "Hộ gia đình", icon: Building2 },
          { to: "/nhan-khau", label: "Nhân khẩu", icon: UsersRound },
          { to: "/tim-kiem", label: "Tìm kiếm nhanh", icon: Search },
          { to: "/khoan-thu", label: "Danh mục khoản thu", icon: Receipt },
          { to: "/ky-thu", label: "Kỳ thu", icon: CalendarDays },
          { to: "/thu-ho", label: "Thu hộ điện nước", icon: Plug },
          { to: "/thu-tien", label: "Thu tiền mặt", icon: HandCoins },
          { to: "/phieu-thu", label: "Phiếu thu", icon: ReceiptText },
          { to: "/cong-no", label: "Theo dõi công nợ", icon: ChartPie },
          {
            to: "/tong-quan-thu-phi",
            label: "Tổng quan thu phí",
            icon: ChartColumn,
          },
          {
            to: "/bao-cao-thu-phi",
            label: "Báo cáo thu phí",
            icon: FileBarChart,
          },
          {
            to: "/thong-bao-da-gui",
            label: "Thông báo đã gửi",
            icon: Megaphone,
          },
          {
            to: "/tai-khoan-ngan-hang",
            label: "Tài khoản ngân hàng",
            icon: Landmark,
          },
          { to: "/van-dong", label: "Đợt vận động", icon: HandHeart },
          { to: "/gop-y", label: "Góp ý & đánh giá", icon: MessageSquareText },
        ]
      : []),
    ...(hasRole("BQT")
      ? [
          {
            to: "/quan-ly-gop-y",
            label: "Quản lý góp ý",
            icon: MessagesSquare,
          },
          {
            to: "/bao-cao-cu-tru",
            label: "Báo cáo dân cư",
            icon: ClipboardList,
          },
          {
            to: "/tai-khoan",
            label: "Tài khoản & phân quyền",
            icon: ShieldCheck,
          },
        ]
      : []),
    { to: "/ho-so", label: "Hồ sơ cá nhân", icon: UserRound },
  ].filter(
    // Tài khoản nhiều vai trò có thể nhận cùng một mục (vd. Đợt vận động).
    (item, index, all) => all.findIndex((x) => x.to === item.to) === index,
  );
  const logout = () => {
    signOut();
    navigate("/dang-nhap", { replace: true });
  };
  return (
    <div className="app-frame">
      <aside className={`sidebar ${mobileOpen ? "sidebar-open" : ""}`}>
        <div className="brand-row">
          <div className="brand-icon">
            <MoonStar size={30} />
          </div>
          <div>
            <strong>BlueMoon</strong>
            <span>QUẢN LÝ CHUNG CƯ</span>
          </div>
          <button
            className="icon-btn sidebar-close"
            onClick={() => setMobileOpen(false)}
            aria-label="Đóng menu"
          >
            <X />
          </button>
        </div>
        <div className="side-group-label">KHÔNG GIAN LÀM VIỆC</div>
        <nav aria-label="Điều hướng chính">
          {items.map(({ to, label, icon: Icon, count, countLabel }) => (
            <NavLink
              key={to}
              to={to}
              end={to === "/"}
              onClick={() => setMobileOpen(false)}
              className={({ isActive }) =>
                `nav-item ${isActive ? "nav-active" : ""}`
              }
            >
              <Icon size={19} />
              <span>{label}</span>
              {count != null && (
                <span
                  className="badge badge-amber"
                  aria-label={`${count} ${countLabel}`}
                >
                  {count}
                </span>
              )}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-spacer" />
        <div className="sidebar-bottom">
          <button onClick={logout} className="nav-item signout">
            <DoorOpen size={19} /> Đăng xuất
          </button>
        </div>
      </aside>
      {mobileOpen && (
        <button
          className="overlay-sidebar"
          onClick={() => setMobileOpen(false)}
          aria-label="Đóng menu"
        />
      )}
      <main className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="icon-btn menu-toggle"
              onClick={() => setMobileOpen(true)}
              aria-label="Mở menu"
            >
              <Menu />
            </button>
            <span className="crumb">Hệ thống quản lý cư dân</span>
            <span className="workspace-breadcrumb">/</span>
            <strong className="workspace-page-name">
              {items.find((item) => item.to === location.pathname)?.label ||
                "Chi tiết"}
            </strong>
          </div>
          <div className="workspace-tools">
            {managed && (
              <Link className="workspace-search" to="/tim-kiem">
                <Search size={16} />
                Tìm kiếm cư dân, căn hộ…
              </Link>
            )}
            {(managed || isResidentUser) && (
              <Link
                className="workspace-tool"
                to={managed ? "/thong-bao-da-gui" : "/thong-bao"}
                aria-label="Thông báo"
              >
                <Bell size={19} />
              </Link>
            )}
            <Link
              className="workspace-tool"
              to="/ho-so"
              aria-label="Cài đặt hồ sơ"
            >
              <Settings2 size={19} />
            </Link>
            <ThemeToggle />
            <Link className="current-user" to="/ho-so">
              <span className="avatar">
                {(user?.fullName || "?").trim().slice(0, 1).toUpperCase()}
              </span>
              <span>
                <strong>{user?.fullName || user?.username}</strong>
                <small>{firstRoleName(user?.roles)}</small>
              </span>
            </Link>
          </div>
        </header>
        <div className="content-wrap">
          <Outlet />
        </div>
        <footer className="footer">BlueMoon · Quản lý chung cư</footer>
      </main>
    </div>
  );
}
