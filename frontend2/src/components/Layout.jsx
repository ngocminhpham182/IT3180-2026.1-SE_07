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
  CalendarDays,
  Car,
  ChartColumn,
  ChartPie,
  ChevronDown,
  ClipboardList,
  DoorOpen,
  FileBarChart,
  FileSearch,
  HandCoins,
  HandHeart,
  House,
  KeyRound,
  Landmark,
  LayoutDashboard,
  Megaphone,
  Menu,
  MessageSquareText,
  MessagesSquare,
  MoonStar,
  Plug,
  QrCode,
  Receipt,
  ReceiptText,
  Search,
  Settings2,
  ShieldCheck,
  Shuffle,
  UserRound,
  UsersRound,
  Wallet,
  Wrench,
  X,
} from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import { firstRoleName } from "../utils/format";
import { meNotificationApi, requestApi } from "../api/services";
import {
  HOME_ITEM,
  buildMenu,
  isItemActive,
  sidebarSubtitle,
} from "./navigation";
import "./Workspace.css";
import ThemeToggle from "./ThemeToggle";

const ICONS = {
  home: LayoutDashboard,
  approve: ShieldCheck,
  apartment: KeyRound,
  household: Building2,
  residents: UsersRound,
  search: Search,
  report: ClipboardList,
  fees: Receipt,
  periods: CalendarDays,
  utility: Plug,
  cash: HandCoins,
  receipts: ReceiptText,
  debt: ChartPie,
  feeOverview: ChartColumn,
  feeReport: FileBarChart,
  bank: Landmark,
  campaign: HandHeart,
  sent: Megaphone,
  feedbackAdmin: MessagesSquare,
  accounts: ShieldCheck,
  myHousehold: House,
  myRequests: Receipt,
  wallet: Wallet,
  qr: QrCode,
  bell: Bell,
  feedback: MessageSquareText,
  repair: Wrench,
  vehicle: Car,
  lookup: FileSearch,
  movement: Shuffle,
  profile: UserRound,
  logout: DoorOpen,
};
const COLLAPSED_KEY = "bluemoon:sidebar-collapsed";
const UNREAD_POLL_MS = 60000;
function readCollapsed() {
  try {
    const raw = JSON.parse(localStorage.getItem(COLLAPSED_KEY) || "[]");
    return Array.isArray(raw) ? raw : [];
  } catch {
    return [];
  }
}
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
    // Thông báo mới (vd. góp ý được phản hồi) có thể đến khi đang mở trang: kiểm tra định kỳ.
    const timer = setInterval(refresh, UNREAD_POLL_MS);
    window.addEventListener("bluemoon:notifications-changed", refresh);
    return () => {
      controller?.abort();
      clearInterval(timer);
      window.removeEventListener("bluemoon:notifications-changed", refresh);
    };
  }, [isResidentUser, user?.id, location.pathname]);
  const managed = hasRole("BQT") || hasRole("ACCOUNTANT");
  const roles = user?.roles || [];
  const groups = buildMenu(roles);
  const counts = { pending: pendingCount, unread: unreadCount };
  const countLabels = {
    pending: "đề nghị chờ duyệt",
    unread: "thông báo chưa đọc",
  };
  const allItems = [HOME_ITEM, ...groups.flatMap((g) => g.items)];
  const activeItem = allItems.find((entry) =>
    isItemActive(entry, location.pathname, location.search),
  );
  const [collapsed, setCollapsed] = useState(readCollapsed);
  const activeGroup = groups.find((g) => g.items.includes(activeItem))?.title;
  useEffect(() => {
    // Mở sẵn nhóm chứa trang đang xem để người dùng thấy mục được chọn.
    if (activeGroup)
      setCollapsed((prev) =>
        prev.includes(activeGroup)
          ? prev.filter((t) => t !== activeGroup)
          : prev,
      );
  }, [activeGroup]);
  useEffect(() => {
    try {
      localStorage.setItem(COLLAPSED_KEY, JSON.stringify(collapsed));
    } catch {
      // Trình duyệt chặn localStorage: chỉ không nhớ trạng thái thu gọn.
    }
  }, [collapsed]);
  const toggleGroup = (title) =>
    setCollapsed((prev) =>
      prev.includes(title) ? prev.filter((t) => t !== title) : [...prev, title],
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
            <span>{sidebarSubtitle(roles)}</span>
          </div>
          <button
            className="icon-btn sidebar-close"
            onClick={() => setMobileOpen(false)}
            aria-label="Đóng menu"
          >
            <X />
          </button>
        </div>
        <nav aria-label="Điều hướng chính">
          <NavItem
            entry={HOME_ITEM}
            active={activeItem === HOME_ITEM}
            onNavigate={() => setMobileOpen(false)}
          />
          {groups.map((group) => {
            const open = !collapsed.includes(group.title);
            const listId = `nav-group-${group.title.replace(/[^A-Za-z0-9]+/g, "-")}-${groups.indexOf(group)}`;
            return (
              <div className="nav-group" key={group.title}>
                <button
                  type="button"
                  className="nav-group-toggle"
                  aria-expanded={open}
                  aria-controls={listId}
                  onClick={() => toggleGroup(group.title)}
                >
                  <span>{group.title}</span>
                  <ChevronDown
                    size={14}
                    className={
                      open ? "nav-chevron nav-chevron-open" : "nav-chevron"
                    }
                  />
                </button>
                {open && (
                  <div className="nav-group-items" id={listId}>
                    {group.items.map((entry) =>
                      entry.action === "logout" ? (
                        <button
                          key="logout"
                          type="button"
                          onClick={logout}
                          className="nav-item signout"
                        >
                          <DoorOpen size={19} />
                          <span>{entry.label}</span>
                        </button>
                      ) : (
                        <NavItem
                          key={entry.to}
                          entry={entry}
                          active={activeItem === entry}
                          count={counts[entry.badge]}
                          countLabel={countLabels[entry.badge]}
                          onNavigate={() => setMobileOpen(false)}
                        />
                      ),
                    )}
                  </div>
                )}
              </div>
            );
          })}
        </nav>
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
              {activeItem?.label || "Chi tiết"}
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
                className={`workspace-tool bell-tool${unreadCount ? " bell-unread" : ""}`}
                to={isResidentUser ? "/thong-bao" : "/thong-bao-da-gui"}
                aria-label={
                  unreadCount
                    ? `Thông báo: ${unreadCount} thông báo chưa đọc`
                    : "Thông báo"
                }
              >
                <Bell size={19} className="bell-icon" />
                {!!unreadCount && (
                  <span className="bell-dot" data-testid="bell-dot" />
                )}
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
function NavItem({ entry, active, count, countLabel, onNavigate }) {
  const Icon = ICONS[entry.icon] || LayoutDashboard;
  return (
    <NavLink
      to={entry.to}
      onClick={onNavigate}
      aria-current={active ? "page" : undefined}
      className={`nav-item ${active ? "nav-active" : ""}`}
    >
      <Icon size={19} />
      <span>{entry.label}</span>
      {count != null && (
        <span
          className="badge badge-amber"
          aria-label={`${count} ${countLabel}`}
        >
          {count}
        </span>
      )}
    </NavLink>
  );
}
